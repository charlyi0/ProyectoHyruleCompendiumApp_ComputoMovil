package com.unam.hyrulecompendium.viewmodel

import android.app.Application
import android.content.Context
import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.HyruleRegion
import com.unam.hyrulecompendium.data.model.HyruleZoneSummary
import com.unam.hyrulecompendium.data.model.RecommendedEntryUi
import com.unam.hyrulecompendium.data.remote.CompendiumRepository
import com.unam.hyrulecompendium.utils.audio.CompendiumAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val showHintDialog: Boolean = false
)

// ViewModel principal para login, consultas a la API, historial de busqueda y audio
class CompendiumViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CompendiumRepository()
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    val audioManager = CompendiumAudioManager(application)

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _loggedInEmail = MutableStateFlow("")
    val loggedInEmail: StateFlow<String> = _loggedInEmail.asStateFlow()

    private val _recommendedState =
        MutableStateFlow<UiState<List<RecommendedEntryUi>>>(UiState.Loading)
    val recommendedState: StateFlow<UiState<List<RecommendedEntryUi>>> =
        _recommendedState.asStateFlow()

    private val _zonesState =
        MutableStateFlow<UiState<List<HyruleZoneSummary>>>(UiState.Loading)
    val zonesState: StateFlow<UiState<List<HyruleZoneSummary>>> = _zonesState.asStateFlow()

    private val _selectedZoneIndex = MutableStateFlow(0)
    val selectedZoneIndex: StateFlow<Int> = _selectedZoneIndex.asStateFlow()

    private val _categoryCounts = MutableStateFlow<Map<CompendiumCategory, Int>>(emptyMap())
    val categoryCounts: StateFlow<Map<CompendiumCategory, Int>> = _categoryCounts.asStateFlow()

    private val _allEntries = MutableStateFlow<List<CompendiumEntry>>(emptyList())
    val allEntries: StateFlow<List<CompendiumEntry>> = _allEntries.asStateFlow()

    private val _categoryEntriesState =
        MutableStateFlow<UiState<List<CompendiumEntry>>>(UiState.Loading)
    val categoryEntriesState: StateFlow<UiState<List<CompendiumEntry>>> =
        _categoryEntriesState.asStateFlow()

    private val _entryDetailState = MutableStateFlow<UiState<CompendiumEntry>>(UiState.Loading)
    val entryDetailState: StateFlow<UiState<CompendiumEntry>> = _entryDetailState.asStateFlow()

    private val _hyruleRegionsState =
        MutableStateFlow<UiState<List<HyruleRegion>>>(UiState.Loading)
    val hyruleRegionsState: StateFlow<UiState<List<HyruleRegion>>> =
        _hyruleRegionsState.asStateFlow()

    private val _homeSearchHistory = MutableStateFlow<List<String>>(loadHomeSearchHistory())
    val homeSearchHistory: StateFlow<List<String>> = _homeSearchHistory.asStateFlow()

    private val _categorySearchHistory =
        MutableStateFlow<Map<String, List<String>>>(loadCategorySearchHistory())
    val categorySearchHistory: StateFlow<Map<String, List<String>>> =
        _categorySearchHistory.asStateFlow()

    private var lastLoadedCategory: CompendiumCategory = CompendiumCategory.CREATURES
    private var lastLoadedEntryId: Int = -1

    init {
        refreshHomeData(forceRefresh = false)
    }

    fun onEmailChanged(newValue: String) {
        _loginState.update {
            it.copy(email = newValue, emailErrorRes = null, generalErrorRes = null)
        }
    }

    fun onPasswordChanged(newValue: String) {
        _loginState.update {
            it.copy(password = newValue, passwordErrorRes = null, generalErrorRes = null)
        }
    }

    fun togglePasswordVisibility() {
        _loginState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun setHintDialogVisible(visible: Boolean) {
        _loginState.update { it.copy(showHintDialog = visible) }
    }

    fun attemptLogin(onSuccess: () -> Unit) {
        val current = _loginState.value
        val trimmedEmail = current.email.trim()
        val password = current.password

        if (trimmedEmail.isEmpty()) {
            audioManager.playLoginErrorSound()
            _loginState.update { it.copy(emailErrorRes = R.string.error_empty_email) }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            audioManager.playLoginErrorSound()
            _loginState.update { it.copy(emailErrorRes = R.string.error_invalid_email_format) }
            return
        }

        if (password.isEmpty()) {
            audioManager.playLoginErrorSound()
            _loginState.update { it.copy(passwordErrorRes = R.string.error_empty_password) }
            return
        }

        if (trimmedEmail != VALID_EMAIL || password != VALID_PASSWORD) {
            audioManager.playLoginErrorSound()
            _loginState.update {
                it.copy(generalErrorRes = R.string.error_invalid_credentials)
            }
            return
        }

        viewModelScope.launch {
            _loginState.update {
                it.copy(
                    isLoading = true,
                    emailErrorRes = null,
                    passwordErrorRes = null,
                    generalErrorRes = null
                )
            }
            _loggedInEmail.value = trimmedEmail
            audioManager.stopLoginBackgroundMusic()
            audioManager.playLoginSuccessSound()
            delay(1100L)
            _loginState.update { it.copy(isLoading = false) }
            onSuccess()
        }
    }

    fun refreshHomeData(forceRefresh: Boolean = true) {
        loadRecommendedEntries()
        loadAllCompendiumOverview(forceRefresh = forceRefresh)
        loadHyruleRegions(forceRefresh = forceRefresh)
    }

    fun loadHyruleRegions(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _hyruleRegionsState.value = UiState.Loading
            runCatching {
                repository.getHyruleRegions(forceRefresh)
            }.onSuccess { regions ->
                _hyruleRegionsState.value = UiState.Success(regions)
            }.onFailure { throwable ->
                _hyruleRegionsState.value = mapExceptionToError(throwable)
            }
        }
    }

    fun loadRecommendedEntries() {
        viewModelScope.launch {
            _recommendedState.value = UiState.Loading
            runCatching {
                repository.getRecommendedEntries()
            }.onSuccess { recommended ->
                _recommendedState.value = UiState.Success(recommended)
            }.onFailure { throwable ->
                _recommendedState.value = mapExceptionToError(throwable)
            }
        }
    }

    fun loadAllCompendiumOverview(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _zonesState.value = UiState.Loading
            runCatching {
                repository.loadAllEntries(forceRefresh)
            }.onSuccess { byCategory ->
                _categoryCounts.value = byCategory.mapValues { it.value.size }
                val flattened = byCategory.values.flatten().sortedBy { it.id }
                _allEntries.value = flattened
                val zones = repository.buildHyruleZones(flattened)
                _selectedZoneIndex.value = 0
                _zonesState.value = UiState.Success(zones)
            }.onFailure { throwable ->
                if (forceRefresh) {
                    _allEntries.value = emptyList()
                }
                _zonesState.value = mapExceptionToError(throwable)
            }
        }
    }

    fun selectZone(index: Int) {
        val zones = (_zonesState.value as? UiState.Success)?.data ?: return
        if (index in zones.indices) {
            _selectedZoneIndex.value = index
            audioManager.playSelectSound()
        }
    }

    fun nextZone() {
        val zones = (_zonesState.value as? UiState.Success)?.data ?: return
        if (zones.size > 1) {
            _selectedZoneIndex.update { (it + 1) % zones.size }
            audioManager.playSelectSound()
        }
    }

    fun loadCategory(category: CompendiumCategory, forceRefresh: Boolean = false) {
        lastLoadedCategory = category
        viewModelScope.launch {
            _categoryEntriesState.value = UiState.Loading
            runCatching {
                repository.getEntriesByCategory(category, forceRefresh)
            }.onSuccess { entries ->
                _categoryCounts.update { current ->
                    current + (category to entries.size)
                }
                _categoryEntriesState.value = UiState.Success(entries)
            }.onFailure { throwable ->
                _categoryEntriesState.value = mapExceptionToError(throwable)
            }
        }
    }

    fun retryCategory() {
        loadCategory(lastLoadedCategory, forceRefresh = true)
    }

    fun loadEntryDetail(entryId: Int, forceRefresh: Boolean = false) {
        lastLoadedEntryId = entryId
        viewModelScope.launch {
            _entryDetailState.value = UiState.Loading
            runCatching {
                repository.getEntryById(entryId, forceRefresh)
            }.onSuccess { entry ->
                _entryDetailState.value = UiState.Success(entry)
            }.onFailure { throwable ->
                _entryDetailState.value = mapExceptionToError(throwable)
            }
        }
    }

    fun retryEntryDetail() {
        if (lastLoadedEntryId > 0) {
            loadEntryDetail(lastLoadedEntryId, forceRefresh = true)
        }
    }

    fun recordHomeSearch(query: String) {
        val normalized = query.trim()
        if (normalized.isEmpty()) return
        val updated = buildList {
            add(normalized)
            addAll(_homeSearchHistory.value.filterNot { it.equals(normalized, ignoreCase = true) })
        }.take(MAX_SEARCH_HISTORY)
        if (updated == _homeSearchHistory.value) return
        _homeSearchHistory.value = updated
        persistHomeSearchHistory(updated)
    }

    fun removeHomeSearchHistoryItem(query: String) {
        val updated = _homeSearchHistory.value.filterNot { it.equals(query, ignoreCase = true) }
        _homeSearchHistory.value = updated
        persistHomeSearchHistory(updated)
    }

    fun clearHomeSearchHistory() {
        _homeSearchHistory.value = emptyList()
        persistHomeSearchHistory(emptyList())
    }

    fun recordCategorySearch(category: CompendiumCategory, query: String) {
        val normalized = query.trim()
        if (normalized.isEmpty() || category == CompendiumCategory.TREASURE) return
        val existing = _categorySearchHistory.value[category.apiPath].orEmpty()
        val updatedList = buildList {
            add(normalized)
            addAll(existing.filterNot { it.equals(normalized, ignoreCase = true) })
        }.take(MAX_SEARCH_HISTORY)
        if (updatedList == existing) return
        val updatedMap = _categorySearchHistory.value + (category.apiPath to updatedList)
        _categorySearchHistory.value = updatedMap
        persistCategorySearchHistory(updatedMap)
    }

    fun removeCategorySearchHistoryItem(category: CompendiumCategory, query: String) {
        val existing = _categorySearchHistory.value[category.apiPath].orEmpty()
        val updatedList = existing.filterNot { it.equals(query, ignoreCase = true) }
        val updatedMap = if (updatedList.isEmpty()) {
            _categorySearchHistory.value - category.apiPath
        } else {
            _categorySearchHistory.value + (category.apiPath to updatedList)
        }
        _categorySearchHistory.value = updatedMap
        persistCategorySearchHistory(updatedMap)
    }

    fun clearCategorySearchHistory(category: CompendiumCategory) {
        val updatedMap = _categorySearchHistory.value - category.apiPath
        _categorySearchHistory.value = updatedMap
        persistCategorySearchHistory(updatedMap)
    }

    private fun loadHomeSearchHistory(): List<String> {
        val json = prefs.getString(KEY_HOME_SEARCH_HISTORY, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun persistHomeSearchHistory(list: List<String>) {
        prefs.edit().putString(KEY_HOME_SEARCH_HISTORY, gson.toJson(list)).apply()
    }

    private fun loadCategorySearchHistory(): Map<String, List<String>> {
        val json = prefs.getString(KEY_CATEGORY_SEARCH_HISTORY, null) ?: return emptyMap()
        return runCatching {
            val type = object : TypeToken<Map<String, List<String>>>() {}.type
            gson.fromJson<Map<String, List<String>>>(json, type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    private fun persistCategorySearchHistory(map: Map<String, List<String>>) {
        prefs.edit().putString(KEY_CATEGORY_SEARCH_HISTORY, gson.toJson(map)).apply()
    }

    fun startLoginMusic() {
        audioManager.startLoginBackgroundMusic()
    }

    fun stopLoginMusic() {
        audioManager.stopLoginBackgroundMusic()
    }

    fun startMainMusic() {
        audioManager.startMainBackgroundMusic()
    }

    fun stopMainMusic() {
        audioManager.stopMainBackgroundMusic()
    }

    fun onAppBackgrounded() {
        audioManager.onAppBackgrounded()
    }

    fun onAppForegrounded() {
        audioManager.onAppForegrounded()
    }

    fun playSelectionSfx() {
        audioManager.playSelectSound()
    }

    fun toggleAudioMute() {
        audioManager.toggleMute()
    }

    private fun mapExceptionToError(throwable: Throwable): UiState.Error {
        return when (throwable) {
            is HttpException -> UiState.Error(
                errorType = NetworkErrorType.HTTP_ERROR,
                httpCode = throwable.code()
            )
            is SocketTimeoutException -> UiState.Error(
                errorType = NetworkErrorType.TIMEOUT
            )
            is UnknownHostException,
            is ConnectException,
            is IOException -> UiState.Error(
                errorType = NetworkErrorType.NO_INTERNET
            )
            else -> UiState.Error(
                errorType = NetworkErrorType.UNKNOWN
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.releaseAll()
    }

    companion object {
        private const val VALID_EMAIL = "tallercmovil@gmail.com"
        private const val VALID_PASSWORD = "t4ll3rcm0v1l?"
        private const val PREFS_NAME = "hyrule_compendium_prefs"
        private const val KEY_HOME_SEARCH_HISTORY = "home_search_history"
        private const val KEY_CATEGORY_SEARCH_HISTORY = "category_search_history"
        private const val MAX_SEARCH_HISTORY = 10
    }
}
