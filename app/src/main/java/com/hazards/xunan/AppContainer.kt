package com.hazards.xunan

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.room.Room
import com.hazards.xunan.data.auth.AuthRepository
import com.hazards.xunan.data.auth.SessionStore
import com.hazards.xunan.data.local.SyncQueue
import com.hazards.xunan.data.local.XunanDatabase
import com.hazards.xunan.data.remote.ImageUploader
import com.hazards.xunan.data.remote.NetworkModule
import com.hazards.xunan.data.repository.DemoXunanRepository
import com.hazards.xunan.data.repository.FallbackXunanRepository
import com.hazards.xunan.data.repository.RemoteXunanRepository
import com.hazards.xunan.data.repository.XunanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = Room.databaseBuilder(context, XunanDatabase::class.java, "xunan.db").build()
    private val sessionStore = SessionStore(context, NetworkModule.moshi)
    private val api = NetworkModule.create(sessionStore)
    val authRepository = AuthRepository(api.auth, sessionStore)
    val syncQueue = SyncQueue(database.pendingOperationDao(), api.xunan, NetworkModule.moshi)
    private val demo = DemoXunanRepository()
    val repository: XunanRepository =
        if (BuildConfig.DEMO_MODE) demo
        else FallbackXunanRepository(
            RemoteXunanRepository(api.xunan, NetworkModule.moshi, syncQueue),
            demo,
        )
    val imageUploader = ImageUploader(context, repository)
}

class XunanApplication : Application() {
    lateinit var container: AppContainer
        private set
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        if (!BuildConfig.DEMO_MODE) {
            fun sync() {
                scope.launch { container.syncQueue.flush() }
            }
            sync()
            val connectivity = requireNotNull(getSystemService(ConnectivityManager::class.java))
            connectivity.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    sync()
                }
            })
        }
    }
}
