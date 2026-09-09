package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.Order
import com.yuandl.health.platform.data.model.Product
import com.yuandl.health.platform.data.network.RetrofitClient
import com.yuandl.health.platform.data.network.OrderRequest

object MallRepository {
    suspend fun getProducts(category: String? = null): Result<List<Product>> {
        return try {
            val response = RetrofitClient.apiService.getProducts(category)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取商品列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProductDetail(productId: String): Result<Product> {
        return try {
            val response = RetrofitClient.apiService.getProductDetail(productId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取商品详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrder(
        productId: String,
        quantity: Int,
        orderType: String,
        address: String
    ): Result<Order> {
        return try {
            val request = OrderRequest(productId, quantity, orderType, address)
            val response = RetrofitClient.apiService.createOrder(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("创建订单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserOrders(): Result<List<Order>> {
        return try {
            val response = RetrofitClient.apiService.getUserOrders()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取订单列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
