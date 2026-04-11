package com.staninna.flowerfriends.ui.garden

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

data class PickedContact(
    val displayName: String?,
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

    return PickedContact(
        displayName = displayName,
        lookupKey = lookupKey,
    )
}
