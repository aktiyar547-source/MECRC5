package com.middleeastcontainer.ui.navigation

/** Central route table. Args are URL-encoded container names / side db-names / types. */
object Routes {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val OCR = "ocr"
    const val SETTINGS = "settings"
    const val PREVIEW = "preview"
    const val DELETE = "delete"
    const val UPLOAD = "upload"

    const val DIMENSION = "dimension/{container}/{type}"
    fun dimension(container: String, type: String) = "dimension/$container/$type"

    const val SINGLE_SIDE = "single/{container}/{type}/{side}"
    fun singleSide(container: String, type: String, side: String) = "single/$container/$type/$side"

    const val ADD_EXTRA = "extra_add/{container}/{type}"
    fun addExtra(container: String, type: String) = "extra_add/$container/$type"

    const val VIEW_EXTRA = "extra_view/{container}"
    fun viewExtra(container: String) = "extra_view/$container"
}
