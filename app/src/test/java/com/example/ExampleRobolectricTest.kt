package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.PimovilAnalyzerEngine
import com.example.data.repository.CatalogRepository
import com.example.ui.components.ScaleReference
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pimovil", appName)
    }

    @Test
    fun `test Pimovil strict json schema with Robolectric`() {
        val analysis = PimovilAnalyzerEngine.analyzeInput("Xiaomi 14 Ultra")
        val jsonStr = analysis.toStrictJson()
        assertNotNull(jsonStr)

        val json = JSONObject(jsonStr)
        assertTrue(json.has("name"))
        assertTrue(json.has("brand"))
        assertTrue(json.has("height_mm"))
        assertTrue(json.has("width_mm"))
        assertTrue(json.has("thickness_mm"))
        assertTrue(json.has("camera_bump_mm"))
        assertTrue(json.has("weight_g"))
        assertTrue(json.has("screen_size_inches"))
        assertTrue(json.has("chipset"))
        assertTrue(json.has("ram"))
        assertTrue(json.has("battery"))
        assertTrue(json.has("camera_specs"))
        assertTrue(json.has("detected_price_eur"))
        assertTrue(json.has("lowest_web_price_eur"))
        assertTrue(json.has("discount_coupon"))
        assertTrue(json.has("hardware_score"))
        assertTrue(json.has("longevity_verdict"))
        assertTrue(json.has("pocket_fit"))
        assertTrue(json.has("thumb_reach_percentage"))

        assertEquals("Xiaomi 14 Ultra", json.getString("name"))
        assertEquals("Xiaomi", json.getString("brand"))
        assertEquals(161.4, json.getDouble("height_mm"), 0.01)
        assertEquals(75.3, json.getDouble("width_mm"), 0.01)
        assertEquals(9.2, json.getDouble("thickness_mm"), 0.01)
        assertEquals(14.0, json.getDouble("camera_bump_mm"), 0.01)
        assertEquals(220.0, json.getDouble("weight_g"), 0.01)
        assertEquals(6.73, json.getDouble("screen_size_inches"), 0.01)
        assertTrue(json.getString("discount_coupon").startsWith("PIMOVIL"))
    }

    @Test
    fun `test MainActivity is present in com example package`() {
        val activityClass = Class.forName("com.example.MainActivity")
        assertNotNull(activityClass)
        assertEquals(MainActivity::class.java, activityClass)
    }

    @Test
    fun `test comprehensive catalog contains verified smartphones`() {
        val catalog = PimovilAnalyzerEngine.COMPREHENSIVE_CATALOG
        assertTrue(catalog.size >= 8)
        val brands = catalog.map { it.brand }.toSet()
        assertTrue(brands.contains("Apple"))
        assertTrue(brands.contains("Samsung"))
        assertTrue(brands.contains("Xiaomi"))
        assertTrue(brands.contains("Google"))
        assertTrue(brands.contains("Nothing"))
    }

    @Test
    fun `test CatalogRepository parses 100+ devices with physical dimensions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CatalogRepository(context)
        val devices = repo.getDevices()

        assertTrue("Expected at least 90 parsed smartphones, found ${devices.size}", devices.size >= 90)

        val first = devices.first()
        assertTrue(first.name.contains("iPhone 16 Pro Max", ignoreCase = true))
        assertEquals("Apple", first.brand)
        assertEquals(163.0, first.height_mm, 0.5)
        assertEquals(77.6, first.width_mm, 0.5)
        assertEquals(8.25, first.thickness_mm, 0.5)
        assertEquals(227.0, first.weight_g, 1.0)
        assertTrue(first.materials.contains("Titanio", ignoreCase = true))
        assertTrue(first.ip_rating.contains("IP68", ignoreCase = true))

        val analysis = first.toPimovilAnalysis()
        assertNotNull(analysis)
        assertEquals(first.name, analysis.name)
        assertEquals(first.height_mm, analysis.height_mm, 0.01)
    }

    @Test
    fun `test discovery filters and scale reference objects`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CatalogRepository(context)
        val devices = repo.getDevices()

        val iphone = devices.first { it.name.contains("16 Pro Max", true) }
        assertTrue(iphone.hasWifi7)
        assertTrue(iphone.hasLtpo)
        assertTrue(iphone.hasIp68OrIp69)
        assertTrue(iphone.hasTitanium)
        assertTrue(iphone.isBestCamera)

        // Scale Reference constants
        assertEquals(85.6, ScaleReference.CREDIT_CARD.height_mm, 0.1)
        assertEquals(53.98, ScaleReference.CREDIT_CARD.width_mm, 0.1)
        assertEquals(0.76, ScaleReference.CREDIT_CARD.thickness_mm, 0.1)
    }
}
