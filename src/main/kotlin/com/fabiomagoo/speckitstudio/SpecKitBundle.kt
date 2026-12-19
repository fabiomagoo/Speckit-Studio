package com.fabiomagoo.speckitstudio

import com.intellij.DynamicBundle
import org.jetbrains.annotations.Nls
import org.jetbrains.annotations.NonNls
import org.jetbrains.annotations.PropertyKey
import java.text.MessageFormat
import java.util.Locale
import java.util.ResourceBundle

@NonNls
private const val BUNDLE = "messages.SpecKitBundle"

object SpecKitBundle : DynamicBundle(BUNDLE) {
    @Nls
    @JvmStatic
    fun message(
        @PropertyKey(resourceBundle = BUNDLE) key: String,
        vararg params: Any
    ): String {
        val msg = getMessage(key, *params)
        if (msg != "!$key!") return msg

        val bundle = ResourceBundle.getBundle(BUNDLE, Locale.getDefault(), SpecKitBundle::class.java.classLoader)
        val pattern = bundle.getString(key)
        return if (params.isEmpty()) pattern else MessageFormat.format(pattern, *params)
    }
}
