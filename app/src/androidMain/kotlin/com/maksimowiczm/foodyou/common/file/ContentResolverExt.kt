package com.maksimowiczm.foodyou.common.file

import android.content.ContentResolver
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.OutputStream

/**
 * Opens a document created through the Storage Access Framework for writing.
 *
 * Some document providers do not implement [ContentResolver.openOutputStream] reliably because
 * that API goes through an asset file descriptor. A regular file descriptor is the contract used
 * by ACTION_CREATE_DOCUMENT providers and also gives us explicit truncation semantics.
 */
internal fun ContentResolver.openExportOutputStream(uri: Uri): OutputStream? =
    openFileDescriptor(uri, "rwt")?.let { ParcelFileDescriptor.AutoCloseOutputStream(it) }
