package com.fenghaohao.a202305100107.finance.di

import android.content.Context
import com.fenghaohao.a202305100107.finance.data.network.ItemApi
import com.fenghaohao.a202305100107.finance.data.network.NetworkClient
import com.fenghaohao.a202305100107.finance.data.network.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager {
        return TokenManager(context)
    }

    @Provides
    @Singleton
    fun provideNetworkClient(tokenManager: TokenManager): NetworkClient {
        return NetworkClient(tokenManager)
    }

    @Provides
    @Singleton
    fun provideItemApi(networkClient: NetworkClient): ItemApi {
        return networkClient.itemApi
    }
}
