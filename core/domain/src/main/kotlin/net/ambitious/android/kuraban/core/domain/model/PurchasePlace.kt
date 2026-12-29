package net.ambitious.android.kuraban.core.domain.model

/** 入力された購入場所を保存する形にする。空白だけなら、決めていないもの（null）として扱う。 */
fun normalizePurchasePlace(input: String): String? = input.trim().ifEmpty { null }
