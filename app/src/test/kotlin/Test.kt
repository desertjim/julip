package org.example.app

import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue
class Test {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setUp() {
            // Unfortunately due to rate limiting the cleanup takes a bit
            val helper = NetworkApiHelper.createNetworkApiHelper()

            val cleanUp = mutableListOf<CelestialPosition>()
            for (column in 0..30) {
                for (row in 0..30) {
                    cleanUp.add(Polyanet(column, row))
                }
            }

            val placer = CelestialPlacer(helper)
            placer.clear(cleanUp.toMutableList())
        }
    }

    @Test
    fun `Verify that the the logic for parsing and placing celestial bodies works`(){
        val helper = NetworkApiHelper.createNetworkApiHelper()
        val items = helper.getLevelGoal()
        val placer = CelestialPlacer(helper)

        placer.place(items.toMutableList())
        assertTrue(helper.verifyResult(), "The result was not found to be true")
    }
}