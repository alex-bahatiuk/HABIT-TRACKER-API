package com.habittracker.app.api

import com.habittracker.app.model.GoogleLoginRequest
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import com.habittracker.app.model.RegisterRequest
import com.habittracker.app.model.TokenResponse
import com.habittracker.app.model.UserResponse
import retrofit2.http.GET
import retrofit2.http.Header

interface AuthApi {

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") email: String,
        @Field("password") password: String
    ): TokenResponse

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): UserResponse

    @POST("auth/google")
    suspend fun googleLogin(
        @Body request: GoogleLoginRequest
    ): TokenResponse

    @GET("auth/me")
    suspend fun getMe(
        @Header("Authorization") token: String
    ): UserResponse
}