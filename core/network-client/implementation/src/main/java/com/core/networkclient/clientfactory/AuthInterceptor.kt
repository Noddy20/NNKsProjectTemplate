package com.core.networkclient.clientfactory

import okhttp3.Interceptor
import okhttp3.Response

internal class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val oldRequest = chain.request()
        val url = oldRequest.url.newBuilder().apply {
            // addQueryParameter(QUERY_PARAM_APP_ID, BuildConfig.API_KEY)
        }.build()
        val newRequest = oldRequest.newBuilder().url(url).build()
        return chain.proceed(newRequest)
    }
}
