package com.core.networkclient

import com.core.networkclient.clientfactory.json
import okhttp3.ResponseBody

inline fun <reified E> ResponseBody.parseErrorBody(): E {
    return json.decodeFromString<E>(this.string())
}
