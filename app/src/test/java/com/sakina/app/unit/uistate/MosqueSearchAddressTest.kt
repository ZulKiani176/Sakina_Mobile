package com.sakina.app.unit.uistate

import com.sakina.app.data.mosque.Mosque
import com.sakina.app.presentation.screens.community.FindMosqueUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class MosqueSearchAddressTest {
    @Test
        fun `mosque search matches address`() {
        // Checks that mosque search filters by address.
            val state = FindMosqueUIState(
                mosques = listOf(
                    Mosque(mosqueId = "1", name = "East London Mosque", address = "Whitechapel"),
                    Mosque(mosqueId = "2", name = "Central Mosque", address = "Regent Park")
                ),
                searchQuery = "regent"
            )
    
            assertEquals("Central Mosque", state.filteredMosques.single().name)
        }
}
