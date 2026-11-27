package com.example.data.repository

import android.content.Context
import com.example.data.model.CatalogDevice
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import kotlin.math.roundToInt

class CatalogRepository(private val context: Context) {

    @Volatile
    private var cachedDevices: List<CatalogDevice>? = null

    fun getDevices(): List<CatalogDevice> {
        cachedDevices?.let { return it }
        synchronized(this) {
            cachedDevices?.let { return it }
            val loaded = loadDevicesFromAsset()
            cachedDevices = loaded
            return loaded
        }
    }

    private fun loadDevicesFromAsset(): List<CatalogDevice> {
        val devices = mutableListOf<CatalogDevice>()
        try {
            val inputStream = context.assets.open("devices_catalog.md")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val lines = reader.readLines()

            var currentBrand = "General"
            var currentDeviceIndex = 0
            var currentName = ""
            var currentYear = 2024
            var cuerpoText = ""
            var pantallaText = ""
            var procesadorText = ""
            var memoriasText = ""
            var conectividadText = ""
            var camarasText = ""
            var bateriaText = ""
            var soporteText = ""

            fun flushDevice() {
                if (currentName.isNotBlank()) {
                    val device = parseDevice(
                        id = currentDeviceIndex,
                        rawName = currentName,
                        brandContext = currentBrand,
                        year = currentYear,
                        cuerpo = cuerpoText.trim(),
                        pantalla = pantallaText.trim(),
                        procesador = procesadorText.trim(),
                        memorias = memoriasText.trim(),
                        conectividad = conectividadText.trim(),
                        camaras = camarasText.trim(),
                        bateria = bateriaText.trim(),
                        soporte = soporteText.trim()
                    )
                    devices.add(device)
                }
                cuerpoText = ""
                pantallaText = ""
                procesadorText = ""
                memoriasText = ""
                conectividadText = ""
                camarasText = ""
                bateriaText = ""
                soporteText = ""
            }

            var currentSection: String? = null

            for (rawLine in lines) {
                val line = rawLine.trim()

                if (line.startsWith("## ")) {
                    // Brand section
                    val header = line.removePrefix("## ").trim()
                    currentBrand = when {
                        header.contains("APPLE", ignoreCase = true) -> "Apple"
                        header.contains("SAMSUNG", ignoreCase = true) -> "Samsung"
                        header.contains("HONOR", ignoreCase = true) -> "Honor"
                        header.contains("XIAOMI", ignoreCase = true) -> "Xiaomi"
                        header.contains("PIXEL", ignoreCase = true) -> "Google Pixel"
                        header.contains("NOTHING", ignoreCase = true) -> "Nothing"
                        header.contains("ONEPLUS", ignoreCase = true) -> "OnePlus"
                        header.contains("OPPO", ignoreCase = true) -> "Oppo"
                        header.contains("MOTOROLA", ignoreCase = true) -> "Motorola"
                        else -> header
                    }
                    continue
                }

                if (line.startsWith("### ")) {
                    // New device entry
                    flushDevice()
                    val header = line.removePrefix("### ").trim()
                    // e.g. "1. Apple iPhone 16 Pro Max (2024)"
                    val indexMatch = Regex("""^(\d+)\.\s*(.*)""").find(header)
                    if (indexMatch != null) {
                        currentDeviceIndex = indexMatch.groupValues[1].toIntOrNull() ?: (devices.size + 1)
                        val nameAndYear = indexMatch.groupValues[2].trim()
                        val yearMatch = Regex("""\((202\d)\)""").find(nameAndYear)
                        if (yearMatch != null) {
                            currentYear = yearMatch.groupValues[1].toIntOrNull() ?: 2024
                            currentName = nameAndYear.replace(yearMatch.value, "").trim()
                        } else {
                            currentName = nameAndYear
                        }
                    } else {
                        currentName = header
                    }
                    currentSection = null
                    continue
                }

                // Check attribute line
                when {
                    line.startsWith("* **Cuerpo y Materiales:**") -> {
                        cuerpoText = line.removePrefix("* **Cuerpo y Materiales:**").trim()
                        currentSection = "cuerpo"
                    }
                    line.startsWith("* **Pantalla:**") -> {
                        pantallaText = line.removePrefix("* **Pantalla:**").trim()
                        currentSection = "pantalla"
                    }
                    line.startsWith("* **Procesador:**") -> {
                        procesadorText = line.removePrefix("* **Procesador:**").trim()
                        currentSection = "procesador"
                    }
                    line.startsWith("* **Memorias:**") -> {
                        memoriasText = line.removePrefix("* **Memorias:**").trim()
                        currentSection = "memorias"
                    }
                    line.startsWith("* **Conectividad:**") -> {
                        conectividadText = line.removePrefix("* **Conectividad:**").trim()
                        currentSection = "conectividad"
                    }
                    line.startsWith("* **Cámaras:**") -> {
                        val rest = line.removePrefix("* **Cámaras:**").trim()
                        camarasText = if (rest.isNotBlank()) rest else ""
                        currentSection = "camaras"
                    }
                    line.startsWith("* **Batería y Carga:**") -> {
                        bateriaText = line.removePrefix("* **Batería y Carga:**").trim()
                        currentSection = "bateria"
                    }
                    line.startsWith("* **Soporte y Actualizaciones:**") -> {
                        soporteText = line.removePrefix("* **Soporte y Actualizaciones:**").trim()
                        currentSection = "soporte"
                    }
                    line.startsWith("* ") || line.startsWith("- ") -> {
                        // Sub-bullet point (often in cameras)
                        val subText = line.trimStart('*', '-', ' ')
                        when (currentSection) {
                            "camaras" -> {
                                camarasText = if (camarasText.isBlank()) subText else "$camarasText | $subText"
                            }
                            "cuerpo" -> cuerpoText = "$cuerpoText $subText"
                            "pantalla" -> pantallaText = "$pantallaText $subText"
                            "bateria" -> bateriaText = "$bateriaText $subText"
                            else -> {}
                        }
                    }
                }
            }

            flushDevice()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return devices
    }

    private fun parseDevice(
        id: Int,
        rawName: String,
        brandContext: String,
        year: Int,
        cuerpo: String,
        pantalla: String,
        procesador: String,
        memorias: String,
        conectividad: String,
        camaras: String,
        bateria: String,
        soporte: String
    ): CatalogDevice {
        // Resolve Brand
        val brand = when {
            rawName.contains("iPhone", ignoreCase = true) || rawName.contains("Apple", ignoreCase = true) -> "Apple"
            rawName.contains("Galaxy", ignoreCase = true) || rawName.contains("Samsung", ignoreCase = true) -> "Samsung"
            rawName.contains("Honor", ignoreCase = true) -> "Honor"
            rawName.contains("Poco", ignoreCase = true) -> "POCO"
            rawName.contains("Redmi", ignoreCase = true) -> "Redmi"
            rawName.contains("Xiaomi", ignoreCase = true) -> "Xiaomi"
            rawName.contains("Pixel", ignoreCase = true) -> "Google Pixel"
            rawName.contains("Nothing", ignoreCase = true) -> "Nothing"
            rawName.contains("OnePlus", ignoreCase = true) -> "OnePlus"
            rawName.contains("Oppo", ignoreCase = true) -> "OPPO"
            rawName.contains("Realme", ignoreCase = true) -> "Realme"
            rawName.contains("Vivo", ignoreCase = true) -> "Vivo"
            rawName.contains("Motorola", ignoreCase = true) -> "Motorola"
            rawName.contains("Sony", ignoreCase = true) -> "Sony"
            rawName.contains("Asus", ignoreCase = true) || rawName.contains("ROG", ignoreCase = true) -> "Asus"
            rawName.contains("RedMagic", ignoreCase = true) || rawName.contains("Nubia", ignoreCase = true) -> "Nubia"
            else -> brandContext
        }

        // Parse Dimensions: e.g. "163 x 77.6 x 8.25 mm" or "161.4 x 73.3 x 7.91 mm"
        val dimRegex = Regex("""(\d+\.?\d*)\s*x\s*(\d+\.?\d*)\s*x\s*(\d+\.?\d*)\s*mm""", RegexOption.IGNORE_CASE)
        val dimMatch = dimRegex.find(cuerpo)
        val height = dimMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 162.0
        val width = dimMatch?.groupValues?.get(2)?.toDoubleOrNull() ?: 75.0
        val thickness = dimMatch?.groupValues?.get(3)?.toDoubleOrNull() ?: 8.2

        // Parse Weight: e.g. "227 g" or "199 g"
        val weightRegex = Regex("""(\d+\.?\d*)\s*g\b""", RegexOption.IGNORE_CASE)
        val weightMatch = weightRegex.find(cuerpo)
        val weight = weightMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 205.0

        // Parse IP rating: e.g. "IP68" or "IP69" or "IP54"
        val ipRegex = Regex("""(IP\d{2}[^|*,\n]*)""", RegexOption.IGNORE_CASE)
        val ipMatch = ipRegex.find(cuerpo)
        val ipRating = ipMatch?.groupValues?.get(1)?.trim() ?: "Resistente a salpicaduras"

        // Materials & Special Features
        val parts = cuerpo.split("|").map { it.trim() }
        val materials = parts.firstOrNull { it.contains("Titanio", true) || it.contains("Aluminio", true) || it.contains("Cristal", true) || it.contains("Ceramic", true) || it.contains("Cuero", true) || it.contains("Polímero", true) || it.contains("Plástico", true) }
            ?: (if (parts.size >= 3) parts[2] else "Chasis de alta resistencia")

        val specialFeatures = parts.lastOrNull { it.contains("Botón", true) || it.contains("Glyph", true) || it.contains("Stylus", true) || it.contains("Gatillos", true) || it.contains("Bisagra", true) || it.contains("Ventilador", true) }
            ?: ""

        // Camera Bump estimation: Flagships with big lenses ~11.5 - 14.5mm total, normals ~9.5 - 11.0mm
        val isMegaCamera = camaras.contains("1\"", true) || camaras.contains("Periscopio", true) || rawName.contains("Ultra", true) || rawName.contains("Pro Max", true)
        val cameraBump = if (isMegaCamera) (thickness + 3.8).let { (it * 10.0).roundToInt() / 10.0 } else (thickness + 2.2).let { (it * 10.0).roundToInt() / 10.0 }

        // Screen size: e.g. "6.9\""
        val screenRegex = Regex("""(\d+\.?\d*)["”]""")
        val screenMatch = screenRegex.find(pantalla)
        val screenSize = screenMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 6.7

        // Screen Nits
        val nitsRegex = Regex("""(\d+)\s*nits""", RegexOption.IGNORE_CASE)
        val nitsMatch = nitsRegex.find(pantalla)
        val screenNits = nitsMatch?.groupValues?.get(1)?.toIntOrNull() ?: 2000

        // Screen type
        val screenType = when {
            pantalla.contains("LTPO", true) -> "LTPO OLED 120Hz"
            pantalla.contains("AMOLED", true) -> "AMOLED"
            pantalla.contains("OLED", true) -> "OLED"
            else -> "Super Display"
        }

        // Battery mAh
        val mahRegex = Regex("""(\d{4,5})\s*mAh""", RegexOption.IGNORE_CASE)
        val mahMatch = mahRegex.find(bateria)
        val batteryMah = mahMatch?.groupValues?.get(1)?.toIntOrNull() ?: 5000

        // Support years
        val supportYearsRegex = Regex("""(\d+)\s*años""", RegexOption.IGNORE_CASE)
        val supportYearsMatch = supportYearsRegex.find(soporte)
        val supportYears = supportYearsMatch?.groupValues?.get(1)?.toIntOrNull() ?: (if (brand == "Apple" || brand == "Google Pixel" || brand == "Samsung") 7 else 5)

        // Pocket Fit based on dimensions
        val pocketFit = when {
            height <= 150.0 && width <= 72.0 -> "Compacto"
            height <= 161.0 && width <= 75.5 -> "Óptimo"
            height <= 164.0 && width <= 77.5 -> "Ajustado"
            else -> "Grande"
        }

        // Thumb reach based on width
        val thumbReach = when {
            width <= 71.5 -> 78
            width <= 73.5 -> 70
            width <= 75.5 -> 62
            width <= 77.5 -> 53
            else -> 46
        }

        // Hardware Score (1 to 10 scale)
        val baseScore = when {
            rawName.contains("Ultra", true) || rawName.contains("Pro Max", true) -> 9.6
            rawName.contains("Pro", true) || rawName.contains("Plus", true) -> 9.2
            rawName.contains("Fold", true) || rawName.contains("Magic V", true) -> 9.4
            rawName.contains("Lite", true) || rawName.contains("Play", true) -> 8.2
            else -> 8.8
        }
        val hardwareScore = ((baseScore + ((year - 2022) * 0.1)) * 10.0).roundToInt() / 10.0

        // Estimated Pricing & Coupons
        val detectedPrice = when {
            rawName.contains("Ultra", true) || rawName.contains("Pro Max", true) || rawName.contains("Fold", true) -> 1449.0
            rawName.contains("Pro", true) -> 1199.0
            rawName.contains("Plus", true) -> 999.0
            rawName.contains("Lite", true) -> 349.0
            year == 2024 || year == 2025 -> 899.0
            else -> 699.0
        }
        val discount = if (detectedPrice > 1000) 150.0 else if (detectedPrice > 600) 80.0 else 40.0
        val lowestWebPrice = detectedPrice - discount
        val coupon = "PIMOVIL${discount.toInt()}"

        return CatalogDevice(
            id = id,
            name = rawName,
            brand = brand,
            year = year,
            height_mm = height,
            width_mm = width,
            thickness_mm = thickness,
            camera_bump_mm = cameraBump,
            weight_g = weight,
            materials = materials,
            ip_rating = ipRating,
            special_features = specialFeatures,
            screen = pantalla.ifBlank { "$screenSize\" Super Display" },
            screen_size_inches = screenSize,
            screen_type = screenType,
            screen_nits = screenNits,
            processor = procesador.ifBlank { "Procesador de alto rendimiento" },
            memory = memorias.ifBlank { "8 GB / 256 GB" },
            connectivity = conectividad.ifBlank { "5G | Wi-Fi | Bluetooth | NFC" },
            cameras = camaras.ifBlank { "Sistema avanzado de cámaras multicapa" },
            battery = bateria.ifBlank { "$batteryMah mAh con carga rápida" },
            battery_mah = batteryMah,
            support = soporte.ifBlank { "$supportYears años de soporte y parches de seguridad" },
            support_years = supportYears,
            pocket_fit = pocketFit,
            thumb_reach_percentage = thumbReach,
            hardware_score = hardwareScore.coerceIn(7.5, 9.9),
            detected_price_eur = detectedPrice,
            lowest_web_price_eur = lowestWebPrice,
            discount_coupon = coupon
        )
    }
}
