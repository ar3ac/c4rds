package io.github.ar3ac.c4rds.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scan : Screen("scan")
    object Add : Screen("add?cardId={cardId}&initialValue={initialValue}&initialFormat={initialFormat}&initialName={initialName}&initialOwner={initialOwner}") {
        fun createRoute(
            cardId: Long = -1L,
            initialValue: String = "",
            initialFormat: String = "",
            initialName: String = "",
            initialOwner: String = ""
        ): String {
            val encodedVal = UriUtil.encode(initialValue)
            val encodedFmt = UriUtil.encode(initialFormat)
            val encodedName = UriUtil.encode(initialName)
            val encodedOwner = UriUtil.encode(initialOwner)
            return "add?cardId=$cardId&initialValue=$encodedVal&initialFormat=$encodedFmt&initialName=$encodedName&initialOwner=$encodedOwner"
        }
    }
    object Detail : Screen("detail/{cardId}") {
        fun createRoute(cardId: Long) = "detail/$cardId"
    }
    object Settings : Screen("settings?importUri={importUri}") {
        fun createRoute(importUri: String = ""): String {
            val encodedUri = UriUtil.encode(importUri)
            return "settings?importUri=$encodedUri"
        }
    }
}

object UriUtil {
    // Navigation decodes query arguments once with Uri.decode, which does not turn "+" into a space.
    // Spaces must therefore be encoded as %20, and arguments must not be decoded a second time.
    fun encode(value: String): String =
        java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
