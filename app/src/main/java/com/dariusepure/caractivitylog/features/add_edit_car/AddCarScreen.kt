package com.dariusepure.caractivitylog.features.add_edit_car

import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.activity.compose.rememberLauncherForActivityResult
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import com.dariusepure.caractivitylog.ui.components.DropdownPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.platform.LocalDensity
import com.dariusepure.caractivitylog.R
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.text.font.FontWeight
import com.dariusepure.caractivitylog.core.domain.CarEquipment
import com.dariusepure.caractivitylog.core.domain.ScannedCarData
import com.dariusepure.caractivitylog.ui.components.AutoSizeText
import com.dariusepure.caractivitylog.ui.components.CarFormatters
import com.dariusepure.caractivitylog.ui.components.CarTranslations
import com.dariusepure.caractivitylog.ui.components.CheckEngineIcon
import com.dariusepure.caractivitylog.ui.components.DrivetrainChassisIcon
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCarScreen(
    carId: String? = null,
    onCarSaved: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddCarViewModel = hiltViewModel(),
    @Suppress("UNUSED_PARAMETER") windowSizeClass: WindowSizeClass? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val unitSystem by viewModel.unitSystem.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val fuelTypes = CarOptions.fuelTypes
    val enginePositions = CarOptions.enginePositions
    val engineLayouts = CarOptions.engineLayouts
    val cylinderLayouts = CarOptions.cylinderLayouts
    val aspirationOptions = CarOptions.aspirationOptions
    val emissionStandards = CarOptions.emissionStandards
    val gearboxTypes = CarOptions.gearboxTypes
    val brakeOptions = CarOptions.brakeOptions
    val frontSuspensionOptions = CarOptions.frontSuspensionOptions
    val rearSuspensionOptions = CarOptions.rearSuspensionOptions
    val drivetrainOptions = CarOptions.drivetrainOptions
    val vehicleTypes = CarOptions.vehicleTypes
    val carColors = CarOptions.carColors

    val sortedColors = remember(context) {
        carColors.sortedBy { CarTranslations.getColorLabel(context, it) }
    }

    val sortedCountries = remember(context) {
        europeanCountries.sortedBy { CarTranslations.getCountryName(context, it.code, it.name) }
    }

    var licensePlate by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf<Country?>(null) }
    val usesMiles = unitSystem == com.dariusepure.caractivitylog.core.domain.UnitSystem.IMPERIAL
    val consumptionUnit = if (usesMiles) "mpg" else "L/100km"
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var generation by remember { mutableStateOf("") }
    var bodyStyleName by remember { mutableStateOf("") }
    var engineVariant by remember { mutableStateOf("") }
    var particulateFilter by remember { mutableStateOf("") }
    var adBlue by remember { mutableStateOf(false) }
    var facelift by remember { mutableStateOf(false) }
    var faceliftName by remember { mutableStateOf("") }
    var vin by remember { mutableStateOf("") }
    var showVinError by remember { mutableStateOf(value = false) }
    var year by remember { mutableStateOf("") }
    var engineSize by remember { mutableStateOf("") }
    var fuelType by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var powerUnit by remember { mutableStateOf("hp") }
    var torque by remember { mutableStateOf("") }
    var engineCode by remember { mutableStateOf("") }
    var enginePosition by remember { mutableStateOf("") }
    var engineLayout by remember { mutableStateOf("") }
    var cylinderLayout by remember { mutableStateOf("") }
    var emissionStandard by remember { mutableStateOf("") }
    var topSpeed by remember { mutableStateOf("") }
    var aspiration by remember { mutableStateOf("") }
    var numberOfCylinders by remember { mutableStateOf("") }
    var valvesPerCylinder by remember { mutableStateOf("") }
    var totalValvesInput by remember { mutableStateOf("") }
    var valvetrain by remember { mutableStateOf("") }
    val valvetrainOptions = CarOptions.valvetrainOptions
    var valvetrainExpanded by remember { mutableStateOf(false) }
    var acceleration0to100 by remember { mutableStateOf("") }
    var fuelConsumptionCombined by remember { mutableStateOf("") }
    var fuelConsumptionUrban by remember { mutableStateOf("") }
    var fuelConsumptionExtraUrban by remember { mutableStateOf("") }
    var co2Emissions by remember { mutableStateOf("") }

    var length by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var wheelbase by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var numberOfSeats by remember { mutableStateOf("") }
    var numberOfDoors by remember { mutableStateOf("") }
    var bootSpace by remember { mutableStateOf("") }
    var tireWidth by remember { mutableStateOf("") }
    var tireAspectRatio by remember { mutableStateOf("") }
    var tireDiameter by remember { mutableStateOf("") }
    var tireRows by remember { mutableStateOf(listOf(Triple("", "", ""))) }

    var fuelTankCapacity by remember { mutableStateOf("") }
    var batteryCapacity by remember { mutableStateOf("") }
    var drivetrain by remember { mutableStateOf("") }
    var gearboxType by remember { mutableStateOf("") }
    var gears by remember { mutableStateOf("") }
    var fuelSystem by remember { mutableStateOf("") }
    var frontSuspension by remember { mutableStateOf("") }
    var rearSuspension by remember { mutableStateOf("") }
    var frontBrakes by remember { mutableStateOf("") }
    var rearBrakes by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }
    var manufacturingCountry by remember { mutableStateOf("") }

    var airbags by remember { mutableStateOf("") }
    var euroNcapStars by remember { mutableStateOf("") }
    var selectedSafetySystems by remember { mutableStateOf(setOf<String>()) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                @Suppress("DEPRECATION")
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
                viewModel.scanImage(bitmap)
            } catch (e: Exception) {
                Log.e("AddCarScreen", "Failed to load image: ${e.message}")
            }
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.scanDocument(it, "application/pdf")
        }
    }

    var dataToConfirm by remember { mutableStateOf<ScannedCarData?>(null) }

    LaunchedEffect(Unit) {
        viewModel.scannedDataEvent.collect { dataList ->
            if (dataList.isNotEmpty()) {
                dataToConfirm = dataList.first()
            }
        }
    }

    if (dataToConfirm != null) {
        ScannedCarDataConfirmationDialog(
            data = dataToConfirm!!,
            existingData = mapOf(
                "make" to make,
                "model" to model,
                "generation" to generation,
                "engineVariant" to engineVariant,
                "vin" to vin,
                "year" to year,
                "fuelType" to fuelType,
                "engineSize" to engineSize,
                "power" to power,
                "torque" to torque,
                "color" to color,
                "registrationPlate" to licensePlate,
                "numberOfSeats" to numberOfSeats,
                "numberOfDoors" to numberOfDoors,
                "weight" to weight,
                "engineCode" to engineCode,
                "emissionStandard" to emissionStandard,
                "gearboxType" to gearboxType,
                "drivetrain" to drivetrain,
                "engineLayout" to engineLayout,
                "cylinderLayout" to cylinderLayout,
                "fuelTankCapacity" to fuelTankCapacity,
                "topSpeed" to topSpeed,
                "acceleration0to100" to acceleration0to100,
                "fuelConsumptionCombined" to fuelConsumptionCombined,
                "co2Emissions" to co2Emissions
            ),
            usesMiles = usesMiles,
            consumptionUnit = consumptionUnit,
            onDismiss = { dataToConfirm = null }
        ) { selectedData ->
            if (make.isBlank()) selectedData.make?.let { 
                make = it.lowercase().replaceFirstChar { char -> char.uppercase() } 
            }
                if (model.isBlank()) selectedData.model?.let { model = it }
                if (engineVariant.isBlank()) selectedData.engineVariant?.let { engineVariant = it }
                if (vin.isBlank()) selectedData.vin?.let { vin = it.uppercase() }
                if (year.isBlank()) selectedData.year?.let { year = it.roundToInt().toString() }
                if (fuelType.isBlank()) selectedData.fuelType?.let { if (it in fuelTypes) fuelType = it }
                val effectiveVariant = engineVariant.ifBlank { selectedData.engineVariant }
                if (!effectiveVariant.isNullOrBlank()) {
                    if (engineSize.isBlank()) selectedData.engineSize?.let { engineSize = it.roundToInt().toString() }
                }
                if (power.isBlank()) selectedData.power?.let { power = it.roundToInt().toString() }
                if (powerUnit.isBlank() || (powerUnit.lowercase() == "hp")) selectedData.powerUnit?.let { powerUnit = it }
                if (torque.isBlank()) selectedData.torque?.let { torque = it.roundToInt().toString() }
                if (color.isBlank()) selectedData.color?.let { color = it }
                if (licensePlate.isBlank()) selectedData.registrationPlate?.let { licensePlate = it.uppercase() }
                if (numberOfSeats.isBlank()) selectedData.numberOfSeats?.let { numberOfSeats = it.roundToInt().toString() }
                if (numberOfDoors.isBlank()) selectedData.numberOfDoors?.let { numberOfDoors = it.roundToInt().toString() }
                if (weight.isBlank()) selectedData.weight?.let { weight = it.roundToInt().toString() }
                if (engineCode.isBlank()) selectedData.engineCode?.let { engineCode = it }
                if (emissionStandard.isBlank()) {
                    selectedData.emissionStandard?.let {
                        if (it in emissionStandards) emissionStandard = it
                        else if (it.contains("Euro", ignoreCase = true)) {
                            emissionStandards.find { s -> it.contains(s.takeLast(1)) }?.let { standard ->
                                emissionStandard = standard
                            }
                        }
                    }
                }
                if (gearboxType.isBlank()) selectedData.gearboxType?.let { if (it in gearboxTypes) gearboxType = it }
                if (drivetrain.isBlank()) selectedData.drivetrain?.let { if (it in drivetrainOptions) drivetrain = it }
                if (engineLayout.isBlank()) selectedData.engineLayout?.let { if (it in engineLayouts) engineLayout = it }
                if (cylinderLayout.isBlank()) selectedData.cylinderLayout?.let { if (it in cylinderLayouts) cylinderLayout = it }
                if (fuelTankCapacity.isBlank()) selectedData.fuelTankCapacity?.let { fuelTankCapacity = it.toString() }
                if (topSpeed.isBlank()) selectedData.topSpeed?.let { topSpeed = it.roundToInt().toString() }
                if (acceleration0to100.isBlank()) selectedData.acceleration0to100?.let { acceleration0to100 = it.toString() }
                if (fuelConsumptionCombined.isBlank()) selectedData.fuelConsumptionCombined?.let { fuelConsumptionCombined = it.toString() }
                if (co2Emissions.isBlank()) selectedData.co2Emissions?.let { co2Emissions = it.roundToInt().toString() }
                
                if (airbags.isBlank()) selectedData.airbags?.let { airbags = it.roundToInt().toString() }
                if (generation.isBlank()) selectedData.generation?.let { generation = it }
                if (vehicleType.isBlank()) selectedData.vehicleType?.let { if (it in vehicleTypes) vehicleType = it }
                if (manufacturingCountry.isBlank()) selectedData.manufacturingCountry?.let { manufacturingCountry = it }
                if (aspiration.isBlank()) selectedData.aspiration?.let { if (it in aspirationOptions) aspiration = it }
                if (fuelConsumptionUrban.isBlank()) selectedData.fuelConsumptionUrban?.let { fuelConsumptionUrban = it.toString() }
                if (fuelConsumptionExtraUrban.isBlank()) selectedData.fuelConsumptionExtraUrban?.let { fuelConsumptionExtraUrban = it.toString() }
                if (length.isBlank()) selectedData.length?.let { length = it.roundToInt().toString() }
                if (width.isBlank()) selectedData.width?.let { width = it.roundToInt().toString() }
                if (height.isBlank()) selectedData.height?.let { height = it.roundToInt().toString() }
                if (wheelbase.isBlank()) selectedData.wheelbase?.let { wheelbase = it.roundToInt().toString() }
                if (bootSpace.isBlank()) selectedData.bootSpace?.let { bootSpace = it.roundToInt().toString() }
                if (frontSuspension.isBlank()) selectedData.frontSuspension?.let { frontSuspension = it }
                if (rearSuspension.isBlank()) selectedData.rearSuspension?.let { rearSuspension = it }
                if (frontBrakes.isBlank()) selectedData.frontBrakes?.let { frontBrakes = it }
                if (rearBrakes.isBlank()) selectedData.rearBrakes?.let { rearBrakes = it }

                dataToConfirm = null
            }
    }



    var countryExpanded by remember { mutableStateOf(false) }
    var plateCountryQuery by remember { mutableStateOf("") }
    var showFullPlateCountryList by remember { mutableStateOf(false) }

    var manufacturingCountryExpanded by remember { mutableStateOf(false) }
    var manufacturingCountryQuery by remember { mutableStateOf("") }
    var showFullMfgCountryList by remember { mutableStateOf(false) }

    val filteredPlateCountries = remember(plateCountryQuery, sortedCountries, showFullPlateCountryList) {
        if (showFullPlateCountryList || plateCountryQuery.isBlank()) sortedCountries
        else sortedCountries.filter { country ->
            val localizedName = CarTranslations.getCountryName(context, country.code, country.name)
            country.name.contains(plateCountryQuery, ignoreCase = true) ||
            country.code.contains(plateCountryQuery, ignoreCase = true) ||
            localizedName.contains(plateCountryQuery, ignoreCase = true)
        }
    }

    val filteredManufacturingCountries = remember(manufacturingCountryQuery, sortedCountries, showFullMfgCountryList) {
        if (showFullMfgCountryList || manufacturingCountryQuery.isBlank()) sortedCountries
        else sortedCountries.filter { country ->
            val localizedName = CarTranslations.getCountryName(context, country.code, country.name)
            country.name.contains(manufacturingCountryQuery, ignoreCase = true) ||
            country.code.contains(manufacturingCountryQuery, ignoreCase = true) ||
            localizedName.contains(manufacturingCountryQuery, ignoreCase = true)
        }
    }
    var makeExpanded by remember { mutableStateOf(false) }
    var showFullBrandList by remember { mutableStateOf(false) }
    var fuelTypeExpanded by remember { mutableStateOf(false) }
    var enginePositionExpanded by remember { mutableStateOf(false) }
    var engineLayoutExpanded by remember { mutableStateOf(false) }
    var emissionStandardExpanded by remember { mutableStateOf(false) }
    var aspirationExpanded by remember { mutableStateOf(false) }
    var cylinderLayoutExpanded by remember { mutableStateOf(false) }
    var drivetrainExpanded by remember { mutableStateOf(false) }
    var gearboxTypeExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }
    var showFullModelList by remember { mutableStateOf(false) }
    var frontBrakesExpanded by remember { mutableStateOf(false) }
    var rearBrakesExpanded by remember { mutableStateOf(false) }
    var frontSuspensionExpanded by remember { mutableStateOf(false) }
    var rearSuspensionExpanded by remember { mutableStateOf(false) }
    var vehicleTypeExpanded by remember { mutableStateOf(false) }

    var powerUnitExpanded by remember { mutableStateOf(false) }
    val powerUnits = listOf("hp", "kW")
    
    val density = LocalDensity.current

    val onToggleSafety = { id: String ->
        selectedSafetySystems = if (id in selectedSafetySystems) {
            selectedSafetySystems - id
        } else {
            selectedSafetySystems + id
        }
    }

    val safetyEquipment = remember {
        listOf(
            CarEquipment.ABS to R.string.equip_abs,
            CarEquipment.ESP to R.string.equip_esp,
            CarEquipment.ASR to R.string.equip_asr,
            CarEquipment.TPMS to R.string.equip_tpms,
            CarEquipment.ISOFIX to R.string.equip_isofix,
            CarEquipment.LANE_ASSIST to R.string.equip_lane_assist,
            CarEquipment.AEB to R.string.equip_aeb,
            CarEquipment.BLIND_SPOT to R.string.equip_blind_spot,
            CarEquipment.ADAPTIVE_CRUISE to R.string.equip_adaptive_cruise
        )
    }

    // Local states for each dropdown width to ensure isolation
    var makeWidth by remember { mutableStateOf(0.dp) }
    var modelWidth by remember { mutableStateOf(0.dp) }
    var colorWidth by remember { mutableStateOf(0.dp) }
    var countryWidth by remember { mutableStateOf(0.dp) }
    var vehicleTypeWidth by remember { mutableStateOf(0.dp) }
    var manufacturingCountryWidth by remember { mutableStateOf(0.dp) }
    var fuelTypeWidth by remember { mutableStateOf(0.dp) }
    var fuelSystemWidth by remember { mutableStateOf(0.dp) }
    var aspirationWidth by remember { mutableStateOf(0.dp) }
    var powerUnitWidth by remember { mutableStateOf(0.dp) }
    var enginePositionWidth by remember { mutableStateOf(0.dp) }
    var engineLayoutWidth by remember { mutableStateOf(0.dp) }
    var cylinderLayoutWidth by remember { mutableStateOf(0.dp) }
    var emissionStandardWidth by remember { mutableStateOf(0.dp) }
    var gearboxTypeWidth by remember { mutableStateOf(0.dp) }
    var drivetrainWidth by remember { mutableStateOf(0.dp) }
    var frontSuspensionWidth by remember { mutableStateOf(0.dp) }
    var rearSuspensionWidth by remember { mutableStateOf(0.dp) }
    var frontBrakesWidth by remember { mutableStateOf(0.dp) }
    var rearBrakesWidth by remember { mutableStateOf(0.dp) }

    var generationExpanded by remember { mutableStateOf(false) }
    var generationWidth by remember { mutableStateOf(0.dp) }
    var engineBadgeExpanded by remember { mutableStateOf(false) }
    var engineWidth by remember { mutableStateOf(0.dp) }
    var yearExpanded by remember { mutableStateOf(false) }
    var yearWidth by remember { mutableStateOf(0.dp) }
    var engineSizeExpanded by remember { mutableStateOf(false) }
    var engineSizeWidth by remember { mutableStateOf(0.dp) }
    var powerExpanded by remember { mutableStateOf(false) }
    var powerWidth by remember { mutableStateOf(0.dp) }
    var gearsExpanded by remember { mutableStateOf(false) }
    var gearsWidth by remember { mutableStateOf(0.dp) }

    val variantsForBadge = remember(make, model, generation, engineVariant, context) {
        if (make.isBlank() || model.isBlank()) emptyList()
        else CarEngines.getVariants(context, make, model, generation, engineVariant)
    }

    val clearEngineSpecs: () -> Unit = {
        engineCode = ""
        engineSize = ""
        fuelType = ""
        fuelSystem = ""
        aspiration = ""
        power = ""
        torque = ""
        cylinderLayout = ""
        numberOfCylinders = ""
        valvesPerCylinder = ""
        totalValvesInput = ""
        valvetrain = ""
        emissionStandard = ""
        topSpeed = ""
        acceleration0to100 = ""
        fuelConsumptionCombined = ""
        fuelConsumptionUrban = ""
        fuelConsumptionExtraUrban = ""
        co2Emissions = ""
        fuelTankCapacity = ""
        drivetrain = ""
        gearboxType = ""
        gears = ""
        particulateFilter = ""
        adBlue = false
        facelift = false
        faceliftName = ""
    }

    val clearGenerationSpecs: () -> Unit = {
        bodyStyleName = ""
        enginePosition = ""
        engineLayout = ""
        manufacturingCountry = ""
        length = ""
        width = ""
        height = ""
        wheelbase = ""
        weight = ""
        bootSpace = ""
        numberOfSeats = ""
        numberOfDoors = ""
        vehicleType = ""
        frontSuspension = ""
        rearSuspension = ""
        frontBrakes = ""
        rearBrakes = ""
        tireWidth = ""
        tireAspectRatio = ""
        tireDiameter = ""
        tireRows = listOf(Triple("", "", ""))
        airbags = ""
        euroNcapStars = ""
        selectedSafetySystems = emptySet()
    }

    val applyGenerationMeta: (GenerationMeta?) -> Unit = { meta ->
        if (meta != null) {
            if (meta.enginePosition in enginePositions) enginePosition = meta.enginePosition
            if (meta.engineLayout in engineLayouts) engineLayout = meta.engineLayout
            if (meta.manufacturingCountry.isNotBlank()) manufacturingCountry = meta.manufacturingCountry
            if (meta.length.isNotBlank()) length = meta.length
            if (meta.width.isNotBlank()) width = meta.width
            if (meta.height.isNotBlank()) height = meta.height
            if (meta.wheelbase.isNotBlank()) wheelbase = meta.wheelbase
            if (meta.weight.isNotBlank()) weight = meta.weight
            if (meta.bootSpace.isNotBlank()) bootSpace = meta.bootSpace
            if (meta.numberOfSeats.isNotBlank()) numberOfSeats = meta.numberOfSeats
            if (meta.numberOfDoors.isNotBlank()) numberOfDoors = meta.numberOfDoors
            if (meta.vehicleType in vehicleTypes) vehicleType = meta.vehicleType
            if (meta.frontSuspension in frontSuspensionOptions) frontSuspension = meta.frontSuspension
            if (meta.rearSuspension in rearSuspensionOptions) rearSuspension = meta.rearSuspension
            if (meta.frontBrakes in brakeOptions) frontBrakes = meta.frontBrakes
            if (meta.rearBrakes in brakeOptions) rearBrakes = meta.rearBrakes
            if (meta.tires.isNotEmpty()) {
                val mappedRows = meta.tires
                    .map { Triple(it.width, it.aspectRatio, it.diameter) }
                    .filter { it.first.isNotBlank() || it.second.isNotBlank() || it.third.isNotBlank() }
                    .distinct()
                if (mappedRows.isNotEmpty()) {
                    tireRows = mappedRows
                    tireWidth = mappedRows.first().first
                    tireAspectRatio = mappedRows.first().second
                    tireDiameter = mappedRows.first().third
                }
            } else {
                if (meta.tireWidth.isNotBlank()) tireWidth = meta.tireWidth
                if (meta.tireAspectRatio.isNotBlank()) tireAspectRatio = meta.tireAspectRatio
                if (meta.tireDiameter.isNotBlank()) tireDiameter = meta.tireDiameter
                if (meta.tireWidth.isNotBlank() || meta.tireAspectRatio.isNotBlank() || meta.tireDiameter.isNotBlank()) {
                    tireRows = listOf(Triple(meta.tireWidth, meta.tireAspectRatio, meta.tireDiameter))
                }
            }

            if (meta.safety.airbags.isNotEmpty() && airbags.isBlank()) {
                airbags = meta.safety.airbags.first().toString()
            }
            meta.safety.euroNcapStars?.let { euroNcapStars = it.toString() }
            if (meta.safety.equipmentIds.isNotEmpty()) {
                selectedSafetySystems = selectedSafetySystems + meta.safety.equipmentIds
            }
        }
    }

    val applyUniqueSpecs: (List<EngineSpec>, Boolean) -> Unit = { specs, resetAmbiguous ->
        if (specs.isNotEmpty()) {
            CarEngines.uniqueValue(specs) { it.engineCode }?.let { engineCode = it }
                ?: if (resetAmbiguous) engineCode = "" else Unit

            CarEngines.uniqueValue(specs) { it.aspiration }?.takeIf { it in aspirationOptions }?.let { aspiration = it }
                ?: if (resetAmbiguous) aspiration = "" else Unit

            CarEngines.uniqueValue(specs) { it.displacementCc }?.let { engineSize = it }
                ?: if (resetAmbiguous) engineSize = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedFuel }?.takeIf { it in fuelTypes }?.let { fuelType = it }
                ?: if (resetAmbiguous) fuelType = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedFuelSystem }?.let { fuelSystem = it }
                ?: if (resetAmbiguous) fuelSystem = "" else Unit

            CarEngines.uniqueValue(specs) { it.powerForUnit(powerUnit) }?.let { power = it }
                ?: if (resetAmbiguous) power = "" else Unit

            CarEngines.uniqueValue(specs) { it.torqueNm }?.let { torque = it }
                ?: if (resetAmbiguous) torque = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedCylinderLayout }?.takeIf { it in cylinderLayouts }?.let { cylinderLayout = it }
                ?: if (resetAmbiguous) cylinderLayout = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedCylinderCount }?.let { numberOfCylinders = it }
                ?: if (resetAmbiguous) numberOfCylinders = "" else Unit

            CarEngines.uniqueValue(specs) { it.valvesPerCylinder }?.let { valvesPerCylinder = it }
                ?: if (resetAmbiguous) valvesPerCylinder = "" else Unit

            CarEngines.uniqueValue(specs) { it.valvetrain }?.let { valvetrain = it }
                ?: if (resetAmbiguous) valvetrain = "" else Unit

            CarEngines.uniqueValue(specs) { it.euroStandard }?.takeIf { it in emissionStandards }?.let { emissionStandard = it }
                ?: if (resetAmbiguous) emissionStandard = "" else Unit

            CarEngines.uniqueValue(specs) { it.topSpeedKmh }?.let { topSpeed = it }
                ?: if (resetAmbiguous) topSpeed = "" else Unit

            CarEngines.uniqueValue(specs) { it.zeroToHundredS }?.let { acceleration0to100 = it }
                ?: if (resetAmbiguous) acceleration0to100 = "" else Unit

            CarEngines.uniqueValue(specs) { it.fuelCombinedL100 }?.let { fuelConsumptionCombined = it }
                ?: if (resetAmbiguous) fuelConsumptionCombined = "" else Unit

            CarEngines.uniqueValue(specs) { it.fuelCityL100 }?.let { fuelConsumptionUrban = it }
                ?: if (resetAmbiguous) fuelConsumptionUrban = "" else Unit

            CarEngines.uniqueValue(specs) { it.fuelHighwayL100 }?.let { fuelConsumptionExtraUrban = it }
                ?: if (resetAmbiguous) fuelConsumptionExtraUrban = "" else Unit

            CarEngines.uniqueValue(specs) { it.co2Gkm }?.let { co2Emissions = it }
                ?: if (resetAmbiguous) co2Emissions = "" else Unit

            CarEngines.uniqueValue(specs) { it.fuelTankCapacityL }?.let { fuelTankCapacity = it }
                ?: if (resetAmbiguous) fuelTankCapacity = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedDrivetrain }?.takeIf { it in drivetrainOptions }?.let { drivetrain = it }
                ?: if (resetAmbiguous) drivetrain = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedGearbox }?.takeIf { it in gearboxTypes }?.let { gearboxType = it }
                ?: if (resetAmbiguous) gearboxType = "" else Unit

            CarEngines.uniqueValue(specs) { it.mappedGears }?.let { gears = it }
                ?: if (resetAmbiguous) gears = "" else Unit

            CarEngines.uniqueValue(specs) { it.weight }?.let { weight = it }

            CarEngines.uniqueValue(specs) { it.particulateFilter }?.let { particulateFilter = it }
                ?: if (resetAmbiguous) particulateFilter = "" else Unit

            val distinctAdBlue = specs.map { it.adBlue }.distinct()
            if (distinctAdBlue.size == 1 && distinctAdBlue.first() != null) {
                adBlue = distinctAdBlue.first() == true
            } else if (resetAmbiguous) {
                adBlue = false
            }

            val distinctFacelift = specs.map { it.facelift }.distinct()
            if (distinctFacelift.size == 1) facelift = distinctFacelift.first()
            else if (resetAmbiguous) facelift = false

            CarEngines.uniqueValue(specs) { it.faceliftName }?.let { faceliftName = it }
                ?: if (resetAmbiguous) faceliftName = "" else Unit
        }
    }

    val cascadeNarrowSpecs: (
        String, String, String, String, String, String, String
    ) -> Unit = { p, cc, f, gb, gr, drv, euro ->
        if (variantsForBadge.isNotEmpty()) {
            val narrowed = CarEngines.filterSpecs(
                variants = variantsForBadge,
                power = p,
                powerUnit = powerUnit,
                engineSize = cc,
                fuelType = f,
                gearboxType = gb,
                gears = gr,
                drivetrain = drv,
                emissionStandard = euro,
            )
            applyUniqueSpecs(narrowed, false)
        }
    }

    val yearCatalogOptions = remember(generation, variantsForBadge) {
        if (generation.isBlank() && variantsForBadge.isEmpty()) emptyList()
        else CarSpecsRepository.getYearsForGeneration(generation, variantsForBadge)
    }
    val engineSizeCatalogOptions = remember(variantsForBadge) {
        CarSpecsRepository.distinctValues(variantsForBadge) { it.displacementCc }
    }
    val fuelCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedFuel }.filter { it in fuelTypes }
        matched.ifEmpty { fuelTypes }
    }
    val powerCatalogOptions = remember(variantsForBadge, powerUnit) {
        CarSpecsRepository.distinctValues(variantsForBadge) { it.powerForUnit(powerUnit) }
    }
    val emissionCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.euroStandard }.filter { it in emissionStandards }
        matched.ifEmpty { emissionStandards }
    }
    val gearboxCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedGearbox }.filter { it in gearboxTypes }
        matched.ifEmpty { gearboxTypes }
    }
    val gearsCatalogOptions = remember(variantsForBadge) {
        CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedGears }
    }
    val drivetrainCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedDrivetrain }.filter { it in drivetrainOptions }
        matched.ifEmpty { drivetrainOptions }
    }
    val aspirationCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.aspiration }.filter { it in aspirationOptions }
        matched.ifEmpty { aspirationOptions }
    }
    val valvetrainCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.valvetrain }
        matched.ifEmpty { valvetrainOptions }
    }
    val cylinderLayoutCatalogOptions = remember(variantsForBadge) {
        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedCylinderLayout }.filter { it in cylinderLayouts }
        matched.ifEmpty { cylinderLayouts }
    }


    val currentSnapshot: () -> List<Any?> = {
        listOf(
            licensePlate, selectedCountry?.code, make, model, generation, bodyStyleName,
            engineVariant, particulateFilter, adBlue, facelift, faceliftName, vin, year,
            engineSize, fuelType, color, power, powerUnit, torque, engineCode, enginePosition,
            engineLayout, cylinderLayout, emissionStandard, topSpeed, aspiration, numberOfCylinders,
            valvesPerCylinder, valvetrain, acceleration0to100, fuelConsumptionCombined, fuelConsumptionUrban,
            fuelConsumptionExtraUrban, co2Emissions, length, width, height, wheelbase, weight,
            numberOfSeats, numberOfDoors, bootSpace, tireWidth, tireAspectRatio, tireDiameter,
            tireRows, fuelTankCapacity, batteryCapacity, drivetrain, gearboxType, gears,
            fuelSystem, frontSuspension, rearSuspension, frontBrakes, rearBrakes, vehicleType,
            manufacturingCountry, airbags, euroNcapStars, selectedSafetySystems
        )
    }

    var initialSnapshot by remember(carId) { mutableStateOf<List<Any?>?>(null) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val handleBack = {
        val base = initialSnapshot
        if (base != null && currentSnapshot() != base) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleBack)

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_changes_title)) },
            text = { Text(stringResource(R.string.discard_changes_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(
                        stringResource(R.string.discard_changes_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    LaunchedEffect(carId) {
        if (carId != null) {
            viewModel.loadCar(carId)
            val car = viewModel.getCarData(carId)
            if (car != null) {
                licensePlate = car.licensePlate
                selectedCountry = europeanCountries.find { it.code == car.plateCountry }
                
                make = car.make
                model = car.model
                generation = car.generation
                engineVariant = car.engineVariant
                vin = car.vin
                year = car.year.takeIf { it != 0 }?.toString() ?: ""
                engineSize = car.engineSize
                fuelType = car.fuelType
                fuelSystem = car.fuelSystem
                color = car.color

                power = car.power.takeIf { it != 0 }?.toString() ?: ""
                powerUnit = car.powerUnit.ifBlank { "hp" }
                torque = car.torque.takeIf { it != 0 }?.toString() ?: ""
                engineCode = car.engineCode
                enginePosition = car.enginePosition
                engineLayout = car.engineLayout
                cylinderLayout = car.cylinderLayout
                emissionStandard = car.emissionStandard
                aspiration = car.aspiration
                
                val displayTopSpeed = CarFormatters.fromCanonicalSpeed(car.topSpeed, usesMiles)
                topSpeed = displayTopSpeed.takeIf { it != 0.0 }?.roundToInt()?.toString() ?: ""
                
                acceleration0to100 = car.acceleration0to100.takeIf { it != 0.0 }?.toString() ?: ""
                fuelConsumptionCombined = car.fuelConsumptionCombined.let { if (it == 0.0) "" else String.format(java.util.Locale.US, "%.2f", CarFormatters.fromCanonicalConsumption(it, usesMiles)) }
                fuelConsumptionUrban = car.fuelConsumptionUrban.let { if (it == 0.0) "" else String.format(java.util.Locale.US, "%.2f", CarFormatters.fromCanonicalConsumption(it, usesMiles)) }
                fuelConsumptionExtraUrban = car.fuelConsumptionExtraUrban.let { if (it == 0.0) "" else String.format(java.util.Locale.US, "%.2f", CarFormatters.fromCanonicalConsumption(it, usesMiles)) }
                co2Emissions = car.co2Emissions.takeIf { it != 0 }?.toString() ?: ""

                numberOfCylinders = car.numberOfCylinders.takeIf { it != 0 }?.toString() ?: ""
                valvesPerCylinder = car.valvesPerCylinder.takeIf { it != 0 }?.toString() ?: ""
                valvetrain = car.valvetrain
                
                length = car.length.takeIf { it != 0 }?.toString() ?: ""
                width = car.width.takeIf { it != 0 }?.toString() ?: ""
                height = car.height.takeIf { it != 0 }?.toString() ?: ""
                wheelbase = car.wheelbase.takeIf { it != 0 }?.toString() ?: ""
                weight = car.weight.takeIf { it != 0 }?.toString() ?: ""
                numberOfSeats = car.numberOfSeats.takeIf { it != 0 }?.toString() ?: ""
                numberOfDoors = car.numberOfDoors.takeIf { it != 0 }?.toString() ?: ""
                bootSpace = car.bootSpace.takeIf { it != 0 }?.toString() ?: ""
                tireWidth = car.tireWidth.takeIf { it != 0 }?.toString() ?: ""
                tireAspectRatio = car.tireAspectRatio.takeIf { it != 0 }?.toString() ?: ""
                tireDiameter = car.tireDiameter.takeIf { it != 0 }?.toString() ?: ""
                val parsedTireRows = car.approvedTires.mapNotNull { raw ->
                    val m = Regex("""(\d+)\s*/\s*(\d+)\s*[Rr]?\s*(\d+)""").find(raw)
                    if (m != null) Triple(m.groupValues[1], m.groupValues[2], m.groupValues[3]) else null
                }
                tireRows = if (parsedTireRows.isNotEmpty()) {
                    parsedTireRows
                } else if (tireWidth.isNotEmpty() || tireAspectRatio.isNotEmpty() || tireDiameter.isNotEmpty()) {
                    listOf(Triple(tireWidth, tireAspectRatio, tireDiameter))
                } else {
                    listOf(Triple("", "", ""))
                }
                
                fuelTankCapacity = car.fuelTankCapacity.takeIf { it != 0.0 }?.toString() ?: ""
                batteryCapacity = car.batteryCapacity.takeIf { it != 0.0 }?.toString() ?: ""
                drivetrain = car.drivetrain
                gearboxType = car.gearboxType
                gears = car.gears
                frontSuspension = car.frontSuspension
                rearSuspension = car.rearSuspension
                frontBrakes = car.frontBrakes
                rearBrakes = car.rearBrakes
                vehicleType = car.vehicleType
                manufacturingCountry = car.manufacturingCountry

                airbags = car.airbags.takeIf { it != 0 }?.toString() ?: ""
                euroNcapStars = car.euroNcapStars.takeIf { it in 1..5 }?.toString() ?: ""
                selectedSafetySystems = car.equipments.toSet()
                bodyStyleName = car.bodyStyleName
                particulateFilter = car.particulateFilter
                adBlue = car.adBlue
                facelift = car.facelift
                faceliftName = car.faceliftName
            }
        }
        initialSnapshot = currentSnapshot()
    }

    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onCarSaved()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (carId == null) stringResource(R.string.car_add_title) else stringResource(R.string.car_edit_title)) },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    var scanMenuExpanded by remember { mutableStateOf(false) }
                    val isScanning = state is AddCarState.Scanning
                    Box {
                        IconButton(
                            onClick = { scanMenuExpanded = true },
                            enabled = !isScanning && state !is AddCarState.Pending
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = stringResource(R.string.car_scan_photo),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = scanMenuExpanded,
                            onDismissRequest = { scanMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.car_scan_photo)) },
                                leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                                onClick = {
                                    scanMenuExpanded = false
                                    photoPicker.launch("image/*")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.car_scan_pdf)) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.InsertDriveFile, contentDescription = null) },
                                onClick = {
                                    scanMenuExpanded = false
                                    pdfPicker.launch("application/pdf")
                                }
                            )
                        }
                    }
                    val canSave by remember(make, model, state) { derivedStateOf { make.isNotBlank() && model.isNotBlank() && state !is AddCarState.Pending } }
                    if (state is AddCarState.Pending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp).padding(end = 16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        TextButton(
                            onClick = {
                                viewModel.onAddOrUpdateCar(
                                    licensePlate = licensePlate,
                                    plateCountry = selectedCountry?.code ?: "",
                                    make = make,
                                    model = model,
                                    generation = generation,
                                    vin = vin,
                                    year = year,
                                    engineSize = engineSize,
                                    fuelType = fuelType,
                                    fuelSystem = fuelSystem,
                                    color = color,
                                    power = power,
                                    powerUnit = powerUnit,
                                    torque = torque,
                                    engineCode = engineCode,
                                    enginePosition = enginePosition,
                                    engineLayout = engineLayout,
                                    cylinderLayout = cylinderLayout,
                                    emissionStandard = emissionStandard,
                                    length = length,
                                    width = width,
                                    height = height,
                                    wheelbase = wheelbase,
                                    fuelTankCapacity = fuelTankCapacity,
                                    batteryCapacity = batteryCapacity,
                                    drivetrain = drivetrain,
                                    gearboxType = gearboxType,
                                    gears = gears,
                                    frontSuspension = frontSuspension,
                                    rearSuspension = rearSuspension,
                                    vehicleType = vehicleType,
                                    manufacturingCountry = manufacturingCountry,
                                    topSpeed = topSpeed,
                                    weight = weight,
                                    numberOfSeats = numberOfSeats,
                                    numberOfCylinders = numberOfCylinders,
                                    valvesPerCylinder = valvesPerCylinder,
                                    valvetrain = valvetrain,
                                    numberOfDoors = numberOfDoors,
                                    bootSpace = bootSpace,
                                    tireWidth = tireWidth,
                                    tireAspectRatio = tireAspectRatio,
                                    tireDiameter = tireDiameter,
                                    engineVariant = engineVariant,
                                    aspiration = aspiration,
                                    frontBrakes = frontBrakes,
                                    rearBrakes = rearBrakes,
                                    acceleration0to100 = acceleration0to100,
                                    fuelConsumptionCombined = fuelConsumptionCombined,
                                    fuelConsumptionUrban = fuelConsumptionUrban,
                                    fuelConsumptionExtraUrban = fuelConsumptionExtraUrban,
                                    co2Emissions = co2Emissions,
                                    airbags = airbags,
                                    euroNcapStars = euroNcapStars,
                                    equipments = selectedSafetySystems.toList(),
                                    bodyStyleName = bodyStyleName,
                                    particulateFilter = particulateFilter,
                                    adBlue = adBlue,
                                    facelift = facelift,
                                    faceliftName = faceliftName,
                                    approvedTires = tireRows
                                        .filter { it.first.isNotBlank() && it.second.isNotBlank() && it.third.isNotBlank() }
                                        .map { "${it.first}/${it.second} R${it.third}" }
                                        .distinct()
                                )
                            },
                            enabled = canSave
                        ) {
                            Text(
                                stringResource(R.string.common_save),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (canSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val tabItems = listOf(
            stringResource(R.string.car_tab_identity) to Icons.Default.DirectionsCar,
            stringResource(R.string.car_tab_engine) to com.dariusepure.caractivitylog.ui.components.CheckEngineIcon,
            stringResource(R.string.car_tab_emissions) to Icons.Default.Eco,
            stringResource(R.string.car_tab_transmission) to Icons.Default.Speed,
            stringResource(R.string.car_tab_dimensions) to Icons.Default.Straighten,
            stringResource(R.string.car_tab_chassis) to com.dariusepure.caractivitylog.ui.components.DrivetrainChassisIcon,
            stringResource(R.string.car_tab_safety) to Icons.Default.Security,
        )
        val tabTitles = tabItems.map { it.first }
        val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { tabItems.size })
        val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            (state as? AddCarState.Error)?.let { error ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = error.message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                tabItems.forEachIndexed { index, (title, icon) ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(index) }
                        },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = title,
                                maxLines = 1,
                                fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
            // --- 1. IDENTITY ---
            if (page == 0) {
                Text(
                    text = stringResource(R.string.car_section_vehicle),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                val availableBrands = remember(context) { CarSpecsRepository.getAvailableBrands(context) }
                val filteredBrands = remember(make, showFullBrandList, availableBrands) {
                    if (showFullBrandList || make.isEmpty()) availableBrands
                    else availableBrands.filter { it.startsWith(make, ignoreCase = true) }
                }

                ExposedDropdownMenuBox(
                    expanded = makeExpanded,
                    onExpandedChange = { 
                        if (!it) showFullBrandList = false
                        makeExpanded = it 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = make,
                        onValueChange = { 
                            make = it.lowercase().replaceFirstChar { char -> char.uppercase() } 
                            showFullBrandList = false
                            makeExpanded = make.isNotEmpty() && filteredBrands.isNotEmpty()
                        },
                        label = { Text(stringResource(R.string.car_make_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { makeWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        leadingIcon = {
                            val matchedBrand = availableBrands.firstOrNull { it.equals(make.trim(), ignoreCase = true) }
                            val selectedLogoModel = remember(matchedBrand, context) {
                                matchedBrand?.let { CarFormatters.getBrandLogoPath(it, context) }
                            }
                            if (selectedLogoModel != null) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = coil.compose.rememberAsyncImagePainter(selectedLogoModel),
                                        contentDescription = matchedBrand,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .padding(3.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            } else {
                                Icon(Icons.Outlined.DirectionsCar, null, modifier = Modifier.size(24.dp))
                            }
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (make.isNotEmpty()) {
                                    IconButton(
                                        onClick = { 
                                            make = ""
                                            model = ""
                                            generation = ""
                                            engineVariant = ""
                                            year = ""
                                            clearGenerationSpecs()
                                            clearEngineSpecs()
                                            showFullBrandList = true
                                            makeExpanded = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = makeExpanded)
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters
                        ),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    
                    if (filteredBrands.isNotEmpty() && makeExpanded) {
                        Popup(
                            onDismissRequest = { 
                                makeExpanded = false
                                showFullBrandList = false
                            },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(makeWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredBrands.forEach { brand ->
                                        val logoModel = CarFormatters.getBrandLogoPath(brand, context)
                                        DropdownMenuItem(
                                            text = { 
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (logoModel != null) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(32.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Image(
                                                                painter = coil.compose.rememberAsyncImagePainter(logoModel),
                                                                contentDescription = null,
                                                                modifier = Modifier
                                                                    .size(32.dp)
                                                                    .padding(4.dp)
                                                                    .clip(CircleShape),
                                                                contentScale = ContentScale.Fit
                                                            )
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                    }
                                                    Text(brand)
                                                }
                                            },
                                            onClick = {
                                                if (make != brand) {
                                                    model = ""
                                                    generation = ""
                                                    engineVariant = ""
                                                    year = ""
                                                    clearGenerationSpecs()
                                                    clearEngineSpecs()
                                                }
                                                make = brand
                                                makeExpanded = false
                                                showFullBrandList = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val modelsForBrand = remember(make, context) { CarSpecsRepository.getModelsForBrand(context, make) }
                val filteredModels = remember(model, modelsForBrand, showFullModelList) {
                    if (showFullModelList || model.isEmpty()) modelsForBrand
                    else modelsForBrand.filter { it.startsWith(model, ignoreCase = true) }
                }

                ExposedDropdownMenuBox(
                    expanded = modelExpanded,
                    onExpandedChange = { 
                        if (!it) showFullModelList = false
                        modelExpanded = it 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = model,
                        onValueChange = { 
                            model = it 
                            showFullModelList = false
                            modelExpanded = model.isNotEmpty() && filteredModels.isNotEmpty()
                        },
                        label = { Text(stringResource(R.string.car_model_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { modelWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (model.isNotEmpty()) {
                                    IconButton(
                                        onClick = { 
                                            model = ""
                                            generation = ""
                                            engineVariant = ""
                                            year = ""
                                            clearGenerationSpecs()
                                            clearEngineSpecs()
                                            showFullModelList = true
                                            modelExpanded = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (modelsForBrand.isNotEmpty()) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    
                    if (filteredModels.isNotEmpty() && modelExpanded) {
                        Popup(
                            onDismissRequest = { 
                                modelExpanded = false
                                showFullModelList = false
                            },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(modelWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredModels.forEach { carModel ->
                                        DropdownMenuItem(
                                            text = { Text(carModel) },
                                            onClick = {
                                                if (model != carModel) {
                                                    generation = ""
                                                    engineVariant = ""
                                                    year = ""
                                                    clearGenerationSpecs()
                                                    clearEngineSpecs()
                                                }
                                                model = carModel
                                                modelExpanded = false
                                                showFullModelList = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                val generationsForModel = remember(make, model) {
                    CarEngines.getGenerations(context, make, model)
                }
                val filteredGenerations = remember(generation, generationsForModel) {
                    if (generation.isBlank()) generationsForModel
                    else generationsForModel.filter { it.contains(generation, ignoreCase = true) }
                }

                ExposedDropdownMenuBox(
                    expanded = generationExpanded && filteredGenerations.isNotEmpty(),
                    onExpandedChange = { generationExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = generation,
                        onValueChange = {
                            generation = it
                            generationExpanded = filteredGenerations.isNotEmpty()
                        },
                        label = { Text(stringResource(R.string.car_generation_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { generationWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (generation.isNotEmpty()) {
                                    IconButton(onClick = {
                                        generation = ""
                                        engineVariant = ""
                                        year = ""
                                        clearGenerationSpecs()
                                        clearEngineSpecs()
                                        generationExpanded = generationsForModel.isNotEmpty()
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (generationsForModel.isNotEmpty()) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = generationExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (generationExpanded && filteredGenerations.isNotEmpty()) {
                        Popup(
                            onDismissRequest = { generationExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(generationWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredGenerations.forEach { genOption ->
                                        DropdownMenuItem(
                                            text = { Text(genOption) },
                                            onClick = {
                                                if (generation != genOption) {
                                                    engineVariant = ""
                                                    year = ""
                                                    clearGenerationSpecs()
                                                    clearEngineSpecs()
                                                }
                                                generation = genOption
                                                generationExpanded = false
                                                applyGenerationMeta(CarEngines.getGenerationMeta(context, make, model, genOption))
                                                engineBadgeExpanded = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val badgesForGen = remember(make, model, generation) {
                    CarEngines.getBadges(context, make, model, generation)
                }
                val filteredBadges = remember(engineVariant, badgesForGen) {
                    if (engineVariant.isBlank()) badgesForGen
                    else badgesForGen.filter { it.contains(engineVariant, ignoreCase = true) }
                }

                ExposedDropdownMenuBox(
                    expanded = engineBadgeExpanded && filteredBadges.isNotEmpty(),
                    onExpandedChange = { engineBadgeExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = engineVariant,
                        onValueChange = {
                            engineVariant = it
                            engineBadgeExpanded = filteredBadges.isNotEmpty()
                        },
                        label = { Text(stringResource(R.string.car_engine_variant_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { engineWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (engineVariant.isNotEmpty()) {
                                    IconButton(onClick = {
                                        engineVariant = ""
                                        clearEngineSpecs()
                                        engineBadgeExpanded = badgesForGen.isNotEmpty()
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (badgesForGen.isNotEmpty()) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = engineBadgeExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (engineBadgeExpanded && filteredBadges.isNotEmpty()) {
                        Popup(
                            onDismissRequest = { engineBadgeExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(engineWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredBadges.forEach { badge ->
                                        DropdownMenuItem(
                                            text = { Text(badge) },
                                            onClick = {
                                                engineVariant = badge
                                                engineBadgeExpanded = false
                                                val matches = CarEngines.getVariants(context, make, model, generation, badge)
                                                applyUniqueSpecs(matches, true)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                ExposedDropdownMenuBox(
                    expanded = yearExpanded && yearCatalogOptions.isNotEmpty(),
                    onExpandedChange = { yearExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { if (it.all { char -> char.isDigit() }) year = it },
                        label = { Text(stringResource(R.string.car_year_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { yearWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (year.isNotEmpty()) {
                                    IconButton(onClick = { year = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (yearCatalogOptions.isNotEmpty()) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (yearExpanded && yearCatalogOptions.isNotEmpty()) {
                        Popup(
                            onDismissRequest = { yearExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(yearWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    yearCatalogOptions.forEach { y ->
                                        DropdownMenuItem(
                                            text = { Text(y) },
                                            onClick = {
                                                year = y
                                                yearExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                var colorExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = colorExpanded,
                    onExpandedChange = { colorExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = CarTranslations.getColorLabel(context, color),
                        onValueChange = { color = it },
                        label = { Text(stringResource(R.string.car_color_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { colorWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (color.isNotEmpty()) {
                                    IconButton(onClick = { color = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = colorExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (colorExpanded) {
                        Popup(
                            onDismissRequest = { colorExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(colorWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    sortedColors.forEach { c ->
                                        DropdownMenuItem(
                                            text = { Text(CarTranslations.getColorLabel(context, c)) },
                                            onClick = {
                                                color = c
                                                colorExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                Text(
                    text = stringResource(R.string.car_section_registration),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = countryExpanded,
                    onExpandedChange = { 
                        if (!it) showFullPlateCountryList = false
                        countryExpanded = it 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val displayValue = if (countryExpanded) plateCountryQuery else selectedCountry?.let { CarTranslations.getCountryName(context, it.code, it.name) } ?: plateCountryQuery

                    OutlinedTextField(
                        value = displayValue,
                        onValueChange = { input ->
                            plateCountryQuery = input
                            showFullPlateCountryList = false
                            countryExpanded = true
                            val match = sortedCountries.find { 
                                it.code.equals(input, ignoreCase = true) || 
                                it.name.equals(input, ignoreCase = true) ||
                                CarTranslations.getCountryName(context, it.code, it.name).equals(input, ignoreCase = true)
                            }
                            selectedCountry = match
                        },
                        label = { Text(stringResource(R.string.car_plate_country_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { countryWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (displayValue.isNotEmpty()) {
                                    IconButton(
                                        onClick = { 
                                            selectedCountry = null 
                                            plateCountryQuery = ""
                                            showFullPlateCountryList = true
                                            countryExpanded = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (filteredPlateCountries.isNotEmpty() && countryExpanded) {
                        Popup(
                            onDismissRequest = { 
                                countryExpanded = false
                                showFullPlateCountryList = false
                            },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(countryWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredPlateCountries.forEach { country ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(country.flag)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(CarTranslations.getCountryName(context, country.code, country.name))
                                                }
                                            },
                                            onClick = {
                                                selectedCountry = country
                                                plateCountryQuery = CarTranslations.getCountryName(context, country.code, country.name)
                                                countryExpanded = false
                                                showFullPlateCountryList = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedCountry != null) {
    
                    OutlinedTextField(
                        value = licensePlate,
                        onValueChange = { licensePlate = it.uppercase() },
                        label = { Text(stringResource(R.string.car_license_plate_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = state !is AddCarState.Pending,
                        trailingIcon = if (licensePlate.isNotEmpty()) {
                            {
                                IconButton(onClick = { licensePlate = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        } else null
                    )
                }


                OutlinedTextField(
                    value = vin,
                    onValueChange = { input ->
                        val upperInput = input.uppercase()
                        val hasInvalidChars = upperInput.any { it in listOf('I', 'O', 'Q') }
                        val filtered = upperInput.filter { it.isLetterOrDigit() && it !in listOf('I', 'O', 'Q') }
                        if (hasInvalidChars) {
                            showVinError = true
                            Toast.makeText(context, context.getString(R.string.car_vin_invalid_chars), Toast.LENGTH_SHORT).show()
                        } else if (filtered.length > vin.length) {
                            showVinError = false
                        }
                        if (filtered.length <= 17) vin = filtered
                    },
                    label = { Text(stringResource(R.string.car_vin_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = state !is AddCarState.Pending,
                    trailingIcon = if (vin.isNotEmpty()) {
                        {
                            IconButton(onClick = { vin = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null,
                    supportingText = if (vin.isNotEmpty()) {
                        { Text("${vin.length}/17") }
                    } else null,
                    isError = (vin.isNotEmpty() && vin.length != 17) || showVinError
                )

                Text(
                    text = stringResource(R.string.car_section_body),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = vehicleTypeExpanded,
                    onExpandedChange = { vehicleTypeExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getVehicleTypeLabel(context, vehicleType),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_vehicle_type_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { vehicleTypeWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (vehicleType.isNotEmpty()) {
                                    IconButton(onClick = { vehicleType = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleTypeExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (vehicleTypeExpanded) {
                        Popup(
                            onDismissRequest = { vehicleTypeExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(vehicleTypeWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    vehicleTypes.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(getVehicleTypeLabel(context, type)) },
                                            onClick = {
                                                vehicleType = type
                                                vehicleTypeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                ExposedDropdownMenuBox(
                    expanded = manufacturingCountryExpanded,
                    onExpandedChange = { 
                        if (!it) showFullMfgCountryList = false
                        manufacturingCountryExpanded = it 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val displayValue = if (manufacturingCountryExpanded) manufacturingCountryQuery else europeanCountries.find { it.name == manufacturingCountry }?.let { CarTranslations.getCountryName(context, it.code, it.name) } ?: manufacturingCountry

                    OutlinedTextField(
                        value = displayValue,
                        onValueChange = { input ->
                            manufacturingCountryQuery = input
                            showFullMfgCountryList = false
                            manufacturingCountryExpanded = true
                            val match = sortedCountries.find { 
                                it.code.equals(input, ignoreCase = true) || 
                                it.name.equals(input, ignoreCase = true) ||
                                CarTranslations.getCountryName(context, it.code, it.name).equals(input, ignoreCase = true)
                            }
                            manufacturingCountry = match?.name ?: input
                        },
                        label = { Text(stringResource(R.string.car_manufacturing_country_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { manufacturingCountryWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (displayValue.isNotEmpty()) {
                                    IconButton(
                                        onClick = { 
                                            manufacturingCountry = ""
                                            manufacturingCountryQuery = ""
                                            showFullMfgCountryList = true
                                            manufacturingCountryExpanded = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = manufacturingCountryExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (filteredManufacturingCountries.isNotEmpty() && manufacturingCountryExpanded) {
                        Popup(
                            onDismissRequest = { 
                                manufacturingCountryExpanded = false
                                showFullMfgCountryList = false
                            },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(manufacturingCountryWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredManufacturingCountries.forEach { country ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(country.flag)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(CarTranslations.getCountryName(context, country.code, country.name))
                                                }
                                            },
                                            onClick = {
                                                manufacturingCountry = country.name
                                                manufacturingCountryQuery = CarTranslations.getCountryName(context, country.code, country.name)
                                                manufacturingCountryExpanded = false
                                                showFullMfgCountryList = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }


            // --- 2. ENGINE ---
            if (page == 1) {
                Text(
                    text = stringResource(R.string.car_engine_section_general),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                // Engine Capacity (Full width)
                ExposedDropdownMenuBox(
                    expanded = engineSizeExpanded && engineSizeCatalogOptions.size > 1,
                    onExpandedChange = { engineSizeExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = engineSize,
                        onValueChange = { engineSize = it },
                        label = { Text(stringResource(R.string.car_engine_size_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { engineSizeWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        suffix = { Text(if (context.resources.configuration.locales[0].language == "ro") "cmc" else "cc") },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (engineSize.isNotEmpty()) {
                                    IconButton(onClick = { engineSize = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (engineSizeCatalogOptions.size > 1) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = engineSizeExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (engineSizeExpanded && engineSizeCatalogOptions.size > 1) {
                        Popup(
                            onDismissRequest = { engineSizeExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(engineSizeWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    val unitSuffix = if (context.resources.configuration.locales[0].language == "ro") "cmc" else "cc"
                                    engineSizeCatalogOptions.forEach { cc ->
                                        DropdownMenuItem(
                                            text = { Text("$cc $unitSuffix") },
                                            onClick = {
                                                engineSize = cc
                                                engineSizeExpanded = false
                                                cascadeNarrowSpecs(power, cc, fuelType, gearboxType, gears, drivetrain, emissionStandard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                // Fuel & Injection System
                ExposedDropdownMenuBox(
                    expanded = fuelTypeExpanded,
                    onExpandedChange = { fuelTypeExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getFuelTypeLabel(context, fuelType),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_fuel_type_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { fuelTypeWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fuelTypeExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (fuelTypeExpanded) {
                        Popup(
                            onDismissRequest = { fuelTypeExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(fuelTypeWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    fuelCatalogOptions.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(getFuelTypeLabel(context, type)) },
                                            onClick = {
                                                fuelType = type
                                                fuelSystem = ""
                                                fuelTypeExpanded = false
                                                cascadeNarrowSpecs(power, engineSize, type, gearboxType, gears, drivetrain, emissionStandard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (fuelType == "Petrol" || fuelType == "LPG" || fuelType == "Diesel") {
                    var fuelSystemExpanded by remember { mutableStateOf(false) }
                    val baseFuelSystemOptions = CarOptions.fuelSystemsFor(fuelType)
                    val fuelSystemOptions = remember(variantsForBadge, fuelType) {
                        val matched = CarSpecsRepository.distinctValues(variantsForBadge) { it.mappedFuelSystem }
                            .filter { it in baseFuelSystemOptions }
                        matched.ifEmpty { baseFuelSystemOptions }
                    }

                    ExposedDropdownMenuBox(
                        expanded = fuelSystemExpanded,
                        onExpandedChange = { fuelSystemExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = getFuelSystemLabel(context, fuelSystem),
                            onValueChange = { },
                            readOnly = true,
                            label = { Text(if (fuelType == "Diesel") stringResource(R.string.car_fuel_system_label) else stringResource(R.string.car_injection_system_label)) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                                .onGloballyPositioned { fuelSystemWidth = with(density) { it.size.width.toDp() } },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (fuelSystem.isNotEmpty()) {
                                        IconButton(onClick = { fuelSystem = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = fuelSystemExpanded)
                                }
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        if (fuelSystemExpanded) {
                            Popup(
                                onDismissRequest = { fuelSystemExpanded = false },
                                popupPositionProvider = DropdownPositionProvider(),
                                properties = PopupProperties(focusable = false, clippingEnabled = false)
                            ) {
                                Surface(
                                    modifier = Modifier.width(fuelSystemWidth).heightIn(max = 300.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    tonalElevation = 3.dp,
                                    shadowElevation = 3.dp
                                ) {
                                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                        fuelSystemOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(getFuelSystemLabel(context, option)) },
                                                onClick = {
                                                    fuelSystem = option
                                                    fuelSystemExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }


                // Aspiration
                ExposedDropdownMenuBox(
                    expanded = aspirationExpanded,
                    onExpandedChange = { aspirationExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getAspirationLabel(context, aspiration),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_aspiration_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { aspirationWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (aspiration.isNotEmpty()) {
                                    IconButton(onClick = { aspiration = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = aspirationExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (aspirationExpanded) {
                        Popup(
                            onDismissRequest = { aspirationExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(aspirationWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    aspirationCatalogOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getAspirationLabel(context, option)) },
                                            onClick = {
                                                aspiration = option
                                                aspirationExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                // Power & Torque
                Text(
                    text = stringResource(R.string.car_engine_section_output),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ExposedDropdownMenuBox(
                        expanded = powerExpanded && powerCatalogOptions.size > 1,
                        onExpandedChange = { powerExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = power,
                            onValueChange = { if (it.all { char -> char.isDigit() }) power = it },
                            label = { Text(stringResource(R.string.car_power_label)) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                                .onGloballyPositioned { powerWidth = with(density) { it.size.width.toDp() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (power.isNotEmpty()) {
                                        IconButton(onClick = { power = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                    if (powerCatalogOptions.size > 1) {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = powerExpanded)
                                    }
                                }
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        if (powerExpanded && powerCatalogOptions.size > 1) {
                            Popup(
                                onDismissRequest = { powerExpanded = false },
                                popupPositionProvider = DropdownPositionProvider(),
                                properties = PopupProperties(focusable = false, clippingEnabled = false)
                            ) {
                                Surface(
                                    modifier = Modifier.width(powerWidth).heightIn(max = 300.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    tonalElevation = 3.dp,
                                    shadowElevation = 3.dp
                                ) {
                                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                        val pUnitLabel = getPowerUnitLabel(context, powerUnit)
                                        powerCatalogOptions.forEach { pVal ->
                                            DropdownMenuItem(
                                                text = { Text("$pVal $pUnitLabel") },
                                                onClick = {
                                                    power = pVal
                                                    powerExpanded = false
                                                    cascadeNarrowSpecs(pVal, engineSize, fuelType, gearboxType, gears, drivetrain, emissionStandard)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = powerUnitExpanded,
                        onExpandedChange = { powerUnitExpanded = it },
                        modifier = Modifier.width(115.dp)
                    ) {
                        OutlinedTextField(
                            value = getPowerUnitLabel(context, powerUnit),
                            onValueChange = { },
                            readOnly = true,
                            label = { Text(stringResource(R.string.common_unit)) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                                .onGloballyPositioned { powerUnitWidth = with(density) { it.size.width.toDp() } },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = powerUnitExpanded)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        if (powerUnitExpanded) {
                            Popup(
                                onDismissRequest = { powerUnitExpanded = false },
                                popupPositionProvider = DropdownPositionProvider(),
                                properties = PopupProperties(focusable = false, clippingEnabled = false)
                            ) {
                                Surface(
                                    modifier = Modifier.width(powerUnitWidth).heightIn(max = 300.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    tonalElevation = 3.dp,
                                    shadowElevation = 3.dp
                                ) {
                                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                        powerUnits.forEach { unit ->
                                            DropdownMenuItem(
                                                text = { Text(getPowerUnitLabel(context, unit)) },
                                                onClick = {
                                                    powerUnit = unit
                                                    powerUnitExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }


                OutlinedTextField(
                    value = torque,
                    onValueChange = { if (it.all { char -> char.isDigit() }) torque = it },
                    label = { Text(stringResource(R.string.car_torque_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("Nm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (torque.isNotEmpty()) {
                        {
                            IconButton(onClick = { torque = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )


                // Engine Code
                Text(
                    text = stringResource(R.string.car_engine_section_layout),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = engineCode,
                    onValueChange = { engineCode = it.uppercase() },
                    label = { Text(stringResource(R.string.car_engine_code_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = if (engineCode.isNotEmpty()) {
                        {
                            IconButton(onClick = { engineCode = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )


                // Engine Position (Poziție)
                ExposedDropdownMenuBox(
                    expanded = enginePositionExpanded,
                    onExpandedChange = { enginePositionExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = CarTranslations.getEnginePositionLabel(context, enginePosition),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_engine_position_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { enginePositionWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (enginePosition.isNotEmpty()) {
                                    IconButton(onClick = { enginePosition = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = enginePositionExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (enginePositionExpanded) {
                        Popup(
                            onDismissRequest = { enginePositionExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(enginePositionWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    enginePositions.forEach { position ->
                                        DropdownMenuItem(
                                            text = { Text(CarTranslations.getEnginePositionLabel(context, position)) },
                                            onClick = {
                                                enginePosition = position
                                                enginePositionExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Engine Layout (Dispunere)
                ExposedDropdownMenuBox(
                    expanded = engineLayoutExpanded,
                    onExpandedChange = { engineLayoutExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getEngineLayoutLabel(context, engineLayout),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_engine_layout_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { engineLayoutWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (engineLayout.isNotEmpty()) {
                                    IconButton(onClick = { engineLayout = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = engineLayoutExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (engineLayoutExpanded) {
                        Popup(
                            onDismissRequest = { engineLayoutExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(engineLayoutWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    engineLayouts.forEach { layout ->
                                        DropdownMenuItem(
                                            text = { Text(getEngineLayoutLabel(context, layout)) },
                                            onClick = {
                                                engineLayout = layout
                                                engineLayoutExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }


                Text(
                    text = stringResource(R.string.car_engine_section_cylinders),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                LaunchedEffect(numberOfCylinders, valvesPerCylinder) {
                    val cyl = numberOfCylinders.toIntOrNull() ?: 0
                    val vpc = valvesPerCylinder.toIntOrNull() ?: 0
                    if (cyl > 0 && vpc > 0) {
                        totalValvesInput = (cyl * vpc).toString()
                    }
                }
                OutlinedTextField(
                    value = numberOfCylinders,
                    onValueChange = { input ->
                        if (input.all { char -> char.isDigit() }) {
                            numberOfCylinders = input
                            val cyl = input.toIntOrNull() ?: 0
                            val vpc = valvesPerCylinder.toIntOrNull() ?: 0
                            val tot = totalValvesInput.toIntOrNull() ?: 0
                            if (cyl > 0 && vpc > 0) {
                                totalValvesInput = (cyl * vpc).toString()
                            } else if (cyl > 0 && tot > 0 && tot % cyl == 0) {
                                valvesPerCylinder = (tot / cyl).toString()
                            }
                        }
                    },
                    label = { Text(stringResource(R.string.car_cylinders_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (numberOfCylinders.isNotEmpty()) {
                        {
                            IconButton(onClick = { numberOfCylinders = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = valvesPerCylinder,
                    onValueChange = { input ->
                        if (input.all { char -> char.isDigit() }) {
                            valvesPerCylinder = input
                            val cyl = numberOfCylinders.toIntOrNull() ?: 0
                            val vpc = input.toIntOrNull() ?: 0
                            val tot = totalValvesInput.toIntOrNull() ?: 0
                            if (cyl > 0 && vpc > 0) {
                                totalValvesInput = (cyl * vpc).toString()
                            } else if (vpc > 0 && tot > 0 && tot % vpc == 0) {
                                numberOfCylinders = (tot / vpc).toString()
                            }
                        }
                    },
                    label = { Text(stringResource(R.string.car_valves_per_cyl_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (valvesPerCylinder.isNotEmpty()) {
                        {
                            IconButton(onClick = { valvesPerCylinder = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = totalValvesInput,
                    onValueChange = { input ->
                        if (input.all { char -> char.isDigit() }) {
                            totalValvesInput = input
                            val tot = input.toIntOrNull() ?: 0
                            val cyl = numberOfCylinders.toIntOrNull() ?: 0
                            val vpc = valvesPerCylinder.toIntOrNull() ?: 0
                            if (tot > 0 && cyl > 0 && tot % cyl == 0) {
                                valvesPerCylinder = (tot / cyl).toString()
                            } else if (tot > 0 && vpc > 0 && tot % vpc == 0) {
                                numberOfCylinders = (tot / vpc).toString()
                            }
                        }
                    },
                    label = { Text(stringResource(R.string.car_valves_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (totalValvesInput.isNotEmpty()) {
                        {
                            IconButton(onClick = { totalValvesInput = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                ExposedDropdownMenuBox(
                    expanded = valvetrainExpanded,
                    onExpandedChange = { valvetrainExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = valvetrain,
                        onValueChange = { valvetrain = it },
                        label = { Text(stringResource(R.string.car_valvetrain_label)) },
                        trailingIcon = {
                            if (valvetrain.isNotEmpty()) {
                                IconButton(onClick = { valvetrain = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            } else {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = valvetrainExpanded)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = valvetrainExpanded,
                        onDismissRequest = { valvetrainExpanded = false }
                    ) {
                        valvetrainCatalogOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    valvetrain = option
                                    valvetrainExpanded = false
                                }
                            )
                        }
                    }
                }


                // Cylinder Configuration
                ExposedDropdownMenuBox(
                    expanded = cylinderLayoutExpanded,
                    onExpandedChange = { cylinderLayoutExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getCylinderLayoutLabel(context, cylinderLayout),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_cylinder_layout_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { cylinderLayoutWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (cylinderLayout.isNotEmpty()) {
                                    IconButton(onClick = { cylinderLayout = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = cylinderLayoutExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (cylinderLayoutExpanded) {
                        Popup(
                            onDismissRequest = { cylinderLayoutExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(cylinderLayoutWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    cylinderLayoutCatalogOptions.forEach { layout ->
                                        DropdownMenuItem(
                                            text = { Text(getCylinderLayoutLabel(context, layout)) },
                                            onClick = {
                                                cylinderLayout = layout
                                                cylinderLayoutExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }

            }
            if (page == 3) {
                Text(
                    text = stringResource(R.string.car_section_performance),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = acceleration0to100,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) acceleration0to100 = it },
                    label = { Text(stringResource(R.string.car_acceleration_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("sec") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = if (acceleration0to100.isNotEmpty()) {
                        {
                            IconButton(onClick = { acceleration0to100 = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = topSpeed,
                    onValueChange = { if (it.all { char -> char.isDigit() }) topSpeed = it },
                    label = { Text(stringResource(R.string.car_top_speed_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text(if (usesMiles) "mph" else "km/h") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (topSpeed.isNotEmpty()) {
                        {
                            IconButton(onClick = { topSpeed = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
            }
            if (page == 2) {
                Text(
                    text = stringResource(R.string.car_tab_emissions),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = emissionStandardExpanded,
                    onExpandedChange = { emissionStandardExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getEmissionStandardLabel(context, emissionStandard),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_emission_standard_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { emissionStandardWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (emissionStandard.isNotEmpty()) {
                                    IconButton(onClick = { emissionStandard = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = emissionStandardExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (emissionStandardExpanded) {
                        Popup(
                            onDismissRequest = { emissionStandardExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(emissionStandardWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    emissionCatalogOptions.forEach { standard ->
                                        DropdownMenuItem(
                                            text = { Text(getEmissionStandardLabel(context, standard)) },
                                            onClick = {
                                                emissionStandard = standard
                                                emissionStandardExpanded = false
                                                cascadeNarrowSpecs(power, engineSize, fuelType, gearboxType, gears, drivetrain, standard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = co2Emissions,
                    onValueChange = { if (it.all { char -> char.isDigit() }) co2Emissions = it },
                    label = { Text(stringResource(R.string.car_co2_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("g/km") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (co2Emissions.isNotEmpty()) {
                        {
                            IconButton(onClick = { co2Emissions = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                if (fuelType == "Petrol" || fuelType == "LPG") {
                    val isGpf = particulateFilter.equals("GPF", ignoreCase = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { particulateFilter = if (isGpf) "None" else "GPF" }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isGpf,
                                onCheckedChange = { checked ->
                                    particulateFilter = if (checked) "GPF" else "None"
                                }
                            )
                            Text(
                                text = "GPF",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                if (fuelType == "Diesel") {
                    val isDpf = particulateFilter.equals("DPF", ignoreCase = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { particulateFilter = if (isDpf) "None" else "DPF" }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDpf,
                                onCheckedChange = { checked ->
                                    particulateFilter = if (checked) "DPF" else "None"
                                }
                            )
                            Text(
                                text = "DPF",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { adBlue = !adBlue }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = adBlue,
                                onCheckedChange = { adBlue = it }
                            )
                            Text(
                                text = stringResource(R.string.car_adblue_label),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }


                // Consumption Section
                Text(
                    text = stringResource(R.string.car_section_consumption),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fuelConsumptionUrban,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) fuelConsumptionUrban = it },
                    label = { Text(stringResource(R.string.car_consumption_urban_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text(consumptionUnit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = if (fuelConsumptionUrban.isNotEmpty()) {
                        {
                            IconButton(onClick = { fuelConsumptionUrban = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                OutlinedTextField(
                    value = fuelConsumptionExtraUrban,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) fuelConsumptionExtraUrban = it },
                    label = { Text(stringResource(R.string.car_consumption_extra_urban_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text(consumptionUnit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = if (fuelConsumptionExtraUrban.isNotEmpty()) {
                        {
                            IconButton(onClick = { fuelConsumptionExtraUrban = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                OutlinedTextField(
                    value = fuelConsumptionCombined,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) fuelConsumptionCombined = it },
                    label = { Text(stringResource(R.string.car_consumption_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text(consumptionUnit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = if (fuelConsumptionCombined.isNotEmpty()) {
                        {
                            IconButton(onClick = { fuelConsumptionCombined = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
            }
            if (page == 3) {
                Text(
                    text = stringResource(R.string.car_section_drivetrain),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = gearboxTypeExpanded,
                    onExpandedChange = { gearboxTypeExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getGearboxTypeLabel(context, gearboxType),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_gearbox_type_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { gearboxTypeWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (gearboxType.isNotEmpty()) {
                                    IconButton(onClick = { gearboxType = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = gearboxTypeExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (gearboxTypeExpanded) {
                        Popup(
                            onDismissRequest = { gearboxTypeExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(gearboxTypeWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    gearboxCatalogOptions.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(getGearboxTypeLabel(context, type)) },
                                            onClick = {
                                                gearboxType = type
                                                gearboxTypeExpanded = false
                                                cascadeNarrowSpecs(power, engineSize, fuelType, type, gears, drivetrain, emissionStandard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = gearsExpanded && gearsCatalogOptions.size > 1,
                    onExpandedChange = { gearsExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = gears,
                        onValueChange = { gears = it },
                        label = { Text(stringResource(R.string.car_gears_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                            .onGloballyPositioned { gearsWidth = with(density) { it.size.width.toDp() } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (gears.isNotEmpty()) {
                                    IconButton(onClick = { gears = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                if (gearsCatalogOptions.size > 1) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = gearsExpanded)
                                }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (gearsExpanded && gearsCatalogOptions.size > 1) {
                        Popup(
                            onDismissRequest = { gearsExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(gearsWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    gearsCatalogOptions.forEach { g ->
                                        DropdownMenuItem(
                                            text = { Text(g) },
                                            onClick = {
                                                gears = g
                                                gearsExpanded = false
                                                cascadeNarrowSpecs(power, engineSize, fuelType, gearboxType, g, drivetrain, emissionStandard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                // Drivetrain
                ExposedDropdownMenuBox(
                    expanded = drivetrainExpanded,
                    onExpandedChange = { drivetrainExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getDrivetrainLabel(context, drivetrain),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_drivetrain_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { drivetrainWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (drivetrain.isNotEmpty()) {
                                    IconButton(onClick = { drivetrain = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = drivetrainExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (drivetrainExpanded) {
                        Popup(
                            onDismissRequest = { drivetrainExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(drivetrainWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    drivetrainCatalogOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getDrivetrainLabel(context, option)) },
                                            onClick = {
                                                drivetrain = option
                                                drivetrainExpanded = false
                                                cascadeNarrowSpecs(power, engineSize, fuelType, gearboxType, gears, option, emissionStandard)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
            }
            if (page == 5) {
                Text(
                    text = stringResource(R.string.car_section_suspensions),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = frontSuspensionExpanded,
                    onExpandedChange = { frontSuspensionExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getSuspensionLabel(context, frontSuspension),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_front_suspension_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { frontSuspensionWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (frontSuspension.isNotEmpty()) {
                                    IconButton(onClick = { frontSuspension = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = frontSuspensionExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (frontSuspensionExpanded) {
                        Popup(
                            onDismissRequest = { frontSuspensionExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(frontSuspensionWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    frontSuspensionOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getSuspensionLabel(context, option)) },
                                            onClick = {
                                                frontSuspension = option
                                                frontSuspensionExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = rearSuspensionExpanded,
                    onExpandedChange = { rearSuspensionExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getSuspensionLabel(context, rearSuspension),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_rear_suspension_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { rearSuspensionWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (rearSuspension.isNotEmpty()) {
                                    IconButton(onClick = { rearSuspension = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = rearSuspensionExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (rearSuspensionExpanded) {
                        Popup(
                            onDismissRequest = { rearSuspensionExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(rearSuspensionWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    rearSuspensionOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getSuspensionLabel(context, option)) },
                                            onClick = {
                                                rearSuspension = option
                                                rearSuspensionExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                Text(
                    text = stringResource(R.string.car_section_brakes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = frontBrakesExpanded,
                    onExpandedChange = { frontBrakesExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getBrakesLabel(context, frontBrakes),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_front_brakes_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { frontBrakesWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (frontBrakes.isNotEmpty()) {
                                    IconButton(onClick = { frontBrakes = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = frontBrakesExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (frontBrakesExpanded) {
                        Popup(
                            onDismissRequest = { frontBrakesExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(frontBrakesWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    brakeOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getBrakesLabel(context, option)) },
                                            onClick = {
                                                frontBrakes = option
                                                frontBrakesExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = rearBrakesExpanded,
                    onExpandedChange = { rearBrakesExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = getBrakesLabel(context, rearBrakes),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(stringResource(R.string.car_rear_brakes_label)) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                            .onGloballyPositioned { rearBrakesWidth = with(density) { it.size.width.toDp() } },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (rearBrakes.isNotEmpty()) {
                                    IconButton(onClick = { rearBrakes = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = rearBrakesExpanded)
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    if (rearBrakesExpanded) {
                        Popup(
                            onDismissRequest = { rearBrakesExpanded = false },
                            popupPositionProvider = DropdownPositionProvider(),
                            properties = PopupProperties(focusable = false, clippingEnabled = false)
                        ) {
                            Surface(
                                modifier = Modifier.width(rearBrakesWidth).heightIn(max = 300.dp),
                                shape = RoundedCornerShape(4.dp),
                                tonalElevation = 3.dp,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    brakeOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(getBrakesLabel(context, option)) },
                                            onClick = {
                                                rearBrakes = option
                                                rearBrakesExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }


            // --- 6. CHASSIS & TIRES ---
            if (page == 5) {
                Text(
                    text = stringResource(R.string.car_tire_size_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                tireRows.forEachIndexed { index, (rowW, rowR, rowD) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = rowW,
                            onValueChange = { value ->
                                if (value.all { char -> char.isDigit() }) {
                                    val updated = tireRows.toMutableList()
                                    updated[index] = updated[index].copy(first = value)
                                    tireRows = updated
                                    if (index == 0) tireWidth = value
                                }
                            },
                            label = {
                                Text(
                                    stringResource(R.string.car_tire_width_short),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            suffix = { Text("mm") }
                        )
                        OutlinedTextField(
                            value = rowR,
                            onValueChange = { value ->
                                if (value.all { char -> char.isDigit() }) {
                                    val updated = tireRows.toMutableList()
                                    updated[index] = updated[index].copy(second = value)
                                    tireRows = updated
                                    if (index == 0) tireAspectRatio = value
                                }
                            },
                            label = {
                                Text(
                                    stringResource(R.string.car_tire_ratio_short),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            suffix = { Text("%") }
                        )
                        OutlinedTextField(
                            value = rowD,
                            onValueChange = { value ->
                                if (value.all { char -> char.isDigit() }) {
                                    val updated = tireRows.toMutableList()
                                    updated[index] = updated[index].copy(third = value)
                                    tireRows = updated
                                    if (index == 0) tireDiameter = value
                                }
                            },
                            label = {
                                Text(
                                    stringResource(R.string.car_tire_diameter_short),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.weight(0.9f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            prefix = { Text("R") }
                        )
                        if (tireRows.size > 1) {
                            IconButton(
                                onClick = {
                                    val updated = tireRows.toMutableList()
                                    updated.removeAt(index)
                                    tireRows = updated
                                    tireWidth = updated.firstOrNull()?.first.orEmpty()
                                    tireAspectRatio = updated.firstOrNull()?.second.orEmpty()
                                    tireDiameter = updated.firstOrNull()?.third.orEmpty()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Remove tire size",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                FilledTonalButton(
                    onClick = { tireRows = tireRows + Triple("", "", "") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.car_add_tire_size))
                }
            }
            if (page == 4) {
                Text(
                    text = stringResource(R.string.car_section_exterior),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = length,
                    onValueChange = { if (it.all { char -> char.isDigit() }) length = it },
                    label = { Text(stringResource(R.string.car_length_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text("mm") },
                    trailingIcon = if (length.isNotEmpty()) {
                        {
                            IconButton(onClick = { length = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = width,
                    onValueChange = { if (it.all { char -> char.isDigit() }) width = it },
                    label = { Text(stringResource(R.string.car_width_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text("mm") },
                    trailingIcon = if (width.isNotEmpty()) {
                        {
                            IconButton(onClick = { width = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )


                OutlinedTextField(
                    value = height,
                    onValueChange = { if (it.all { char -> char.isDigit() }) height = it },
                    label = { Text(stringResource(R.string.car_height_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text("mm") },
                    trailingIcon = if (height.isNotEmpty()) {
                        {
                            IconButton(onClick = { height = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = wheelbase,
                    onValueChange = { if (it.all { char -> char.isDigit() }) wheelbase = it },
                    label = { Text(stringResource(R.string.car_wheelbase_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text("mm") },
                    trailingIcon = if (wheelbase.isNotEmpty()) {
                        {
                            IconButton(onClick = { wheelbase = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )


                Text(
                    text = stringResource(R.string.car_section_interior),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = numberOfSeats,
                    onValueChange = { if (it.all { char -> char.isDigit() }) numberOfSeats = it },
                    label = { Text(stringResource(R.string.car_seats_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (numberOfSeats.isNotEmpty()) {
                        {
                            IconButton(onClick = { numberOfSeats = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = numberOfDoors,
                    onValueChange = { if (it.all { char -> char.isDigit() }) numberOfDoors = it },
                    label = { Text(stringResource(R.string.car_doors_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (numberOfDoors.isNotEmpty()) {
                        {
                            IconButton(onClick = { numberOfDoors = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                Text(
                    text = stringResource(R.string.car_section_capacity),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { if (it.all { char -> char.isDigit() }) weight = it },
                    label = { Text(stringResource(R.string.car_weight_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (weight.isNotEmpty()) {
                        {
                            IconButton(onClick = { weight = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                OutlinedTextField(
                    value = bootSpace,
                    onValueChange = { if (it.all { char -> char.isDigit() }) bootSpace = it },
                    label = { Text(stringResource(R.string.car_boot_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("L") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (bootSpace.isNotEmpty()) {
                        {
                            IconButton(onClick = { bootSpace = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )
                if (fuelType != "Electric") {
                    OutlinedTextField(
                        value = fuelTankCapacity,
                        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) fuelTankCapacity = it },
                        label = { Text(stringResource(R.string.car_fuel_tank_capacity_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        suffix = { Text("L") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        trailingIcon = if (fuelTankCapacity.isNotEmpty()) {
                            {
                                IconButton(onClick = { fuelTankCapacity = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        } else null
                    )
                }

                if (fuelType == "Hybrid" || fuelType == "Electric") {
                    OutlinedTextField(
                        value = batteryCapacity,
                        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) batteryCapacity = it },
                        label = { Text(stringResource(R.string.car_battery_capacity_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        suffix = { Text("kWh") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        trailingIcon = if (batteryCapacity.isNotEmpty()) {
                            {
                                IconButton(onClick = { batteryCapacity = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        } else null
                    )
                }
            }


            // --- 7. SAFETY ---
            if (page == 6) {
                Text(
                    text = stringResource(R.string.car_section_safety_overview),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                // Airbags stays at top of this section as numeric
                OutlinedTextField(
                    value = airbags,
                    onValueChange = { if (it.all { char -> char.isDigit() }) airbags = it },
                    label = { Text(stringResource(R.string.car_airbags_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (airbags.isNotEmpty()) {
                        {
                            IconButton(onClick = { airbags = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                OutlinedTextField(
                    value = euroNcapStars,
                    onValueChange = { if (it.isEmpty() || (it.length == 1 && it in "1".."5")) euroNcapStars = it },
                    label = { Text(stringResource(R.string.car_euroncap_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("/ 5 ★") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = if (euroNcapStars.isNotEmpty()) {
                        {
                            IconButton(onClick = { euroNcapStars = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.car_section_safety_systems),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                SafetyGrid(safetyEquipment, selectedSafetySystems, onToggleSafety)
            }

            Spacer(Modifier.height(24.dp))
                }
            }

        }
    }
}

@Composable
fun ScannedCarDataConfirmationDialog(
    data: ScannedCarData,
    existingData: Map<String, String>,
    usesMiles: Boolean,
    consumptionUnit: String,
    onDismiss: () -> Unit,
    onConfirm: (ScannedCarData) -> Unit
) {
    val context = LocalContext.current
    // We create a map of keys to values and labels for easy display, 
    // but ONLY for fields that are empty in the form.
    val fields = remember(data, existingData, usesMiles, consumptionUnit) {
        val list = mutableListOf<Triple<String, String, String>>() // Label, Value, Key
        
        fun shouldAdd(key: String) = existingData[key].isNullOrBlank()

        if (shouldAdd("make")) data.make?.let { list.add(Triple(context.getString(R.string.car_make_label), it, "make")) }
        if (shouldAdd("model")) data.model?.let { list.add(Triple(context.getString(R.string.car_model_label), it, "model")) }
        if (shouldAdd("vin")) data.vin?.let { list.add(Triple(context.getString(R.string.car_vin_label), it, "vin")) }
        if (shouldAdd("engineVariant")) data.engineVariant?.let { list.add(Triple(context.getString(R.string.car_engine_variant_label), it, "engineVariant")) }
        if (shouldAdd("year")) data.year?.let { list.add(Triple(context.getString(R.string.car_year_label), it.roundToInt().toString(), "year")) }
        if (shouldAdd("fuelType")) data.fuelType?.let { list.add(Triple(context.getString(R.string.car_fuel_type_label), getFuelTypeLabel(context, it), "fuelType")) }
        if (shouldAdd("engineSize")) data.engineSize?.let { list.add(Triple(context.getString(R.string.car_engine_size_label), "${it.roundToInt()} ${if (context.resources.configuration.locales[0].language == "ro") "cmc" else "cc"}", "engineSize")) }
        if (shouldAdd("power")) data.power?.let { list.add(Triple(context.getString(R.string.car_power_label), "${it.roundToInt()} ${data.powerUnit ?: "hp"}", "power")) }
        if (shouldAdd("torque")) data.torque?.let { list.add(Triple(context.getString(R.string.car_torque_label), "${it.roundToInt()} Nm", "torque")) }
        if (shouldAdd("color")) data.color?.let { list.add(Triple(context.getString(R.string.car_color_label), CarTranslations.getColorLabel(context, it), "color")) }
        if (shouldAdd("registrationPlate")) data.registrationPlate?.let { list.add(Triple(context.getString(R.string.car_license_plate_label), it, "registrationPlate")) }
        if (shouldAdd("numberOfSeats")) data.numberOfSeats?.let { list.add(Triple(context.getString(R.string.car_seats_label), it.roundToInt().toString(), "numberOfSeats")) }
        if (shouldAdd("numberOfDoors")) data.numberOfDoors?.let { list.add(Triple(context.getString(R.string.car_doors_label), it.roundToInt().toString(), "numberOfDoors")) }
        if (shouldAdd("weight")) data.weight?.let { list.add(Triple(context.getString(R.string.car_weight_label), "${it.roundToInt()} kg", "weight")) }
        if (shouldAdd("engineCode")) data.engineCode?.let { list.add(Triple(context.getString(R.string.car_engine_code_label), it, "engineCode")) }
        if (shouldAdd("emissionStandard")) data.emissionStandard?.let { list.add(Triple(context.getString(R.string.car_emission_standard_label), getEmissionStandardLabel(context, it), "emissionStandard")) }
        if (shouldAdd("gearboxType")) data.gearboxType?.let { list.add(Triple(context.getString(R.string.car_gearbox_type_label), getGearboxTypeLabel(context, it), "gearboxType")) }
        if (shouldAdd("drivetrain")) data.drivetrain?.let { list.add(Triple(context.getString(R.string.car_drivetrain_label), getDrivetrainLabel(context, it), "drivetrain")) }
        if (shouldAdd("engineLayout")) data.engineLayout?.let { list.add(Triple(context.getString(R.string.car_engine_layout_label), getEngineLayoutLabel(context, it), "engineLayout")) }
        if (shouldAdd("cylinderLayout")) data.cylinderLayout?.let { list.add(Triple(context.getString(R.string.car_cylinder_layout_label), getCylinderLayoutLabel(context, it), "cylinderLayout")) }
        if (shouldAdd("fuelTankCapacity")) data.fuelTankCapacity?.let { list.add(Triple(context.getString(R.string.car_fuel_tank_capacity_label), "$it L", "fuelTankCapacity")) }
        if (shouldAdd("topSpeed")) data.topSpeed?.let { 
            val displaySpeed = CarFormatters.fromCanonicalSpeed(it, usesMiles)
            list.add(Triple(context.getString(R.string.car_top_speed_label), "${displaySpeed.roundToInt()} ${if (usesMiles) "mph" else "km/h"}", "topSpeed")) 
        }
        if (shouldAdd("acceleration0to100")) data.acceleration0to100?.let { list.add(Triple(context.getString(R.string.car_acceleration_label), "$it sec", "acceleration0to100")) }
        if (shouldAdd("fuelConsumptionCombined")) data.fuelConsumptionCombined?.let { 
            val displayCons = CarFormatters.fromCanonicalConsumption(it, usesMiles)
            list.add(Triple(context.getString(R.string.car_consumption_label), String.format(java.util.Locale.US, "%.2f %s", displayCons, consumptionUnit), "fuelConsumptionCombined")) 
        }
        if (shouldAdd("co2Emissions")) data.co2Emissions?.let { list.add(Triple(context.getString(R.string.car_co2_label), "${it.roundToInt()} g/km", "co2Emissions")) }
        if (shouldAdd("hasAbs")) data.hasAbs?.let { list.add(Triple(context.getString(R.string.car_abs_label), if (it) context.getString(R.string.status_ok) else context.getString(R.string.common_none), "hasAbs")) }
        if (shouldAdd("hasEsp")) data.hasEsp?.let { list.add(Triple(context.getString(R.string.car_esp_label), if (it) context.getString(R.string.status_ok) else context.getString(R.string.common_none), "hasEsp")) }
        if (shouldAdd("airbags")) data.airbags?.let { list.add(Triple(context.getString(R.string.car_airbags_label), it.roundToInt().toString(), "airbags")) }
        list
    }

    if (fields.isEmpty()) {
        LaunchedEffect(Unit) {
            onConfirm(data)
        }
        return
    }

    var selectedKeys by remember { mutableStateOf(fields.asSequence().map { it.third }.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.car_confirm_scanned_data)) },
        text = {
            Column {
                Text(
                    stringResource(R.string.car_scanned_data_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(fields) { (label, value, key) ->
                        val isSelected = key in selectedKeys
                        Surface(
                            onClick = {
                                selectedKeys = if (isSelected) selectedKeys - key else selectedKeys + key
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = label, style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Filter original data based on selected keys
                    val resolvedEngineVariant = if ("engineVariant" in selectedKeys) data.engineVariant else null
                    val confirmedData = ScannedCarData(
                        make = if ("make" in selectedKeys) data.make else null,
                        model = if ("model" in selectedKeys) data.model else null,
                        vin = if ("vin" in selectedKeys) data.vin else null,
                        engineVariant = resolvedEngineVariant,
                        year = if ("year" in selectedKeys) data.year else null,
                        fuelType = if ("fuelType" in selectedKeys) data.fuelType else null,
                        engineSize = if (!resolvedEngineVariant.isNullOrBlank() && "engineSize" in selectedKeys) data.engineSize else null,
                        power = if ("power" in selectedKeys) data.power else null,
                        powerUnit = data.powerUnit,
                        torque = if ("torque" in selectedKeys) data.torque else null,
                        color = if ("color" in selectedKeys) data.color else null,
                        registrationPlate = if ("registrationPlate" in selectedKeys) data.registrationPlate else null,
                        numberOfSeats = if ("numberOfSeats" in selectedKeys) data.numberOfSeats else null,
                        numberOfDoors = if ("numberOfDoors" in selectedKeys) data.numberOfDoors else null,
                        weight = if ("weight" in selectedKeys) data.weight else null,
                        engineCode = if ("engineCode" in selectedKeys) data.engineCode else null,
                        emissionStandard = if ("emissionStandard" in selectedKeys) data.emissionStandard else null,
                        gearboxType = if ("gearboxType" in selectedKeys) data.gearboxType else null,
                        drivetrain = if ("drivetrain" in selectedKeys) data.drivetrain else null,
                        engineLayout = if ("engineLayout" in selectedKeys) data.engineLayout else null,
                        cylinderLayout = if ("cylinderLayout" in selectedKeys) data.cylinderLayout else null,
                        fuelTankCapacity = if ("fuelTankCapacity" in selectedKeys) data.fuelTankCapacity else null,
                        topSpeed = if ("topSpeed" in selectedKeys) data.topSpeed else null,
                        acceleration0to100 = if ("acceleration0to100" in selectedKeys) data.acceleration0to100 else null,
                        fuelConsumptionCombined = if ("fuelConsumptionCombined" in selectedKeys) data.fuelConsumptionCombined else null,
                        co2Emissions = if ("co2Emissions" in selectedKeys) data.co2Emissions else null,
                        hasAbs = if ("hasAbs" in selectedKeys) data.hasAbs else null,
                        hasEsp = if ("hasEsp" in selectedKeys) data.hasEsp else null,
                        airbags = if ("airbags" in selectedKeys) data.airbags else null,
                        mileage = if ("mileage" in selectedKeys) data.mileage else null
                    )
                    onConfirm(confirmedData)
                },
                enabled = selectedKeys.isNotEmpty()
            ) {
                Text(stringResource(R.string.common_apply_selected, selectedKeys.size))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

private fun getFuelTypeLabel(context: android.content.Context, type: String): String = CarTranslations.getFuelTypeLabel(context, type)
private fun getGearboxTypeLabel(context: android.content.Context, type: String): String = CarTranslations.getGearboxTypeLabel(context, type)
private fun getEngineLayoutLabel(context: android.content.Context, layout: String): String = CarTranslations.getEngineLayoutLabel(context, layout)
private fun getCylinderLayoutLabel(context: android.content.Context, layout: String): String = CarTranslations.getCylinderLayoutLabel(context, layout)
private fun getAspirationLabel(context: android.content.Context, option: String): String = CarTranslations.getAspirationLabel(context, option)
private fun getFuelSystemLabel(context: android.content.Context, option: String): String = CarTranslations.getFuelSystemLabel(context, option)
private fun getSuspensionLabel(context: android.content.Context, option: String): String = CarTranslations.getSuspensionLabel(context, option)
private fun getBrakesLabel(context: android.content.Context, option: String): String = CarTranslations.getBrakesLabel(context, option)
private fun getDrivetrainLabel(context: android.content.Context, option: String): String = CarTranslations.getDrivetrainLabel(context, option)
private fun getEmissionStandardLabel(context: android.content.Context, standard: String): String = CarTranslations.getEmissionStandardLabel(context, standard)
private fun getPowerUnitLabel(context: android.content.Context, unit: String): String = CarTranslations.getPowerUnitLabel(context, unit)
private fun getVehicleTypeLabel(context: android.content.Context, type: String): String = CarTranslations.getVehicleTypeLabel(context, type)

@Composable
private fun CollapsibleSection(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) stringResource(R.string.common_collapse) else stringResource(R.string.common_expand),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (isExpanded) {
                Spacer(Modifier.height(16.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun SafetyGrid(
    equipmentList: List<Pair<String, Int>>,
    selectedEquipments: Set<String>,
    onToggle: (String) -> Unit
) {
    equipmentList.chunked(2).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            rowItems.forEach { (id, labelRes) ->
                val isSelected = id in selectedEquipments
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onToggle(id) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggle(id) }
                    )
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            if (rowItems.size < 2) {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}




