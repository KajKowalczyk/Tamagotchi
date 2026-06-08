package com.example.tamagotchi_app.data

import android.content.SharedPreferences
import com.example.tamagotchi_app.character.Character
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SharedPreferencesTest : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()
    private val listeners = mutableSetOf<SharedPreferences.OnSharedPreferenceChangeListener>()

    override fun getAll(): Map<String, *> = map

    override fun getString(key: String, defValue: String?): String? =
        (map[key] as? String) ?: defValue

    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? =
        (map[key] as? Set<*>)?.filterIsInstance<String>()?.toSet() ?: defValues

    override fun getInt(key: String, defValue: Int): Int =
        (map[key] as? Int) ?: defValue

    override fun getLong(key: String, defValue: Long): Long =
        (map[key] as? Long) ?: defValue

    override fun getFloat(key: String, defValue: Float): Float =
        (map[key] as? Float) ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean =
        (map[key] as? Boolean) ?: defValue

    override fun contains(key: String): Boolean = map.containsKey(key)

    override fun edit(): SharedPreferences.Editor = FakeEditor()

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        listeners.add(listener)
    }

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        listeners.remove(listener)
    }

    inner class FakeEditor : SharedPreferences.Editor {
        private val tempMap = HashMap(map)

        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }

        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            tempMap[key] = values
            return this
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }

        override fun remove(key: String): SharedPreferences.Editor {
            tempMap.remove(key)
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            tempMap.clear()
            return this
        }

        override fun commit(): Boolean {
            map.clear()
            map.putAll(tempMap)
            for (listener in listeners) {
                for (key in tempMap.keys) {
                    listener.onSharedPreferenceChanged(this@SharedPreferencesTest, key)
                }
            }
            return true
        }

        override fun apply() {
            commit()
        }
    }
}

class SharedPreferencesIntegrationTest {

    @Test
    fun loadDataReturnsDefaultStateWhenPreferencesAreEmpty() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val character = Character()

        val loadedState = prefs.loadData(character)

        assertEquals(50, character.hunger)
        assertEquals(50, character.thirst)
        assertEquals(50, character.happiness)
        assertEquals(50, character.fatigue)
        assertEquals(0, character.age)
        assertEquals(5, character.weight)
        assertEquals(50, character.cleanliness)

        assertEquals(0f, loadedState.steps)
        assertEquals(-1f, loadedState.lastSensorTotal)
        assertEquals(8000, loadedState.dailyStepsGoal)
        assertFalse(loadedState.goalReachedToday)
        assertEquals(LocalDate.now().toString(), loadedState.dailyGoalDate)
        assertFalse(loadedState.eggHatched)
    }

    @Test
    fun saveDataPersistsStateCorrectlyAndLoadsItBack() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)
        val character = Character().apply {
            hunger = 20
            thirst = 30
            happiness = 40
            fatigue = 60
            age = 3
            weight = 8
            cleanliness = 10
        }

        prefs.saveData(
            character = character,
            steps = 1500f,
            lastSensorTotal = 6000f,
            dailyStepsGoal = 10000,
            goalReachedToday = true,
            dailyGoalDate = "2026-06-06",
            eggHatched = true
        )

        val newCharacter = Character()
        val loadedState = prefs.loadData(newCharacter)

        assertEquals(20, newCharacter.hunger)
        assertEquals(30, newCharacter.thirst)
        assertEquals(40, newCharacter.happiness)
        assertEquals(60, newCharacter.fatigue)
        assertEquals(3, newCharacter.age)
        assertEquals(8, newCharacter.weight)
        assertEquals(10, newCharacter.cleanliness)

        assertEquals(1500f, loadedState.steps)
        assertEquals(6000f, loadedState.lastSensorTotal)
        assertEquals(10000, loadedState.dailyStepsGoal)
        assertTrue(loadedState.goalReachedToday)
        assertEquals("2026-06-06", loadedState.dailyGoalDate)
        assertTrue(loadedState.eggHatched)
    }

    @Test
    fun saveClosingTimePersistsCurrentTimestamp() {
        val fakePrefs = SharedPreferencesTest()
        val prefs = CharacterPreferences(fakePrefs)

        val beforeTime = System.currentTimeMillis()
        prefs.saveClosingTime()
        val afterTime = System.currentTimeMillis()

        val savedTime = fakePrefs.getLong("closingTime", 0L)
        assertTrue(savedTime in beforeTime..afterTime)
    }
}
