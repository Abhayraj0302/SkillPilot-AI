package com.example.android.feature.notifications.data.remote

import com.example.android.core.network.ApiResponse
import com.example.android.feature.notifications.data.remote.dto.NotificationDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface NotificationsApi {
    @GET("api/notifications")
    suspend fun getNotifications(): ApiResponse<List<NotificationDto>>

    @PUT("api/notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String): ApiResponse<Unit>

    @PUT("api/notifications/read-all")
    suspend fun markAllAsRead(): ApiResponse<Unit>

    @DELETE("api/notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: String): ApiResponse<Unit>

    @DELETE("api/notifications")
    suspend fun clearAllNotifications(): ApiResponse<Unit>
}
