package com.adyen.testcards.di

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.adyen.testcards.data.AssetTestDataSource
import com.adyen.testcards.data.DefaultFavoriteRepository
import com.adyen.testcards.data.DefaultPaymentMethodRepository
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.data.LegacyFavoritesMigration
import com.adyen.testcards.data.PaymentMethodRepository
import com.adyen.testcards.data.StoredFavorites
import com.adyen.testcards.data.StoredFavoritesSerializer
import com.adyen.testcards.data.TestDataSource
import com.squareup.moshi.Moshi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    internal abstract fun bindPaymentMethodRepository(default: DefaultPaymentMethodRepository): PaymentMethodRepository

    @Binds
    internal abstract fun bindFavoriteRepository(default: DefaultFavoriteRepository): FavoriteRepository

    @Binds
    internal abstract fun bindTestDataSource(default: AssetTestDataSource): TestDataSource

    companion object {

        @Singleton
        @Provides
        internal fun provideMoshi(): Moshi = Moshi.Builder().build()

        @Singleton
        @Provides
        internal fun provideFavoritesDataStore(
            @ApplicationContext context: Context,
            testDataSource: TestDataSource,
        ): DataStore<StoredFavorites> =
            DataStoreFactory.create(
                serializer = StoredFavoritesSerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { e ->
                    Log.e("DataModule", "Stored favorites are corrupted, so they are reset.", e)
                    StoredFavorites.getDefaultInstance()
                },
                migrations = listOf(LegacyFavoritesMigration(testDataSource)),
            ) {
                context.dataStoreFile("stored_favorites.pb")
            }
    }
}
