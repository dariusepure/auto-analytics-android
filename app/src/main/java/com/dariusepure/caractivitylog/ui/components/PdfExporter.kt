package com.dariusepure.caractivitylog.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.dariusepure.caractivitylog.R
import com.dariusepure.caractivitylog.core.domain.Car
import com.dariusepure.caractivitylog.core.domain.CarEquipment
import com.dariusepure.caractivitylog.core.domain.MileageLog
import com.dariusepure.caractivitylog.core.domain.UnitSystem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PdfExportDialog(
    title: String,
    onDismiss: () -> Unit,
    onSaveLocal: () -> Unit,
    onShare: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        onDismiss()
                        onSaveLocal()
                    },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Save to device",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Choose folder and file name",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Surface(
                    onClick = {
                        onDismiss()
                        onShare()
                    },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Share PDF",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Send via WhatsApp, Email, Drive…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

object PdfExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 40f
    private const val MARGIN_TOP = 40f
    private const val MARGIN_BOTTOM = 44f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2
    private const val FILE_PROVIDER_AUTHORITY = "com.dariusepure.caractivitylog.fileprovider"

    private val ACCENT_BLUE = Color.rgb(26, 115, 232)
    private val TEXT_DARK = Color.rgb(30, 34, 42)
    private val TEXT_MUTED = Color.rgb(100, 110, 125)
    private val ROW_ALT = Color.rgb(244, 247, 252)
    private val DIVIDER = Color.rgb(220, 226, 236)

    fun suggestedTechnicalSheetFileName(car: Car): String {
        val carTitle = listOf(car.make, car.model, car.generation, car.engineVariant)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { car.name.ifBlank { "vehicle" } }
        val safeName = carTitle.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "vehicle" }
        return "technical_sheet_${safeName}.pdf"
    }

    fun suggestedMileageHistoryFileName(car: Car): String {
        val carTitle = listOf(car.make, car.model, car.generation)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { car.name.ifBlank { "vehicle" } }
        val safeName = carTitle.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "vehicle" }
        return "mileage_history_${safeName}.pdf"
    }

    fun exportTechnicalSheet(
        context: Context,
        car: Car,
        unitSystem: UnitSystem,
        share: Boolean = false,
        destinationUri: Uri? = null,
    ) {
        val usesMiles = unitSystem == UnitSystem.IMPERIAL
        val speedUnit = if (usesMiles) "mph" else "km/h"
        val consumptionUnit = if (usesMiles) "MPG" else "L/100km"
        val displayTopSpeed = CarFormatters.fromCanonicalSpeed(car.topSpeed, usesMiles)

        val titleParts = listOf(car.make, car.model, car.generation, car.engineVariant)
            .filter { it.isNotBlank() }
        val carTitle = titleParts.joinToString(" ").ifBlank { car.name.ifBlank { "Vehicle" } }

        val tireText = if (car.approvedTires.isNotEmpty()) {
            car.approvedTires.joinToString(", ")
        } else if (car.tireWidth > 0 && car.tireAspectRatio > 0 && car.tireDiameter > 0) {
            "${car.tireWidth}/${car.tireAspectRatio} R${car.tireDiameter}"
        } else ""

        val safetySystems = listOf(
            CarEquipment.ABS to R.string.equip_abs,
            CarEquipment.ESP to R.string.equip_esp,
            CarEquipment.ASR to R.string.equip_asr,
            CarEquipment.TPMS to R.string.equip_tpms,
            CarEquipment.ISOFIX to R.string.equip_isofix,
            CarEquipment.LANE_ASSIST to R.string.equip_lane_assist,
            CarEquipment.AEB to R.string.equip_aeb,
            CarEquipment.BLIND_SPOT to R.string.equip_blind_spot,
            CarEquipment.ADAPTIVE_CRUISE to R.string.equip_adaptive_cruise,
        ).filter { (id, _) -> id in car.equipments }
            .joinToString(", ") { (_, res) -> context.getString(res) }

        val sections = listOf(
            context.getString(R.string.car_tab_identity) to listOf(
                context.getString(R.string.car_make_label) to car.make,
                context.getString(R.string.car_model_label) to car.model,
                context.getString(R.string.car_generation_label) to car.generation,
                context.getString(R.string.car_engine_variant_label) to car.engineVariant,
                context.getString(R.string.car_year_label) to car.year.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_license_plate_label) to car.licensePlate,
                context.getString(R.string.car_vin_label) to car.vin,
                context.getString(R.string.car_color_label) to CarTranslations.getColorLabel(context, car.color),
                context.getString(R.string.car_vehicle_type_label) to CarTranslations.getVehicleTypeLabel(context, car.vehicleType),
                context.getString(R.string.car_body_style_label) to car.bodyStyleName,
                context.getString(R.string.car_manufacturing_country_label) to car.manufacturingCountry,
            ),
            context.getString(R.string.car_tab_engine) to listOf(
                context.getString(R.string.car_engine_size_label) to if (car.engineSize.isNotBlank()) context.getString(R.string.formatter_engine_size, car.engineSize) else "",
                context.getString(R.string.car_fuel_type_label) to CarTranslations.getFuelTypeLabel(context, car.fuelType),
                (if (car.fuelType == "Diesel") context.getString(R.string.car_fuel_system_label) else context.getString(R.string.car_injection_system_label)) to CarTranslations.getFuelSystemLabel(context, car.fuelSystem),
                context.getString(R.string.car_aspiration_label) to CarTranslations.getAspirationLabel(context, car.aspiration),
                context.getString(R.string.car_power_label) to CarFormatters.formatPower(context, car),
                context.getString(R.string.car_torque_label) to if (car.torque > 0) "${car.torque} Nm" else "",
                context.getString(R.string.car_engine_code_label) to car.engineCode,
                context.getString(R.string.car_engine_position_label) to car.enginePosition,
                context.getString(R.string.car_engine_layout_label) to CarTranslations.getEngineLayoutLabel(context, car.engineLayout),
                context.getString(R.string.car_cylinders_label) to car.numberOfCylinders.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_valves_per_cyl_label) to car.valvesPerCylinder.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_valves_label) to (car.numberOfCylinders * car.valvesPerCylinder).takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_valvetrain_label) to car.valvetrain,
                context.getString(R.string.car_cylinder_layout_label) to CarTranslations.getCylinderLayoutLabel(context, car.cylinderLayout),
            ),
            context.getString(R.string.car_tab_emissions) to listOf(
                context.getString(R.string.car_emission_standard_label) to CarTranslations.getEmissionStandardLabel(context, car.emissionStandard),
                context.getString(R.string.car_particulate_filter_label) to car.particulateFilter.takeIf { it.isNotBlank() && !it.equals("None", ignoreCase = true) }.orEmpty(),
                context.getString(R.string.car_adblue_label) to if (car.fuelType == "Diesel" && car.adBlue) "Yes" else "",
                context.getString(R.string.car_co2_label) to if (car.co2Emissions > 0) "${car.co2Emissions} g/km" else "",
                context.getString(R.string.car_consumption_label) to if (car.fuelConsumptionCombined > 0) String.format(Locale.US, "%.1f %s", CarFormatters.fromCanonicalConsumption(car.fuelConsumptionCombined, usesMiles), consumptionUnit) else "",
                context.getString(R.string.car_consumption_urban_label) to if (car.fuelConsumptionUrban > 0) String.format(Locale.US, "%.1f %s", CarFormatters.fromCanonicalConsumption(car.fuelConsumptionUrban, usesMiles), consumptionUnit) else "",
                context.getString(R.string.car_consumption_extra_urban_label) to if (car.fuelConsumptionExtraUrban > 0) String.format(Locale.US, "%.1f %s", CarFormatters.fromCanonicalConsumption(car.fuelConsumptionExtraUrban, usesMiles), consumptionUnit) else "",
            ),
            context.getString(R.string.car_tab_transmission) to listOf(
                context.getString(R.string.car_gearbox_type_label) to CarTranslations.getGearboxTypeLabel(context, car.gearboxType),
                context.getString(R.string.car_gears_label) to car.gears,
                context.getString(R.string.car_drivetrain_label) to CarTranslations.getDrivetrainLabel(context, car.drivetrain),
                context.getString(R.string.car_top_speed_label) to if (displayTopSpeed > 0) "${displayTopSpeed.roundToInt()} $speedUnit" else "",
                context.getString(R.string.car_acceleration_label) to if (car.acceleration0to100 > 0) "${car.acceleration0to100} s" else "",
            ),
            context.getString(R.string.car_tab_dimensions) to listOf(
                context.getString(R.string.car_length_label) to if (car.length > 0) "${car.length} mm" else "",
                context.getString(R.string.car_width_label) to if (car.width > 0) "${car.width} mm" else "",
                context.getString(R.string.car_height_label) to if (car.height > 0) "${car.height} mm" else "",
                context.getString(R.string.car_wheelbase_label) to if (car.wheelbase > 0) "${car.wheelbase} mm" else "",
                context.getString(R.string.car_weight_label) to if (car.weight > 0) "${car.weight} kg" else "",
                context.getString(R.string.car_doors_label) to car.numberOfDoors.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_seats_label) to car.numberOfSeats.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_boot_label) to if (car.bootSpace > 0) "${car.bootSpace} L" else "",
                context.getString(R.string.car_fuel_tank_capacity_label) to if (car.fuelTankCapacity > 0) "${car.fuelTankCapacity} L" else "",
                context.getString(R.string.car_battery_capacity_label) to if (car.batteryCapacity > 0) "${car.batteryCapacity} kWh" else "",
            ),
            context.getString(R.string.car_tab_chassis) to listOf(
                context.getString(R.string.car_front_suspension_label) to CarTranslations.getSuspensionLabel(context, car.frontSuspension),
                context.getString(R.string.car_rear_suspension_label) to CarTranslations.getSuspensionLabel(context, car.rearSuspension),
                context.getString(R.string.car_front_brakes_label) to CarTranslations.getBrakesLabel(context, car.frontBrakes),
                context.getString(R.string.car_rear_brakes_label) to CarTranslations.getBrakesLabel(context, car.rearBrakes),
                context.getString(R.string.car_tire_size_label) to tireText,
            ),
            context.getString(R.string.car_tab_safety) to listOf(
                context.getString(R.string.car_airbags_label) to car.airbags.takeIf { it > 0 }?.toString().orEmpty(),
                context.getString(R.string.car_euroncap_label) to car.euroNcapStars.takeIf { it in 1..5 }?.let { "$it / 5" }.orEmpty(),
                context.getString(R.string.car_safety_section) to safetySystems,
            ),
        ).map { (title, items) ->
            title to items.filter { (_, v) -> v.isNotBlank() && v != "-" }
        }.filter { (_, items) -> items.isNotEmpty() }

        val pdf = PdfDocument()
        val writer = PdfPageWriter(
            pdf = pdf,
            context = context,
            docTitle = context.getString(R.string.car_technical_sheet),
            carTitle = carTitle,
            subtitle = listOfNotNull(
                car.licensePlate.takeIf { it.isNotBlank() },
                car.vin.takeIf { it.isNotBlank() },
            ).joinToString("  •  ")
        )

        sections.forEach { (sectionTitle, rows) ->
            writer.ensureSpace(44f)
            writer.drawSectionHeader(sectionTitle)
            rows.forEachIndexed { idx, (label, value) ->
                writer.drawKeyValueRow(label, value, alternate = idx % 2 == 1)
            }
            writer.addGap(10f)
        }

        writer.finish()
        val fileName = suggestedTechnicalSheetFileName(car)
        when {
            destinationUri != null -> saveToUri(context, pdf, destinationUri)
            share -> saveAndShare(context, pdf, fileName, context.getString(R.string.car_technical_sheet))
            else -> pdf.close()
        }
    }

    fun exportMileageHistory(
        context: Context,
        car: Car,
        logs: List<MileageLog>,
        unitSystem: UnitSystem,
        share: Boolean = false,
        destinationUri: Uri? = null,
    ) {
        val usesMiles = unitSystem == UnitSystem.IMPERIAL
        val unit = if (usesMiles) "mi" else "km"
        val carTitle = listOf(car.make, car.model, car.generation)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { car.name.ifBlank { "Vehicle" } }

        val sorted = logs.sortedByDescending { it.date }
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        val pdf = PdfDocument()
        val writer = PdfPageWriter(
            pdf = pdf,
            context = context,
            docTitle = context.getString(R.string.mileage_history_title),
            carTitle = carTitle,
            subtitle = listOfNotNull(
                car.licensePlate.takeIf { it.isNotBlank() },
                car.vin.takeIf { it.isNotBlank() },
            ).joinToString("  •  ")
        )

        if (sorted.isNotEmpty()) {
            val latest = CarFormatters.fromCanonicalDistance(sorted.first().km, usesMiles).roundToInt()
            val oldest = CarFormatters.fromCanonicalDistance(sorted.last().km, usesMiles).roundToInt()
            val totalDriven = (latest - oldest).coerceAtLeast(0)
            writer.drawSummaryBar(
                listOf(
                    "Latest" to "$latest $unit",
                    "Records" to "${sorted.size}",
                    "Range" to "$totalDriven $unit",
                )
            )
            writer.addGap(12f)
        }

        writer.drawTableHeader(listOf("#", "Date", "Odometer", "Delta"))
        sorted.forEachIndexed { idx, log ->
            val currentVal = CarFormatters.fromCanonicalDistance(log.km, usesMiles).roundToInt()
            val prevLog = sorted.getOrNull(idx + 1)
            val deltaText = if (prevLog != null) {
                val prevVal = CarFormatters.fromCanonicalDistance(prevLog.km, usesMiles).roundToInt()
                val diff = currentVal - prevVal
                if (diff >= 0) "+$diff $unit" else "$diff $unit"
            } else {
                "—"
            }
            writer.drawTableRow(
                listOf(
                    "${idx + 1}",
                    dateFormat.format(log.date),
                    "$currentVal $unit",
                    deltaText
                ),
                alternate = idx % 2 == 1
            )
        }

        writer.finish()
        val fileName = suggestedMileageHistoryFileName(car)
        when {
            destinationUri != null -> saveToUri(context, pdf, destinationUri)
            share -> saveAndShare(context, pdf, fileName, context.getString(R.string.mileage_history_title))
            else -> pdf.close()
        }
    }

    private fun saveToUri(context: Context, pdf: PdfDocument, destinationUri: Uri) {
        try {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                pdf.writeTo(out)
            } ?: throw IllegalStateException("Could not open selected file")

            Toast.makeText(
                context,
                "PDF saved successfully",
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                e.localizedMessage ?: "Failed to save PDF",
                Toast.LENGTH_LONG
            ).show()
        } finally {
            pdf.close()
        }
    }

    private fun saveAndShare(context: Context, pdf: PdfDocument, fileName: String, title: String) {
        try {
            val reportsDir = File(context.filesDir, "reports").apply { mkdirs() }
            val file = File(reportsDir, fileName)
            FileOutputStream(file).use { pdf.writeTo(it) }
            val uri = FileProvider.getUriForFile(context, FILE_PROVIDER_AUTHORITY, file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                e.localizedMessage ?: "Failed to share PDF",
                Toast.LENGTH_LONG
            ).show()
        } finally {
            pdf.close()
        }
    }

    private class PdfPageWriter(
        private val pdf: PdfDocument,
        context: Context,
        private val docTitle: String,
        private val carTitle: String,
        private val subtitle: String,
    ) {
        private val poweredBy = context.getString(R.string.common_powered_by)
        private val appVersion = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
        private var pageNumber = 0
        private lateinit var page: PdfDocument.Page
        private lateinit var canvas: Canvas
        private var y = MARGIN_TOP

        private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(225, 238, 255)
            textSize = 10.5f
        }
        private val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ACCENT_BLUE
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 9.8f
        }
        private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8.5f
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DIVIDER
            strokeWidth = 0.8f
        }

        private val generatedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        init {
            startNewPage(isFirst = true)
        }

        private fun startNewPage(isFirst: Boolean) {
            if (pageNumber > 0) {
                drawFooter()
                pdf.finishPage(page)
            }
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = pdf.startPage(info)
            canvas = page.canvas

            if (isFirst) {
                val headerHeight = 86f
                fillPaint.color = ACCENT_BLUE
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight, fillPaint)
                canvas.drawText("AUTO ANALYTICS  •  ${docTitle.uppercase(Locale.ROOT)}", MARGIN_X, 28f, headerSubPaint)
                canvas.drawText(carTitle, MARGIN_X, 52f, titlePaint)
                if (subtitle.isNotBlank()) {
                    canvas.drawText(subtitle, MARGIN_X, 71f, headerSubPaint)
                }
                y = headerHeight + 22f
            } else {
                y = MARGIN_TOP
            }
        }

        private fun drawFooter() {
            val fy = PAGE_HEIGHT - 20f
            val pageText = "Page $pageNumber"
            canvas.drawText(pageText, PAGE_WIDTH - MARGIN_X - footerPaint.measureText(pageText), fy, footerPaint)
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                startNewPage(isFirst = false)
            }
        }

        fun addGap(gap: Float) {
            y += gap
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(28f)
            canvas.drawText(title, MARGIN_X, y + 12f, sectionPaint)
            y += 18f
            linePaint.color = ACCENT_BLUE
            linePaint.strokeWidth = 1.4f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
            linePaint.color = DIVIDER
            linePaint.strokeWidth = 0.8f
            y += 4f
        }

        fun drawKeyValueRow(label: String, value: String, alternate: Boolean) {
            val rowHeight = 20f
            ensureSpace(rowHeight + 2f)
            if (alternate) {
                fillPaint.color = ROW_ALT
                canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowHeight, fillPaint)
            }
            val textY = y + 13.5f
            canvas.drawText(label, MARGIN_X + 6f, textY, labelPaint)
            val maxValueWidth = CONTENT_WIDTH * 0.56f
            val clipped = if (valuePaint.measureText(value) > maxValueWidth) {
                var s = value
                while (s.length > 3 && valuePaint.measureText("$s…") > maxValueWidth) {
                    s = s.dropLast(1)
                }
                "$s…"
            } else value
            canvas.drawText(clipped, MARGIN_X + CONTENT_WIDTH * 0.42f, textY, valuePaint)
            y += rowHeight
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
        }

        fun drawSummaryBar(items: List<Pair<String, String>>) {
            val boxH = 44f
            ensureSpace(boxH + 4f)
            val gap = 10f
            val boxW = (CONTENT_WIDTH - gap * (items.size - 1)) / items.size
            items.forEachIndexed { i, (label, value) ->
                val x = MARGIN_X + i * (boxW + gap)
                fillPaint.color = ROW_ALT
                canvas.drawRoundRect(x, y, x + boxW, y + boxH, 8f, 8f, fillPaint)
                canvas.drawText(label.uppercase(Locale.ROOT), x + 10f, y + 16f, footerPaint)
                canvas.drawText(value, x + 10f, y + 34f, valuePaint.apply { textSize = 12f })
                valuePaint.textSize = 9.8f
            }
            y += boxH
        }

        private val colFractions = floatArrayOf(0f, 0.10f, 0.46f, 0.74f)

        fun drawTableHeader(headers: List<String>) {
            val rowH = 22f
            ensureSpace(rowH + 2f)
            fillPaint.color = ACCENT_BLUE
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowH, fillPaint)
            val hp = Paint(valuePaint).apply { color = Color.WHITE }
            headers.forEachIndexed { i, h ->
                canvas.drawText(h, MARGIN_X + CONTENT_WIDTH * colFractions[i] + 6f, y + 14.5f, hp)
            }
            y += rowH
        }

        fun drawTableRow(cells: List<String>, alternate: Boolean) {
            val rowH = 20f
            ensureSpace(rowH + 2f)
            if (alternate) {
                fillPaint.color = ROW_ALT
                canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowH, fillPaint)
            }
            cells.forEachIndexed { i, text ->
                val p = if (i == 2) valuePaint else labelPaint
                canvas.drawText(text, MARGIN_X + CONTENT_WIDTH * colFractions[i] + 6f, y + 13.5f, p)
            }
            y += rowH
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
        }

        fun finish() {
            ensureSpace(34f)
            y += 14f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
            y += 14f
            val credit = "$poweredBy  •  v$appVersion  •  $generatedAt"
            val creditWidth = footerPaint.measureText(credit)
            canvas.drawText(credit, (PAGE_WIDTH - creditWidth) / 2f, y, footerPaint)
            drawFooter()
            pdf.finishPage(page)
        }
    }
}
