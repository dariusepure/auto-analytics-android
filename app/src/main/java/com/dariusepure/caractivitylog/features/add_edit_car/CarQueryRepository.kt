package com.dariusepure.caractivitylog.features.add_edit_car

import android.net.Uri
import android.util.Log
import com.dariusepure.caractivitylog.core.domain.ScannedCarData
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class CarQueryTrimsResponse(
    @SerialName("Trims") val trims: List<CarQueryTrim> = emptyList()
)

@Serializable
data class CarQueryTrim(
    @SerialName("model_id") val modelId: String? = null,
    @SerialName("model_make_id") val makeId: String? = null,
    @SerialName("make_display") val makeDisplay: String? = null,
    @SerialName("model_name") val modelName: String? = null,
    @SerialName("model_trim") val trim: String? = null,
    @SerialName("model_year") val year: String? = null,
    @SerialName("model_body") val body: String? = null,
    @SerialName("model_engine_position") val enginePosition: String? = null,
    @SerialName("model_engine_cc") val engineCc: String? = null,
    @SerialName("model_engine_cyl") val engineCyl: String? = null,
    @SerialName("model_engine_type") val engineType: String? = null,
    @SerialName("model_engine_valves_per_cyl") val valvesPerCyl: String? = null,
    @SerialName("model_engine_power_ps") val powerPs: String? = null,
    @SerialName("model_engine_torque_nm") val torqueNm: String? = null,
    @SerialName("model_engine_fuel") val fuel: String? = null,
    @SerialName("model_top_speed_kph") val topSpeedKph: String? = null,
    @SerialName("model_0_to_100_kph") val zeroToHundredKph: String? = null,
    @SerialName("model_drive") val drive: String? = null,
    @SerialName("model_transmission_type") val transmission: String? = null,
    @SerialName("model_seats") val seats: String? = null,
    @SerialName("model_doors") val doors: String? = null,
    @SerialName("model_weight_kg") val weightKg: String? = null,
    @SerialName("model_length_mm") val lengthMm: String? = null,
    @SerialName("model_width_mm") val widthMm: String? = null,
    @SerialName("model_height_mm") val heightMm: String? = null,
    @SerialName("model_wheelbase_mm") val wheelbaseMm: String? = null,
    @SerialName("model_lkm_hwy") val lkmHwy: String? = null,
    @SerialName("model_lkm_mixed") val lkmMixed: String? = null,
    @SerialName("model_lkm_city") val lkmCity: String? = null,
    @SerialName("model_fuel_cap_l") val fuelCapL: String? = null,
    @SerialName("model_co2") val co2: String? = null,
    @SerialName("make_country") val makeCountry: String? = null
) {
    fun displayTitle(): String {
        val parts = listOfNotNull(
            trim?.takeIf { it.isNotBlank() },
            engineCc?.toDoubleOrNull()?.let { if (it > 0) "${it.toInt()} cc" else null },
            powerPs?.toDoubleOrNull()?.let { if (it > 0) "${it.toInt()} HP" else null }
        )
        return if (parts.isNotEmpty()) parts.joinToString(" • ") else (modelName ?: "Variant")
    }

    fun displaySubtitle(): String {
        return listOfNotNull(
            year?.takeIf { it.isNotBlank() },
            normalizeFuel(fuel),
            normalizeGearbox(transmission),
            normalizeDrivetrain(drive)
        ).joinToString(" • ")
    }

    fun toScannedCarData(): ScannedCarData {
        return ScannedCarData(
            make = makeDisplay?.takeIf { it.isNotBlank() } ?: makeId?.replaceFirstChar { it.uppercase() },
            model = modelName?.takeIf { it.isNotBlank() },
            engineVariant = trim?.takeIf { it.isNotBlank() },
            year = year?.toDoubleOrNull(),
            fuelType = normalizeFuel(fuel),
            engineSize = engineCc?.toDoubleOrNull(),
            power = powerPs?.toDoubleOrNull(),
            powerUnit = "hp",
            torque = torqueNm?.toDoubleOrNull(),
            vehicleType = normalizeBody(body),
            manufacturingCountry = makeCountry?.takeIf { it.isNotBlank() },
            numberOfSeats = seats?.toDoubleOrNull(),
            numberOfDoors = doors?.toDoubleOrNull(),
            weight = weightKg?.toDoubleOrNull(),
            gearboxType = normalizeGearbox(transmission),
            drivetrain = normalizeDrivetrain(drive),
            cylinderLayout = normalizeCylinderLayout(engineType),
            fuelTankCapacity = fuelCapL?.toDoubleOrNull(),
            topSpeed = topSpeedKph?.toDoubleOrNull(),
            acceleration0to100 = zeroToHundredKph?.toDoubleOrNull(),
            fuelConsumptionCombined = lkmMixed?.toDoubleOrNull(),
            fuelConsumptionUrban = lkmCity?.toDoubleOrNull(),
            fuelConsumptionExtraUrban = lkmHwy?.toDoubleOrNull(),
            co2Emissions = co2?.toDoubleOrNull(),
            length = lengthMm?.toDoubleOrNull(),
            width = widthMm?.toDoubleOrNull(),
            height = heightMm?.toDoubleOrNull(),
            wheelbase = wheelbaseMm?.toDoubleOrNull()
        )
    }

    private fun normalizeFuel(raw: String?): String? {
        val s = raw?.trim()?.lowercase() ?: return null
        return when {
            s.contains("diesel") -> "Diesel"
            s.contains("electric") -> "Electric"
            s.contains("hybrid") -> "Hybrid"
            s.contains("lpg") -> "LPG"
            s.contains("cng") -> "CNG"
            s.contains("gas") || s.contains("petrol") || s.contains("premium") || s.contains("unleaded") -> "Petrol"
            else -> null
        }
    }

    private fun normalizeGearbox(raw: String?): String? {
        val s = raw?.trim()?.lowercase() ?: return null
        return when {
            s.contains("cvt") -> "CVT"
            s.contains("dct") || s.contains("dual") || s.contains("dsg") -> "DCT"
            s.contains("amt") -> "AMT"
            s.contains("auto") -> "Automatic"
            s.contains("manual") -> "Manual"
            else -> null
        }
    }

    private fun normalizeDrivetrain(raw: String?): String? {
        val s = raw?.trim()?.lowercase() ?: return null
        return when {
            s.contains("front") || s == "fwd" -> "FWD"
            s.contains("rear") || s == "rwd" -> "RWD"
            s.contains("all") || s.contains("4wd") || s.contains("awd") || s.contains("four") -> "AWD"
            else -> null
        }
    }

    private fun normalizeBody(raw: String?): String? {
        val s = raw?.trim()?.lowercase() ?: return null
        return when {
            s.contains("sedan") || s.contains("saloon") -> "Saloon"
            s.contains("wagon") || s.contains("estate") || s.contains("touring") -> "Estate"
            s.contains("hatch") -> "Hatchback"
            s.contains("suv") || s.contains("crossover") -> "SUV"
            s.contains("coupe") -> "Coupe"
            s.contains("convertible") || s.contains("cabrio") -> "Convertible"
            s.contains("pickup") -> "Pickup"
            s.contains("van") -> "Van"
            s.contains("mpv") || s.contains("minivan") -> "MPV"
            else -> null
        }
    }

    private fun normalizeCylinderLayout(raw: String?): String? {
        val s = raw?.trim()?.lowercase() ?: return null
        return when {
            s.contains("inline") || s == "i" -> "Inline"
            s.contains("boxer") || s.contains("flat") -> "Boxer"
            s.startsWith("v") -> "V"
            s.startsWith("w") -> "W"
            else -> null
        }
    }
}

