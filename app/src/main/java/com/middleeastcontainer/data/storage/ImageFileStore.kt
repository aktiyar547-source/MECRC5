package com.middleeastcontainer.data.storage

import android.content.Context
import com.middleeastcontainer.core.common.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Scoped image storage. All files live under the app's external files dir; the DB
 * stores RELATIVE paths (L7) so absolute locations can change without a migration.
 */
@Singleton
class ImageFileStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val root: File
        get() = File(context.getExternalFilesDir(null), Constants.IMAGE_ROOT_DIR).apply { mkdirs() }

    fun absoluteFor(relativePath: String): File = File(root, relativePath)

    fun newCaptureFile(container: String): Pair<String, File> {
        val relDir = FolderPathBuilder.relativeContainerDir(container)
        val fileName = FolderPathBuilder.captureFileName(container)
        val dir = File(root, relDir).apply { mkdirs() }
        val relPath = "$relDir/$fileName"
        return relPath to File(dir, fileName)
    }

    /** Recursively delete a container's captured images (parity with legacy Delete). */
    fun deleteContainerDir(container: String, relativeContainerDir: String) {
        File(root, relativeContainerDir).deleteRecursively()
    }

    /** Converts an absolute path under the store back to the RELATIVE path kept in the DB. */
    fun relativeOf(absolutePath: String): String {
        val rootPath = root.path
        return if (absolutePath.startsWith(rootPath)) {
            absolutePath.removePrefix(rootPath).trimStart('/')
        } else {
            absolutePath
        }
    }

    /**
     * Moves a freshly captured (already watermarked) file into the container's dated
     * folder and returns the RELATIVE path stored in the DB. Source is deleted on move.
     */
    fun importCapture(container: String, source: File): String {
        val (relPath, target) = newCaptureFile(container)
        source.copyTo(target, overwrite = true)
        source.delete()
        return relPath
    }
}
