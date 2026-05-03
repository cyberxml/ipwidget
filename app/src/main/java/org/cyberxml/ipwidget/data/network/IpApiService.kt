package org.cyberxml.ipwidget.data.network

import org.cyberxml.ipwidget.data.model.PublicIpResponse
import retrofit2.http.GET

interface IpApiService {
    @GET("?format=json")
    suspend fun getPublicIp(): PublicIpResponse

    companion object {
        const val BASE_URL = "https://api64.ipify.org/"
    }
}
