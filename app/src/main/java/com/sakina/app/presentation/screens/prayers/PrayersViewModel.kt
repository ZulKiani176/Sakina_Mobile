package com.sakina.app.presentation.screens.prayers

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.prayer.CachedPrayerTimes
import com.sakina.app.data.prayer.Prayer
import com.sakina.app.data.prayer.PrayerRepository
import com.sakina.app.data.prayer.PrayerStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class PrayersViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val prayerRepository: PrayerRepository
) : ViewModel() {

    var uiState by mutableStateOf(PrayersUIState(date = todayIso()))
        private set

    init {
        observeTodayLog()
        startCountdownTicker()
    }

    fun loadForLocation(latitude: Double, longitude: Double) {
        uiState = uiState.copy(
            latitude = latitude,
            longitude = longitude,
            locationMessage = "Location ready",
            errorMessage = null
        )
        loadPrayerTimes(isRefresh = false)
    }

    fun refresh() {
        loadPrayerTimes(isRefresh = true)
    }

    fun onLocationUnavailable(message: String) {
        uiState = uiState.copy(
            isLoadingTimes = false,
            isRefreshing = false,
            locationMessage = message,
            errorMessage = null
        )
    }

    fun cyclePrayerStatus(prayer: Prayer) {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        val nextStatus = when (statusFor(prayer)) {
            PrayerStatus.NOT_LOGGED -> PrayerStatus.ON_TIME
            PrayerStatus.ON_TIME -> PrayerStatus.LATE
            PrayerStatus.LATE -> PrayerStatus.MISSED
            PrayerStatus.MISSED -> PrayerStatus.NOT_LOGGED
        }

        uiState = uiState.copy(updatingPrayer = prayer, errorMessage = null)
        viewModelScope.launch {
            when (val response = prayerRepository.updatePrayerStatus(uid, uiState.date, prayer, nextStatus)) {
                is Response.Success -> {
                    uiState = uiState.copy(updatingPrayer = null)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        updatingPrayer = null,
                        errorMessage = friendlyError(response.e)
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    fun prayerRows(): List<PrayerRowUI> {
        val times = uiState.prayerTimes ?: return emptyList()
        return listOf(
            PrayerRowUI(Prayer.FAJR, "Fajr", times.fajr, statusFor(Prayer.FAJR)),
            PrayerRowUI(null, "Sunrise", times.sunrise),
            PrayerRowUI(Prayer.DHUHR, "Dhuhr", times.dhuhr, statusFor(Prayer.DHUHR)),
            PrayerRowUI(Prayer.ASR, "Asr", times.asr, statusFor(Prayer.ASR)),
            PrayerRowUI(Prayer.MAGHRIB, "Maghrib", times.maghrib, statusFor(Prayer.MAGHRIB)),
            PrayerRowUI(Prayer.ISHA, "Isha", times.isha, statusFor(Prayer.ISHA))
        )
    }

    private fun loadPrayerTimes(isRefresh: Boolean) {
        val latitude = uiState.latitude
        val longitude = uiState.longitude
        if (latitude == null || longitude == null) {
            uiState = uiState.copy(locationMessage = "Location permission is needed for prayer times")
            return
        }

        uiState = uiState.copy(
            isLoadingTimes = !isRefresh,
            isRefreshing = isRefresh,
            errorMessage = null
        )

        viewModelScope.launch {
            when (val response = prayerRepository.getPrayerTimes(uiState.date, latitude, longitude)) {
                is Response.Success -> {
                    uiState = uiState.copy(
                        prayerTimes = response.data,
                        isLoadingTimes = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                    updateCountdown(response.data)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoadingTimes = false,
                        isRefreshing = false,
                        errorMessage = friendlyError(response.e)
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun observeTodayLog() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            prayerRepository.observePrayerLog(uid, uiState.date).collectLatest { response ->
                when (response) {
                    is Response.Success -> uiState = uiState.copy(prayerLog = response.data)
                    is Response.Failure -> uiState = uiState.copy(errorMessage = friendlyError(response.e))
                    Response.Loading -> Unit
                }
            }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                uiState.prayerTimes?.let { updateCountdown(it) }
                delay(30_000)
            }
        }
    }

    private fun updateCountdown(times: CachedPrayerTimes) {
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

    private fun statusFor(prayer: Prayer): PrayerStatus {
        val log = uiState.prayerLog ?: return PrayerStatus.NOT_LOGGED
        return when (prayer) {
            Prayer.FAJR -> log.fajr
            Prayer.DHUHR -> log.dhuhr
            Prayer.ASR -> log.asr
            Prayer.MAGHRIB -> log.maghrib
            Prayer.ISHA -> log.isha
        }
    }

    private fun parseTime(value: String): LocalTime {
        return LocalTime.parse(value.take(5), DateTimeFormatter.ofPattern("HH:mm"))
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to update this prayer log"
            else -> "Could not load prayer information"
        }
    }

    private fun todayIso(): String {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}
