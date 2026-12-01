package com.crypticsamsara.cloudapplauncher.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crypticsamsara.cloudapplauncher.data.AppItem
import com.crypticsamsara.cloudapplauncher.data.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application)
    private val prefs = application.getSharedPreferences("BoxLauncherPrefs", android.content.Context.MODE_PRIVATE)

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _autoStartPackage = MutableStateFlow(prefs.getString("autostart_package", null))
    val autoStartPackage: StateFlow<String?> = _autoStartPackage

    val filteredApps: StateFlow<List<AppItem>> = combine(_apps, _searchQuery) { appList, query ->
        if (query.isBlank()) {
            appList
        } else {
            appList.filter { it.appName.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _apps.value = repository.getInstalledApps()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setAutoStartApp(packageName: String?) {
        prefs.edit().apply {
            if (packageName == null) {
                remove("autostart_package")
            } else {
                putString("autostart_package", packageName)
            }
            apply()
        }
        _autoStartPackage.value = packageName
    }

    fun launchApp(appItem: AppItem, context: android.content.Context) {
        appItem.intent?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
