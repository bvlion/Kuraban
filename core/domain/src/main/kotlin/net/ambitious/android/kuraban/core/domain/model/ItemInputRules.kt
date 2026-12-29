package net.ambitious.android.kuraban.core.domain.model

/** [name] を商品名として登録できるか。空白だけの名前は登録できない。 */
fun isValidItemName(name: String): Boolean = name.isNotBlank()

/** 入力された商品名を保存する形にする。前後の空白は取り除く。 */
fun normalizeItemName(input: String): String = input.trim()

/** 入力された購入場所を保存する形にする。前後の空白は取り除き、残りがなければ決めていないもの（null）として扱う。 */
fun normalizePurchasePlace(input: String): String? = input.trim().ifEmpty { null }
