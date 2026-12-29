package net.ambitious.android.kuraban.core.domain.model

/** [name] を商品名として登録できるか。空白だけの名前は登録できない。 */
fun isValidItemName(name: String): Boolean = name.isNotBlank()
