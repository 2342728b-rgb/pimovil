package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONObject

@Entity(tableName = "analyses")
data class PimovilAnalysis(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String,
    val height_mm: Double,
    val width_mm: Double,
    val thickness_mm: Double,
    val camera_bump_mm: Double,
    val weight_g: Double,
    val screen_size_inches: Double,
    val chipset: String,
    val ram: String,
    val battery: String,
    val camera_specs: String,
    val detected_price_eur: Double,
    val lowest_web_price_eur: Double,
    val discount_coupon: String,
    val hardware_score: Double,
    val longevity_verdict: String,
    val pocket_fit: String,
    val thumb_reach_percentage: Int,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Converts to strict JSON string as specified by the pimovil ecosystem requirements.
     */
    fun toStrictJson(): String {
        val json = JSONObject()
        json.put("name", name)
        json.put("brand", brand)
        json.put("height_mm", height_mm)
        json.put("width_mm", width_mm)
        json.put("thickness_mm", thickness_mm)
        json.put("camera_bump_mm", camera_bump_mm)
        json.put("weight_g", weight_g)
        json.put("screen_size_inches", screen_size_inches)
        json.put("chipset", chipset)
        json.put("ram", ram)
        json.put("battery", battery)
        json.put("camera_specs", camera_specs)
        json.put("detected_price_eur", detected_price_eur.toInt())
        json.put("lowest_web_price_eur", lowest_web_price_eur.toInt())
        json.put("discount_coupon", discount_coupon)
        json.put("hardware_score", hardware_score)
        json.put("longevity_verdict", longevity_verdict)
        json.put("pocket_fit", pocket_fit)
        json.put("thumb_reach_percentage", thumb_reach_percentage)
        return json.toString(2)
    }
}
