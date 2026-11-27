package com.example.data.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Detailed technical specification of a smartphone in the πmovil ecosystem.
 * Formatted and parsed from the comprehensive catalog of 102 devices (2022-2026).
 */
data class CatalogDevice(
    val id: Int,
    val name: String,
    val brand: String,
    val year: Int,
    // Dimensiones físicas milimétricas exactas
    val height_mm: Double,
    val width_mm: Double,
    val thickness_mm: Double,
    val camera_bump_mm: Double,
    val weight_g: Double,
    val materials: String,
    val ip_rating: String,
    val special_features: String,
    // Pantalla
    val screen: String,
    val screen_size_inches: Double,
    val screen_type: String,
    val screen_nits: Int,
    // Hardware y Rendimiento
    val processor: String,
    val memory: String,
    val connectivity: String,
    // Cámaras
    val cameras: String,
    // Batería y Carga
    val battery: String,
    val battery_mah: Int,
    // Soporte
    val support: String,
    val support_years: Int,
    // Biomecánica & Arbitraje πmovil
    val pocket_fit: String,
    val thumb_reach_percentage: Int,
    val hardware_score: Double,
    val detected_price_eur: Double,
    val lowest_web_price_eur: Double,
    val discount_coupon: String
) {
    /**
     * Converts to [PimovilAnalysis] to enable direct inspection inside other analytical tools.
     */
    fun toPimovilAnalysis(): PimovilAnalysis {
        return PimovilAnalysis(
            name = name,
            brand = brand,
            height_mm = height_mm,
            width_mm = width_mm,
            thickness_mm = thickness_mm,
            camera_bump_mm = camera_bump_mm,
            weight_g = weight_g,
            screen_size_inches = screen_size_inches,
            chipset = processor,
            ram = memory.split("|").firstOrNull()?.trim() ?: memory,
            battery = battery,
            camera_specs = cameras,
            detected_price_eur = detected_price_eur,
            lowest_web_price_eur = lowest_web_price_eur,
            discount_coupon = discount_coupon,
            hardware_score = hardware_score,
            longevity_verdict = "Nota $hardware_score/10: Longevidad proyectada a $support_years años con soporte $support y chasis en $materials",
            pocket_fit = pocket_fit,
            thumb_reach_percentage = thumb_reach_percentage
        )
    }

    /**
     * Volume in cubic centimeters
     */
    val volume_cm3: Double
        get() = ((height_mm * width_mm * thickness_mm) / 1000.0).let { (it * 10.0).roundToInt() / 10.0 }

    // Helpers for Smart Discovery Rankings and Advanced Filters
    val hasWifi7: Boolean
        get() = connectivity.contains("Wi-Fi 7", ignoreCase = true)

    val hasLtpo: Boolean
        get() = screen.contains("LTPO", ignoreCase = true) || screen_type.contains("LTPO", ignoreCase = true)

    val hasFastCharge80W: Boolean
        get() = battery.contains("80W", ignoreCase = true) ||
                battery.contains("90W", ignoreCase = true) ||
                battery.contains("100W", ignoreCase = true) ||
                battery.contains("120W", ignoreCase = true) ||
                battery.contains("125W", ignoreCase = true) ||
                battery.contains("150W", ignoreCase = true) ||
                battery.contains("200W", ignoreCase = true)

    val hasIp68OrIp69: Boolean
        get() = ip_rating.contains("IP68", ignoreCase = true) || ip_rating.contains("IP69", ignoreCase = true)

    val has5PlusYearsSupport: Boolean
        get() = support_years >= 5

    val hasTitanium: Boolean
        get() = materials.contains("Titanio", ignoreCase = true)

    val has12GbRamOrMore: Boolean
        get() = memory.contains("12 GB", ignoreCase = true) ||
                memory.contains("16 GB", ignoreCase = true) ||
                memory.contains("24 GB", ignoreCase = true)

    val hasPeriscopeZoom: Boolean
        get() = cameras.contains("Periscopio", ignoreCase = true) ||
                cameras.contains("Tetraprisma", ignoreCase = true) ||
                cameras.contains("5x", ignoreCase = true) ||
                cameras.contains("10x", ignoreCase = true)

    val isCompact: Boolean
        get() = height_mm <= 152.0 || screen_size_inches <= 6.36 || width_mm <= 72.0

    val isGamingOrMaxPerformance: Boolean
        get() = processor.contains("Elite", ignoreCase = true) ||
                processor.contains("8 Gen 3", ignoreCase = true) ||
                processor.contains("8 Gen 2", ignoreCase = true) ||
                processor.contains("A18 Pro", ignoreCase = true) ||
                processor.contains("A17 Pro", ignoreCase = true) ||
                processor.contains("Dimensity 9400", ignoreCase = true) ||
                processor.contains("Dimensity 9300", ignoreCase = true) ||
                name.contains("ROG", ignoreCase = true) ||
                name.contains("RedMagic", ignoreCase = true)

    val isBestCamera: Boolean
        get() = cameras.contains("1\"", ignoreCase = true) ||
                cameras.contains("Periscopio", ignoreCase = true) ||
                name.contains("Ultra", ignoreCase = true) ||
                name.contains("Pro Max", ignoreCase = true) ||
                name.contains("Find X", ignoreCase = true) ||
                name.contains("Pixel 9 Pro", ignoreCase = true) ||
                name.contains("Pixel 8 Pro", ignoreCase = true) ||
                name.contains("Magic 7 Pro", ignoreCase = true) ||
                name.contains("Magic 6 Pro", ignoreCase = true)

    val isBestValue: Boolean
        get() = lowest_web_price_eur <= 699.0 && hardware_score >= 8.7

    val isBestBattery: Boolean
        get() = battery_mah >= 5400 || (battery_mah >= 5000 && hasFastCharge80W)
}
