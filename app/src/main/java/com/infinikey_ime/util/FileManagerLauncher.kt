package com.infinikey_ime.util

import android.content.Context
import android.widget.Toast
import java.io.File
import io.github.gretchycat.infiniselect.StorageAccess

/** File browsing uses the suite gateway; Android files are a library-owned fallback. */
object FileManagerLauncher {
    fun openDirectory(context: Context, subFolder: String, fallbackFile: File? = null): Boolean {
        val uri = InfinikeyDocumentsProvider.directoryUri(context, subFolder)
        return runCatching { StorageAccess.browseDirectory(context, uri); true }.getOrElse {
            Toast.makeText(context, "Cannot open folder: ${it.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
}
