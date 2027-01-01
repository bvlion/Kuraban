package net.ambitious.android.kuraban.core.domain.model

fun isValidItemName(name: String): Boolean = name.isNotBlank()

fun normalizeItemName(input: String): String = input.trim()

fun normalizePurchasePlace(input: String): String? = input.trim().ifEmpty { null }
