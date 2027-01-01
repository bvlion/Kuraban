package net.ambitious.android.kuraban.core.data.di

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.ambitious.android.kuraban.core.data.repository.FirebaseAuthRepository
import net.ambitious.android.kuraban.core.data.repository.InMemoryItemRepository
import net.ambitious.android.kuraban.core.domain.repository.AuthRepository
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
  @Binds
  fun bindItemRepository(repository: InMemoryItemRepository): ItemRepository

  @Binds
  fun bindAuthRepository(repository: FirebaseAuthRepository): AuthRepository

  companion object {
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth
  }
}
