package com.sakina.app.presentation.screens.home

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.prayer.CachedPrayerTimes
import com.sakina.app.data.prayer.PrayerRepository
import com.sakina.app.data.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val mosqueRepository: MosqueRepository,
    private val prayerRepository: PrayerRepository
) : ViewModel() {

    var uiState by mutableStateOf(HomeUIState())
        private set

    init {
        loadHome()
    }

    @Suppress("unused")
    fun refresh() = loadHome()

    fun loadPrayerSummary(latitude: Double, longitude: Double) {
        uiState = uiState.copy(
            latitude = latitude,
            longitude = longitude,
            isLoadingPrayerTimes = true,
            prayerMessage = null
        )

        viewModelScope.launch {
            when (val response = prayerRepository.getPrayerTimes(todayIso(), latitude, longitude)) {
                is Response.Success -> {
                    updateNextPrayer(response.data)
                    uiState = uiState.copy(
                        isLoadingPrayerTimes = false,
                        prayerMessage = null
                    )
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoadingPrayerTimes = false,
                        prayerMessage = "Open Prayers to refresh times"
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    fun onPrayerLocationUnavailable(message: String) {
        uiState = uiState.copy(
            isLoadingPrayerTimes = false,
            prayerMessage = message
        )
    }

    private fun loadHome() {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            
            when (val profileResponse = userRepository.getUserProfile(uid)) {
                is Response.Success -> {
                    val user = profileResponse.data
                    uiState = uiState.copy(user = user, isLoading = false)

                    
                    user.followedMosqueId?.let { mosqueId ->
                        observeAnnouncements(mosqueId)
                    }
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load your profile"
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun observeAnnouncements(mosqueId: String) {
        viewModelScope.launch {
            mosqueRepository.observeAnnouncements(mosqueId).collectLatest { response ->
                when (response) {
                    is Response.Success -> {
                        uiState = uiState.copy(
                            recentAnnouncements = response.data.take(3)
                        )
                    }
                    is Response.Failure -> Unit
                    Response.Loading -> Unit
                }
            }
        }
    }

    private fun updateNextPrayer(times: CachedPrayerTimes) {
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val prayerTimes = listOf(
            "Fajr" to parseTime(times.fajr),
            "Dhuhr" to parseTime(times.dhuhr),
            "Asr" to parseTime(times.asr),
            "Maghrib" to parseTime(times.maghrib),
            "Isha" to parseTime(times.isha)
        )

        val nextToday = prayerTimes
            .map { (name, time) -> name to LocalDateTime.of(today, time) }
            .firstOrNull { (_, dateTime) -> dateTime.isAfter(now) }

        val next = nextToday ?: ("Fajr" to LocalDateTime.of(tomorrow, parseTime(times.fajr)))
        val duration = Duration.between(now, next.second)
        val hours = duration.toHours()
        val minutes = duration.minusHours(hours).toMinutes()

        uiState = uiState.copy(
            nextPrayerName = next.first,
            nextPrayerTime = next.second.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
            countdownToNextPrayer = "${hours}h ${minutes}m"
        )
    }

    private fun parseTime(value: String): LocalTime {
        return LocalTime.parse(value.take(5), DateTimeFormatter.ofPattern("HH:mm"))
    }

    private fun todayIso(): String {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}
