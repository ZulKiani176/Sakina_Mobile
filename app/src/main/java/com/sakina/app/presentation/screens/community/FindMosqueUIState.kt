package com.sakina.app.presentation.screens.community

import com.sakina.app.data.mosque.Mosque

data class FindMosqueUIState(
    val mosques: List<Mosque> = emptyList(),
    val searchQuery: String = "",
    val followedMosqueId: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val filteredMosques: List<Mosque>
        get() {
            val q = searchQuery.trim().lowercase()
            return if (q.isEmpty()) mosques
            else mosques.filter {
                it.name.lowercase().contains(q) ||
                        it.address.lowercase().contains(q)
            }
        }
}