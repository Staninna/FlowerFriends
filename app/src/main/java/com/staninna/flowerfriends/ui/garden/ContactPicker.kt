package com.staninna.flowerfriends.ui.garden

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.provider.ContactsContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

data class PickedContact(
    val displayName: String?,
    val lookupKey: String?,
)

data class LinkedContactSummary(
    val displayName: String?,
    val lookupKey: String?,
    val phoneNumber: String?,
    val contactUri: Uri?,
)

data class LinkedContactAccessState(
    val contactsGranted: Boolean,
    val shouldSendToSettings: Boolean,
    val linkedContact: LinkedContactSummary?,
)

@Composable
fun rememberLinkedContactAccessState(
    lookupKey: String?,
    contactsRequestCount: Int,
): LinkedContactAccessState {
    val context = LocalContext.current
    val activity = context.findActivity()
    val contactsGranted = hasReadContactsPermission(context)
    val shouldSendToSettings = lookupKey != null &&
        !contactsGranted &&
        contactsRequestCount > 0 &&
        activity?.shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS) == false
    val linkedContact = remember(lookupKey, contactsGranted) {
        if (!contactsGranted || lookupKey == null) {
            null
        } else {
            loadLinkedContactSummary(context, lookupKey)
        }
    }

    return LinkedContactAccessState(
        contactsGranted = contactsGranted,
        shouldSendToSettings = shouldSendToSettings,
        linkedContact = linkedContact,
    )
}

fun hasReadContactsPermission(context: Context): Boolean = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.READ_CONTACTS,
) == PackageManager.PERMISSION_GRANTED

fun loadPickedContact(
    context: Context,
    contactUri: Uri,
): PickedContact? {
    val resolver = context.contentResolver
    var displayName: String? = null
    var lookupKey: String? = null

    resolver.query(
        contactUri,
        arrayOf(
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.LOOKUP_KEY,
        ),
        null,
        null,
        null,
    )?.use { cursor ->
        if (!cursor.moveToFirst()) return null
        displayName = cursor.getString(
            cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
        )
        lookupKey = cursor.getString(
            cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY),
        )
    } ?: return null

    return PickedContact(
        displayName = displayName,
        lookupKey = lookupKey,
    )
}

fun loadLinkedContactSummary(
    context: Context,
    lookupKey: String,
): LinkedContactSummary? {
    if (!hasReadContactsPermission(context)) return null
    val resolver = context.contentResolver
    val contactUri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, lookupKey)
    var displayName: String? = null
    var resolvedLookupKey: String? = null
    var contactId: Long? = null

    return runCatching {
        val resolvedUri = resolver.query(
            contactUri,
            arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                ContactsContract.Contacts.LOOKUP_KEY,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return null
            contactId = cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
            displayName = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY))
            resolvedLookupKey = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY))
            ContactsContract.Contacts.getLookupUri(contactId!!, resolvedLookupKey)
        } ?: return null

        val phoneNumber = resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            null,
        )?.use { phoneCursor ->
            if (!phoneCursor.moveToFirst()) return@use null
            phoneCursor.getString(phoneCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
        }

        LinkedContactSummary(
            displayName = displayName,
            lookupKey = resolvedLookupKey,
            phoneNumber = phoneNumber,
            contactUri = resolvedUri,
        )
    }.getOrNull()
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}
