package net.ambitious.android.kuraban.core.domain.model

/** 入力された購入場所を保存する形にする。前後の空白は取り除き、残りがなければ決めていないもの（null）として扱う。 */
fun normalizePurchasePlace(input: String): String? = input.trim().ifEmpty { null }
