package com.dariusepure.caractivitylog.ui.components

import com.dariusepure.caractivitylog.R
import com.dariusepure.caractivitylog.core.domain.Car
import com.dariusepure.caractivitylog.core.domain.VehicleInspection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object CarFormatters {
    private val dateFormatTL = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        }
    }
    private val timeFormatTL = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("HH:mm", Locale.getDefault())
        }
    }
    private const val MILE_RATIO = 1.609344
    private const val GALLON_UK_TO_LITER = 4.54609
    private const val MPG_UK_CONSTANT = 282.481

    fun toCanonicalDistance(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value * MILE_RATIO else value
    }

    fun fromCanonicalDistance(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value / MILE_RATIO else value
    }

    fun toCanonicalSpeed(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value * MILE_RATIO else value
    }

    fun fromCanonicalSpeed(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value / MILE_RATIO else value
    }

    /**
     * Converts consumption to canonical (L/100km).
     * If usesMiles is true, input is MPG (UK).
     */
    fun toCanonicalConsumption(value: Double, usesMiles: Boolean): Double {
        if (value <= 0) return 0.0
        return if (usesMiles) MPG_UK_CONSTANT / value else value
    }

    /**
     * Converts canonical (L/100km) to display unit.
     * If usesMiles is true, returns MPG (UK).
     */
    fun fromCanonicalConsumption(value: Double, usesMiles: Boolean): Double {
        if (value <= 0) return 0.0
        return if (usesMiles) MPG_UK_CONSTANT / value else value
    }

    /**
     * Converts canonical (Liters) to display unit.
     * If usesMiles is true, returns Gallons (UK).
     */
    fun fromCanonicalVolume(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value / GALLON_UK_TO_LITER else value
    }

    /**
     * Converts display volume to canonical (Liters).
     * If usesMiles is true, input is Gallons (UK).
     */
    fun toCanonicalVolume(value: Double, usesMiles: Boolean): Double {
        return if (usesMiles) value * GALLON_UK_TO_LITER else value
    }

    fun calculateConsumption(liters: Double, dist: Double, usesMiles: Boolean): Double {
        if (dist <= 0 || liters <= 0) return 0.0
        return if (usesMiles) {
            val distKm = dist * MILE_RATIO
            val l100 = (liters / distKm) * 100
            if (l100 > 0) MPG_UK_CONSTANT / l100 else 0.0
        } else {
            (liters / dist) * 100
        }
    }

    fun formatPower(context: android.content.Context, car: Car): String {
        if (car.power <= 0) return ""
        val hpValue: Int = if (car.powerUnit.lowercase() == "kw") {
            (car.power * 1.35962).roundToInt()
        } else {
            car.power
        }
        
        return context.getString(R.string.formatter_power_hp, hpValue)
    }

    fun getCarSummary(context: android.content.Context, car: Car): String {
        val details = mutableListOf<String>()
        if (car.vehicleType.isNotBlank()) details.add(CarTranslations.getVehicleTypeLabel(context, car.vehicleType))
        if (car.year != 0) details.add(car.year.toString())
        if (car.fuelType.isNotBlank()) details.add(CarTranslations.getFuelTypeLabel(context, car.fuelType))
        if (car.power != 0) {
            val hp = if (car.powerUnit.lowercase() == "hp") car.power else (car.power * 1.35962).roundToInt()
            details.add(context.getString(com.dariusepure.caractivitylog.R.string.formatter_power_hp, hp))
        }
        if (car.engineSize.isNotBlank()) details.add(context.getString(com.dariusepure.caractivitylog.R.string.formatter_engine_size, car.engineSize))
        
        return details.joinToString(" \u00B7 ")
    }

    fun formatDate(date: Date): String = (dateFormatTL.get() ?: SimpleDateFormat("dd MMM yyyy", Locale.getDefault())).format(date)

    fun formatTime(timestamp: Long): String = (timeFormatTL.get() ?: SimpleDateFormat("HH:mm", Locale.getDefault())).format(Date(timestamp))

    fun getInspectionExpiryText(context: android.content.Context, inspection: VehicleInspection?): String {
        if (inspection == null) return context.getString(com.dariusepure.caractivitylog.R.string.formatter_no_inspection)
        return context.getString(com.dariusepure.caractivitylog.R.string.formatter_inspection_valid_until, formatDate(inspection.expiryDate))
    }

    fun isInspectionExpired(inspection: VehicleInspection?): Boolean {
        return inspection?.expiryDate?.before(Date()) ?: false
    }

    fun formatDimensions(context: android.content.Context, car: Car): String {
        val dims = mutableListOf<String>()
        if (car.length > 0 || car.width > 0 || car.height > 0) {
            dims.add("${car.length}\u00A0x\u00A0${car.width}\u00A0x\u00A0${car.height}\u00A0mm")
        }
        
        return if (dims.isEmpty()) "-" else dims.joinToString("\n")
    }

    fun getBrandLogoResource(make: String): Int? {
        return null
    }

    fun getBrandLogoPath(make: String, context: android.content.Context? = null): Any? {
        if (make.isBlank()) return null
        val slug = make.lowercase().replace(" ", "_").replace("ë", "e")
        val assetUri = "file:///android_asset/cars/logos/$slug.png"
        if (context == null) return assetUri

        val updateTime = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        } catch (_: Exception) {
            0L
        }
        return coil.request.ImageRequest.Builder(context)
            .data(assetUri)
            .memoryCacheKey("brand_logo_${slug}_$updateTime")
            .diskCachePolicy(coil.request.CachePolicy.DISABLED)
            .build()
    }
}

