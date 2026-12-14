package dev.fabik.bluetoothhid.utils

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class PreferenceStoreTest {
    @Test
    fun observerFollowsProfileSwitchesWithoutRestarting() = runBlocking {
        val template = stringPreferencesKey("template_text")
        val defaultData = MutableStateFlow(preferencesOf(template to "{CODE}abc"))
        val extraData = MutableStateFlow(preferencesOf(template to "{CODE}*123"))
        val defaultStore = mock<DataStore<Preferences>>()
        val extraStore = mock<DataStore<Preferences>>()
        whenever(defaultStore.data).thenReturn(defaultData)
        whenever(extraStore.data).thenReturn(extraData)

        val activeStore = MutableStateFlow(defaultStore)
        withTimeout(5000) {
            val updates = activeStore.observePreferences().produceIn(this)
            assertEquals("{CODE}abc", updates.receive()[template])

            activeStore.value = extraStore
            assertEquals("{CODE}*123", updates.receive()[template])
            assertEquals(0, defaultData.subscriptionCount.value)

            extraData.value = preferencesOf(template to "{CODE}xyz")
            assertEquals("{CODE}xyz", updates.receive()[template])

            activeStore.value = defaultStore
            assertEquals("{CODE}abc", updates.receive()[template])
            assertEquals(0, extraData.subscriptionCount.value)
            updates.cancel()
        }
    }
}
