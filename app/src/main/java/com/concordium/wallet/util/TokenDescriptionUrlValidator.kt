package com.concordium.wallet.util

import java.net.URI
import java.net.URISyntaxException

object TokenDescriptionUrlValidator {

    fun isAllowed(url: String): Boolean {
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return false
        }

        return uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() &&
            uri.userInfo == null &&
            (uri.port == -1 || uri.port in 1..65535)
    }
}
