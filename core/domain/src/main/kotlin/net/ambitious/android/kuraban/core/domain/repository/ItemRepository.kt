package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.Item

interface ItemRepository {
    /** 全商品を購読する。内容が変わるたびに最新の一覧を流す。 */
    fun observeItems(): Flow<List<Item>>

    /** 指定した商品のストックの有無を更新する。該当する商品がなければ何もしない。 */
    suspend fun setItemStock(itemId: String, isInStock: Boolean)
}
