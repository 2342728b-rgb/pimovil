package com.example

import com.example.data.ai.PimovilAnalyzerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testPimovilAnalyzerFields() {
        val analysis = PimovilAnalyzerEngine.analyzeInput("Xiaomi 14 Ultra")
        assertEquals("Xiaomi 14 Ultra", analysis.name)
        assertEquals("Xiaomi", analysis.brand)
        assertEquals(161.4, analysis.height_mm, 0.01)
        assertEquals(75.3, analysis.width_mm, 0.01)
        assertEquals(9.2, analysis.thickness_mm, 0.01)
        assertEquals(14.0, analysis.camera_bump_mm, 0.01)
        assertEquals(220.0, analysis.weight_g, 0.01)
        assertEquals(6.73, analysis.screen_size_inches, 0.01)
        assertEquals("Snapdragon 8 Gen 3 (4nm TSMC)", analysis.chipset)
        assertEquals("16 GB LPDDR5X", analysis.ram)
        assertEquals(1499.0, analysis.detected_price_eur, 0.01)
        assertEquals(1299.0, analysis.lowest_web_price_eur, 0.01)
        assertEquals("PIMOVILE70", analysis.discount_coupon)
        assertEquals(9.4, analysis.hardware_score, 0.01)
        assertEquals("Ajustado", analysis.pocket_fit)
        assertEquals(54, analysis.thumb_reach_percentage)
    }

    @Test
    fun testIPhoneAnalysis() {
        val analysis = PimovilAnalyzerEngine.analyzeInput("iPhone 16 Pro Max")
        assertEquals("Apple iPhone 16 Pro Max", analysis.name)
        assertEquals("Apple", analysis.brand)
        assertTrue(analysis.hardware_score >= 9.5)
        assertEquals(48, analysis.thumb_reach_percentage)
        assertEquals("Grande", analysis.pocket_fit)
    }
}
