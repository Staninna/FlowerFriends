package com.staninna.flowerfriends.ui.garden

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

data class PickedContact(
    val displayName: String?,
    val phoneNumber: String?,
    val email: String?,
    val lookupKey: String?,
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

    var phoneNumber: String? = null
    var email: String? = null
    val dataUri = Uri.withAppendedPath(contactUri, ContactsContract.Contacts.Data.CONTENT_DIRECTORY)
    resolver.query(
        dataUri,
        arrayOf(
            ContactsContract.Data.MIMETYPE,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
        ),
        null,
        null,
        null,
    )?.use { cursor ->
        val mimeIndex = cursor.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)
        val phoneIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val emailIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)

        while (cursor.moveToNext()) {
            when (cursor.getString(mimeIndex)) {
                ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                    if (phoneNumber.isNullOrBlank()) {
                        phoneNumber = cursor.getString(phoneIndex)
                    }
                }

                ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                    if (email.isNullOrBlank()) {
                        email = cursor.getString(emailIndex)
                    }
                }
            }
        }
    }

    return PickedContact(
        displayName = displayName,
        phoneNumber = phoneNumber,
        email = email,
        lookupKey = lookupKey,
    )
}
