package com.staninna.flowerfriends.ui.garden

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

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
    val resolver = context.contentResolver
    val contactUri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, lookupKey)
    var displayName: String? = null
    var resolvedLookupKey: String? = null
    var contactId: Long? = null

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

    return LinkedContactSummary(
        displayName = displayName,
        lookupKey = resolvedLookupKey,
        phoneNumber = phoneNumber,
        contactUri = resolvedUri,
    )
}
