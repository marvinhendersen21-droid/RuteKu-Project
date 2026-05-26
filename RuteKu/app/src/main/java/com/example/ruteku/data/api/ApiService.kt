package com.example.ruteku.data.api

import com.example.ruteku.data.model.AuthResponse
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.GET
import com.example.ruteku.data.model.BasicResponse
import com.example.ruteku.data.model.RouteSearchResponse
import com.example.ruteku.data.model.FavoriteRouteResponse
import com.example.ruteku.data.model.CommunityPostResponse
import com.example.ruteku.data.model.CommentResponse
import com.example.ruteku.data.model.ContributorResponse
import com.example.ruteku.data.model.LikeResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.example.ruteku.data.model.ProfileStatsResponse


interface ApiService {

    @FormUrlEncoded
    @POST("auth/register.php")
    fun register(
        @Field("full_name") fullName: String,
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("location") location: String,
        @Field("password") password: String
    ): Call<AuthResponse>

    @FormUrlEncoded
    @POST("auth/login.php")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<AuthResponse>

    @FormUrlEncoded
    @POST("users/update_profile.php")
    fun updateProfile(
        @Field("id") id: Int,
        @Field("full_name") fullName: String,
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("location") location: String
    ): Call<AuthResponse>

    @FormUrlEncoded
    @POST("users/change_password.php")
    fun changePassword(
        @Field("id") id: Int,
        @Field("current_password") currentPassword: String,
        @Field("new_password") newPassword: String
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("routes/search_route.php")
    fun searchRoute(
        @Field("origin") origin: String,
        @Field("destination") destination: String
    ): Call<RouteSearchResponse>

    @FormUrlEncoded
    @POST("routes/add_favorite.php")
    fun addFavoriteRoute(
        @Field("user_id") userId: Int,
        @Field("origin") origin: String,
        @Field("destination") destination: String,
        @Field("estimated_time_minute") estimatedTimeMinute: Int,
        @Field("transit_count") transitCount: Int,
        @Field("transport_summary") transportSummary: String,
        @Field("route_json") routeJson: String
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("routes/get_favorites.php")
    fun getFavoriteRoutes(
        @Field("user_id") userId: Int
    ): Call<FavoriteRouteResponse>

    @FormUrlEncoded
    @POST("routes/delete_favorite.php")
    fun deleteFavoriteRoute(
        @Field("id") id: Int,
        @Field("user_id") userId: Int
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("community/get_posts.php")
    fun getCommunityPosts(
        @Field("user_id") userId: Int
    ): Call<CommunityPostResponse>

    @Multipart
    @POST("community/create_post.php")
    fun createCommunityPost(
        @Part("user_id") userId: RequestBody,
        @Part("category") category: RequestBody,
        @Part("location") location: RequestBody,
        @Part("content") content: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("community/toggle_like.php")
    fun toggleLikePost(
        @Field("post_id") postId: Int,
        @Field("user_id") userId: Int
    ): Call<LikeResponse>

    @FormUrlEncoded
    @POST("community/share_post.php")
    fun sharePost(
        @Field("post_id") postId: Int,
        @Field("user_id") userId: Int
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("community/get_comments.php")
    fun getComments(
        @Field("post_id") postId: Int,
        @Field("user_id") userId: Int
    ): Call<CommentResponse>

    @FormUrlEncoded
    @POST("community/add_comment.php")
    fun addComment(
        @Field("post_id") postId: Int,
        @Field("user_id") userId: Int,
        @Field("comment") comment: String
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("community/delete_comment.php")
    fun deleteComment(
        @Field("comment_id") commentId: Int,
        @Field("user_id") userId: Int
    ): Call<BasicResponse>

    @FormUrlEncoded
    @POST("users/get_profile_stats.php")
    fun getProfileStats(
        @Field("user_id") userId: Int
    ): Call<ProfileStatsResponse>

    @GET("community/get_top_contributors.php")
    fun getTopContributors(): Call<ContributorResponse>
}