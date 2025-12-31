package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.data.model.ItemListResponse
import com.fenghaohao.a202305100107.finance.data.model.ItemResponse
import com.fenghaohao.a202305100107.finance.data.model.BaseResponse
import retrofit2.Response
import retrofit2.http.*

/**
 * 商品相关API接口
 */
interface ItemApi {
    
    @GET("api/items")
    suspend fun getItems(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("type") type: String? = null,
        @Query("category") category: String? = null,
        @Query("keyword") keyword: String? = null,
        @Query("sortBy") sortBy: String = "publishTime",
        @Query("sortOrder") sortOrder: String = "desc",
        @Query("minPrice") minPrice: Double? = null,
        @Query("maxPrice") maxPrice: Double? = null
    ): Response<ItemListResponse>
    
    @GET("api/items/{id}")
    suspend fun getItem(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<ItemResponse>
    
    @POST("api/favorites/{itemId}")
    suspend fun toggleFavorite(
        @Path("itemId") itemId: String
    ): Response<BaseResponse>
    
    @DELETE("api/favorites/{itemId}")
    suspend fun removeFavorite(
        @Path("itemId") itemId: String
    ): Response<BaseResponse>
}

