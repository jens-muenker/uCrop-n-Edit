package com.yalantis.ucrop

import okhttp3.OkHttpClient

public class UCropHttpClientStore private constructor() {
    public var client: OkHttpClient? = null
        get() {
            if (field == null) {
                field = OkHttpClient()
            }
            return field
        }

    public companion object {
        @JvmField
        public val INSTANCE: UCropHttpClientStore = UCropHttpClientStore()
    }
}