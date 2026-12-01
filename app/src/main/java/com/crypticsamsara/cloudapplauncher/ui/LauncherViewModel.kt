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

    private val _favoritePackages = MutableStateFlow<Set<String>>(
        prefs.getStringSet("favorite_packages", emptySet()) ?: emptySet()
    )
    val favoritePackages: StateFlow<Set<String>> = _favoritePackages

    private val _spotlightPackage = MutableStateFlow(prefs.getString("spotlight_package", null))
    val spotlightPackage: StateFlow<String?> = _spotlightPackage

    val favoriteApps: StateFlow<List<AppItem>> = combine(_apps, _favoritePackages) { appList, favSet ->
        if (favSet.isEmpty()) {
            appList.take(6)
        } else {
            appList.filter { favSet.contains(it.packageName) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spotlightApp: StateFlow<AppItem?> = combine(_apps, _spotlightPackage) { appList, spotPkg ->
        if (spotPkg != null) {
            appList.find { it.packageName == spotPkg }
        } else {
            appList.firstOrNull()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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

    fun toggleFavorite(packageName: String) {
        val currentSet = _favoritePackages.value.toMutableSet()
        if (currentSet.contains(packageName)) {
            currentSet.remove(packageName)
        } else {
            currentSet.add(packageName)
        }
        prefs.edit().putStringSet("favorite_packages", currentSet).apply()
        _favoritePackages.value = currentSet
    }

    fun setSpotlightApp(packageName: String?) {
        prefs.edit().apply {
            if (packageName == null) {
                remove("spotlight_package")
            } else {
                putString("spotlight_package", packageName)
            }
            apply()
        }
        _spotlightPackage.value = packageName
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
