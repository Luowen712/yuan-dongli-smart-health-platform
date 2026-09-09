package com.yuandl.health.platform.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.TherapistAccountType
import com.yuandl.health.platform.data.model.UserRole
import com.yuandl.health.platform.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

object SessionManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var dataStore: DataStore<Preferences>
    private var initialized = false

    private val _sessionState = MutableStateFlow<AuthSession?>(null)
    val sessionState: StateFlow<AuthSession?> = _sessionState.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val userIdKey = stringPreferencesKey("session_user_id")
    private val usernameKey = stringPreferencesKey("session_username")
    private val displayNameKey = stringPreferencesKey("session_display_name")
    private val roleKey = stringPreferencesKey("session_role")
    private val tokenKey = stringPreferencesKey("session_access_token")
    private val serviceUserIdsKey = stringPreferencesKey("session_service_user_ids")
    private val complianceGrantedKey = booleanPreferencesKey("session_compliance_granted")
    private val therapistAccountTypeKey = stringPreferencesKey("session_therapist_account_type")
    private val boundStoreIdsKey = stringPreferencesKey("session_bound_store_ids")

    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        dataStore = PreferenceDataStoreFactory.create(
            scope = scope
        ) {
            context.applicationContext.preferencesDataStoreFile("session.preferences_pb")
        }
        scope.launch {
            restoreSession()
        }
    }

    suspend fun saveSession(session: AuthSession) {
        ensureInitialized()
        dataStore.edit { prefs ->
            prefs[userIdKey] = session.userId
            prefs[usernameKey] = session.username
            prefs[displayNameKey] = session.displayName
            prefs[roleKey] = session.role.name
            prefs[tokenKey] = session.accessToken
            prefs[serviceUserIdsKey] = session.serviceUserIds.joinToString(",")
            prefs[complianceGrantedKey] = session.complianceGranted
            prefs[therapistAccountTypeKey] = session.therapistAccountType?.name.orEmpty()
            prefs[boundStoreIdsKey] = session.boundStoreIds.joinToString(",")
        }
        RetrofitClient.setAuthToken(session.accessToken)
        _sessionState.value = session
    }

    suspend fun clearSession() {
        ensureInitialized()
        dataStore.edit { it.clear() }
        RetrofitClient.setAuthToken(null)
        _sessionState.value = null
    }

    private suspend fun restoreSession() {
        val preferences = try {
            dataStore.data.first()
        } catch (_: IOException) {
            emptyPreferences()
        }

        val roleName = preferences[roleKey]
        val token = preferences[tokenKey]
        if (roleName.isNullOrBlank() || token.isNullOrBlank()) {
            RetrofitClient.setAuthToken(null)
            _sessionState.value = null
            _isReady.value = true
            return
        }

        val session = AuthSession(
            userId = preferences[userIdKey].orEmpty(),
            username = preferences[usernameKey].orEmpty(),
            displayName = preferences[displayNameKey].orEmpty(),
            role = UserRole.valueOf(roleName),
            accessToken = token,
            serviceUserIds = preferences[serviceUserIdsKey]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                .orEmpty(),
            complianceGranted = preferences[complianceGrantedKey] ?: false,
            therapistAccountType = preferences[therapistAccountTypeKey]
                ?.takeIf { it.isNotBlank() }
                ?.let(TherapistAccountType::valueOf),
            boundStoreIds = preferences[boundStoreIdsKey]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                .orEmpty()
        )

        RetrofitClient.setAuthToken(session.accessToken)
        _sessionState.value = session
        _isReady.value = true
    }

    private fun ensureInitialized() {
        check(initialized) { "SessionManager 尚未初始化" }
    }
}
