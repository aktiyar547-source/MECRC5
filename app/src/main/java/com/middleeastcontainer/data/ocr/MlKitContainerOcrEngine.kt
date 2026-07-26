package com.middleeastcontainer.data.ocr

import android.net.Uri
import androidx.core.net.toUri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.middleeastcontainer.core.common.DispatcherProvider
import com.middleeastcontainer.domain.ocr.ContainerOcrEngine
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * ML Kit on-device text recognition. Scans recognized tokens for the first that
 * looks like a container number (4 letters + 7 digits after stripping non-alnum),
 * returning an 11-char uppercase candidate for the ISO 6346 validator to confirm.
 */
class MlKitContainerOcrEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : ContainerOcrEngine {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun recognizeContainerNumber(absolutePath: String): String? =
        withContext(dispatchers.default) {
            val file = File(absolutePath)
            if (!file.exists()) return@withContext null
            val image = InputImage.fromFilePath(context, Uri.fromFile(file))
            val text = suspendCancellableCoroutine<String?> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { cont.resume(it.text) }
                    .addOnFailureListener { cont.resume(null) }
            } ?: return@withContext null
            extractCandidate(text)
        }

    private fun extractCandidate(text: String): String? {
        // Collapse whitespace within lines and test each contiguous alnum run.
        val tokens = text.split(Regex("[^A-Za-z0-9]+")).map { it.uppercase() }
        // Try to stitch adjacent tokens too (numbers often split from the prefix).
        val joined = tokens.joinToString("")
        val candidates = tokens + joined
        return candidates.firstOrNull { looksLikeContainer(it) }?.take(11)
    }

    private fun looksLikeContainer(s: String): Boolean {
        if (s.length < 11) return false
        val head = s.take(11)
        return head.take(4).all { it in 'A'..'Z' } && head.drop(4).all { it.isDigit() }
    }
}
