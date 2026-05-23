package com.sakina.app.unit.uistate

import com.sakina.app.data.mosque.Mosque
import com.sakina.app.presentation.screens.community.FindMosqueUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class MosqueSearchNameTest {
    @Test
        fun `mosque search matches name`() {
        // Checks that mosque search filters by name.
            val state = FindMosqueUIState(
                mosques = listOf(
                    Mosque(mosqueId = "1", name = "East London Mosque", address = "Whitechapel"),
                    Mosque(mosqueId = "2", name = "Central Mosque", address = "Regent Park")
                ),
                searchQuery = "east"
            )
    
            assertEquals("East London Mosque", state.filteredMosques.single().name)
        }
}
