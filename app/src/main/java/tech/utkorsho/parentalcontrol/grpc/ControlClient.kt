package tech.utkorsho.parentalcontrol.grpc

import android.util.Log
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import io.grpc.stub.StreamObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import tech.utkorsho.parentalcontrol.message.AppControlCommand
import tech.utkorsho.parentalcontrol.message.ControlServiceGrpc
import tech.utkorsho.parentalcontrol.message.RegisterRequest
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.seconds

class ControlClient(private val host: String, private val port: Int) {
    private var channel: ManagedChannel? = null
    private var stub: ControlServiceGrpc.ControlServiceStub? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isSubscribing = AtomicBoolean(false)

    // UI-র জন্য স্ট্রিম
    private val _commands = MutableSharedFlow<AppControlCommand>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val commands: SharedFlow<AppControlCommand> = _commands

    fun subscribe(childId: String) {
        if (isSubscribing.getAndSet(true)) return
        scope.launch {
            var attempt = 0
            while (isActive) {
                try {
                    if (channel == null || channel!!.isShutdown || channel!!.isTerminated) {
                        channel = ManagedChannelBuilder.forAddress(host, port)
                            .usePlaintext()
                            .build()
                        stub = ControlServiceGrpc.newStub(channel)
                    }
                    val request = RegisterRequest.newBuilder().setChildId(childId).build()
                    stub!!.subscribeForCommands(
                        request,
                        object : StreamObserver<AppControlCommand> {
                            override fun onNext(cmd: AppControlCommand) {
                                Log.d(
                                    "ControlClient",
                                    "Received: ${cmd.appName} allowed=${cmd.allowed}"
                                )
                                _commands.tryEmit(cmd) // 👉 UI-তে পাঠালাম
                            }

                            override fun onError(t: Throwable) {
                                Log.e("ControlClient", "Stream error: ${t.message}")
                                isSubscribing.set(false) // রিট্রাইয়ের সুযোগ
                                // সামান্য ব্যাকঅফ
                                scope.launch {
                                    delay(2.seconds)
                                    subscribe(childId)
                                }
                            }

                            override fun onCompleted() {
                                Log.d("ControlClient", "Stream completed by server")
                                isSubscribing.set(false)
                            }
                        })
                    break
                } catch (e: Exception) {
                    Log.e("ControlClient", "Subscribe failed: ${e.message}")
                    attempt++
                    val backoff = (1 shl attempt.coerceAtMost(5)) // 1,2,4,8,16,32
                    delay(backoff.seconds)
                }
            }
        }
    }

    fun shutdown() {
        isSubscribing.set(false)
        scope.cancel()
        channel?.shutdownNow()
        channel = null
        stub = null
    }
}