@Singleton
class CarQueryRepository @Inject constructor(
    private val httpClient: HttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val tag = "CarQueryRepository"
    private val trimsCache = java.util.concurrent.ConcurrentHashMap<String, List<CarQueryTrim>>()

    suspend fun getTrims(make: String, model: String, year: String? = null): Result<List<CarQueryTrim>> {
        return try {
            val cleanMake = make.trim().lowercase().replace(" ", "-")
            val cleanModel = model.trim()
            val cleanYear = year?.trim()?.takeIf { it.length == 4 && it.all(Char::isDigit) }
            if (cleanMake.isBlank() || cleanModel.isBlank()) {
                return Result.success(emptyList())
            }

            val cacheKey = "$cleanMake|$cleanModel|${cleanYear ?: ""}"
            trimsCache[cacheKey]?.let { return Result.success(it) }

            val params = buildList {
                add("cmd=getTrims")
                add("make=${Uri.encode(cleanMake)}")
                add("model=${Uri.encode(cleanModel)}")
                cleanYear?.let { add("year=$it") }
            }.joinToString("&")

            val url = "https://www.carqueryapi.com/api/0.3/?$params"
            Log.d(tag, "Querying CarQuery: $url")

            val rawResponse = httpClient.get(url) {
                header("User-Agent", "AutoAnalyticsAndroid/1.0")
            }.bodyAsText()

            val cleanedJson = stripJsonp(rawResponse)
            val parsed = json.decodeFromString<CarQueryTrimsResponse>(cleanedJson)
            trimsCache[cacheKey] = parsed.trims
            Result.success(parsed.trims)
        } catch (e: Exception) {
            Log.w(tag, "CarQuery lookup failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun findBestTrim(
        make: String,
        model: String,
        year: Int? = null,
        engineSizeCc: Double? = null,
        powerHp: Double? = null,
        fuelType: String? = null
    ): CarQueryTrim? {
        if (make.isBlank() || model.isBlank()) return null

        val yearStr = year?.takeIf { it > 1950 }?.toString()
        val trims = getTrims(make, model, yearStr).getOrNull().orEmpty()
            .ifEmpty {
                // Retry without year if exact year isn't in CarQuery
                if (yearStr != null) getTrims(make, model, null).getOrNull().orEmpty() else emptyList()
            }

        if (trims.isEmpty()) return null
        if (trims.size == 1) return trims.first()

        val targetFuel = fuelType?.trim()?.lowercase()?.takeIf { it.isNotBlank() }

        return trims.maxByOrNull { trim ->
            var score = 0
            val mapped = trim.toScannedCarData()

            if (year != null && mapped.year?.toInt() == year) {
                score += 10
            }
            if (targetFuel != null && mapped.fuelType?.lowercase() == targetFuel) {
                score += 25
            }
            if (engineSizeCc != null && engineSizeCc > 0 && mapped.engineSize != null && mapped.engineSize > 0) {
                val diff = kotlin.math.abs(mapped.engineSize - engineSizeCc)
                when {
                    diff <= 20 -> score += 40
                    diff <= 100 -> score += 25
                    diff <= 250 -> score += 10
                }
            }
            if (powerHp != null && powerHp > 0 && mapped.power != null && mapped.power > 0) {
                val diff = kotlin.math.abs(mapped.power - powerHp)
                when {
                    diff <= 5 -> score += 35
                    diff <= 15 -> score += 20
                    diff <= 30 -> score += 8
                }
            }
            score
        }
    }

    suspend fun enrichScannedData(base: ScannedCarData): ScannedCarData {
        val make = base.make?.takeIf { it.isNotBlank() } ?: return base
        val model = base.model?.takeIf { it.isNotBlank() } ?: return base

        val bestTrim = findBestTrim(
            make = make,
            model = model,
            year = base.year?.toInt(),
            engineSizeCc = base.engineSize,
            powerHp = base.power,
            fuelType = base.fuelType
        ) ?: return base

        val q = bestTrim.toScannedCarData()
        return base.copy(
            engineVariant = base.engineVariant?.takeIf { it.isNotBlank() } ?: q.engineVariant,
            fuelType = base.fuelType?.takeIf { it.isNotBlank() } ?: q.fuelType,
            engineSize = base.engineSize?.takeIf { it > 0 } ?: q.engineSize,
            power = base.power?.takeIf { it > 0 } ?: q.power,
            torque = base.torque?.takeIf { it > 0 } ?: q.torque,
            vehicleType = base.vehicleType?.takeIf { it.isNotBlank() } ?: q.vehicleType,
            manufacturingCountry = base.manufacturingCountry?.takeIf { it.isNotBlank() } ?: q.manufacturingCountry,
            numberOfSeats = base.numberOfSeats?.takeIf { it > 0 } ?: q.numberOfSeats,
            numberOfDoors = base.numberOfDoors?.takeIf { it > 0 } ?: q.numberOfDoors,
            weight = base.weight?.takeIf { it > 0 } ?: q.weight,
            gearboxType = base.gearboxType?.takeIf { it.isNotBlank() } ?: q.gearboxType,
            drivetrain = base.drivetrain?.takeIf { it.isNotBlank() } ?: q.drivetrain,
            cylinderLayout = base.cylinderLayout?.takeIf { it.isNotBlank() } ?: q.cylinderLayout,
            fuelTankCapacity = base.fuelTankCapacity?.takeIf { it > 0 } ?: q.fuelTankCapacity,
            topSpeed = base.topSpeed?.takeIf { it > 0 } ?: q.topSpeed,
            acceleration0to100 = base.acceleration0to100?.takeIf { it > 0 } ?: q.acceleration0to100,
            fuelConsumptionCombined = base.fuelConsumptionCombined?.takeIf { it > 0 } ?: q.fuelConsumptionCombined,
            fuelConsumptionUrban = base.fuelConsumptionUrban?.takeIf { it > 0 } ?: q.fuelConsumptionUrban,
            fuelConsumptionExtraUrban = base.fuelConsumptionExtraUrban?.takeIf { it > 0 } ?: q.fuelConsumptionExtraUrban,
            co2Emissions = base.co2Emissions?.takeIf { it > 0 } ?: q.co2Emissions,
            length = base.length?.takeIf { it > 0 } ?: q.length,
            width = base.width?.takeIf { it > 0 } ?: q.width,
            height = base.height?.takeIf { it > 0 } ?: q.height,
            wheelbase = base.wheelbase?.takeIf { it > 0 } ?: q.wheelbase
        )
    }

    private fun stripJsonp(raw: String): String {
        val trimmed = raw.trim()
        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        return if (firstBrace != -1 && lastBrace > firstBrace) {
            trimmed.substring(firstBrace, lastBrace + 1)
        } else {
            trimmed
        }
    }
}
