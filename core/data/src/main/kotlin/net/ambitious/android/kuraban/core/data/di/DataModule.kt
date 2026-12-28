package net.ambitious.android.kuraban.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.ambitious.android.kuraban.core.data.repository.InMemoryItemRepository
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun bindItemRepository(repository: InMemoryItemRepository): ItemRepository
}
