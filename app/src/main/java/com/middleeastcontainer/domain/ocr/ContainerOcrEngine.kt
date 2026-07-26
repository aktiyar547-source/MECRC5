package com.middleeastcontainer.domain.ocr

/** On-device OCR abstraction (legacy used Tesseract; v1 default is ML Kit, Q6). */
interface ContainerOcrEngine {
    /**
     * Recognizes text from the image at [absolutePath] and returns the best
     * candidate 11-char container-number-like token (uppercased, alnum only),
     * or null if nothing plausible was found. The caller still validates via
     * ISO 6346, so recognition need not be perfect.
     */
    suspend fun recognizeContainerNumber(absolutePath: String): String?
}
