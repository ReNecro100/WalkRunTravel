package com.example.walkruntravelapp.data.source.api.yandex

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import com.example.walkruntravelapp.domain.repository.YandexAuthBinder
import com.yandex.authsdk.YandexAuthLoginOptions
import com.yandex.authsdk.YandexAuthOptions
import com.yandex.authsdk.YandexAuthResult
import com.yandex.authsdk.YandexAuthSdk
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class YandexAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) : YandexAuthBinder {

    private val sdk: YandexAuthSdk by lazy {
        YandexAuthSdk.create(YandexAuthOptions(context))
    }

    private var launcher: ActivityResultLauncher<YandexAuthLoginOptions>? = null
    private var activeContinuation: CancellableContinuation<String>? = null

    override fun bindActivity(activity: Any) {
        val componentActivity = activity as? ComponentActivity
            ?: throw IllegalArgumentException("Expected ComponentActivity, got ${activity::class.java.name}")

        launcher = componentActivity.registerForActivityResult(sdk.contract) { result ->
            val continuation = activeContinuation ?: return@registerForActivityResult
            activeContinuation = null

            when (result) {
                is YandexAuthResult.Success -> {
                    continuation.resume(result.token.value)
                }
                is YandexAuthResult.Failure -> {
                    continuation.resumeWithException(result.exception)
                }
                YandexAuthResult.Cancelled -> {
                    continuation.resumeWithException(
                        IllegalStateException("Авторизация через Яндекс отменена")
                    )
                }
            }
        }
    }

    suspend fun requestToken(): String = suspendCancellableCoroutine { continuation ->
        val currentLauncher = launcher
        if (currentLauncher == null) {
            continuation.resumeWithException(
                IllegalStateException("YandexAuthManager не привязан к Activity")
            )
            return@suspendCancellableCoroutine
        }

        activeContinuation?.cancel()
        activeContinuation = continuation

        continuation.invokeOnCancellation {
            if (activeContinuation === continuation) {
                activeContinuation = null
            }
        }

        currentLauncher.launch(YandexAuthLoginOptions())
    }
}
