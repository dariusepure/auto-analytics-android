package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context
import org.json.JSONObject
import java.text.Normalizer
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

typealias CarEngines = CarSpecsRepository

data class GenerationSafety(
    val airbags: List<Int> = emptyList(),
    val euroNcapStars: Int? = null,
    val equipmentIds: List<String> = emptyList(),
) {
    companion object {
        fun parse(safetyObj: JSONObject?): GenerationSafety {
            if (safetyObj == null) return GenerationSafety()
            val airbagsArr = safetyObj.optJSONArray("airbags")
            val airbagsList = if (airbagsArr != null) {
                List(airbagsArr.length()) { idx -> airbagsArr.optInt(idx, 0) }
                    .filter { it > 0 }
                    .distinct()
                    .sorted()
            } else emptyList()

            val stars = if (!safetyObj.isNull("euroncapStars")) {
                safetyObj.optInt("euroncapStars", 0).takeIf { it in 1..5 }
            } else null

            val eq = mutableListOf<String>()
            if (!safetyObj.isNull("abs") && safetyObj.optBoolean("abs", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.ABS)
            }
            if (!safetyObj.isNull("esp") && safetyObj.optBoolean("esp", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.ESP)
            }
            if (!safetyObj.isNull("tractionControl") && safetyObj.optBoolean("tractionControl", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.ASR)
            }
            if (!safetyObj.isNull("tpms") && safetyObj.optBoolean("tpms", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.TPMS)
            }
            if (!safetyObj.isNull("isofix") && safetyObj.optBoolean("isofix", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.ISOFIX)
            }
            if (!safetyObj.isNull("laneAssist") && safetyObj.optBoolean("laneAssist", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.LANE_ASSIST)
            }
            if (!safetyObj.isNull("aeb") && safetyObj.optBoolean("aeb", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.AEB)
            }
            if (!safetyObj.isNull("blindSpot") && safetyObj.optBoolean("blindSpot", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.BLIND_SPOT)
            }
            if (!safetyObj.isNull("adaptiveCruise") && safetyObj.optBoolean("adaptiveCruise", false)) {
                eq.add(com.dariusepure.caractivitylog.core.domain.CarEquipment.ADAPTIVE_CRUISE)
            }
            return GenerationSafety(
                airbags = airbagsList,
                euroNcapStars = stars,
                equipmentIds = eq,
            )
        }
    }
}

data class GenerationMeta(
    val dimensions: CarDimensions = CarDimensions(),
    val chassis: CarChassis = CarChassis(),
    val safety: GenerationSafety = GenerationSafety(),
) {
    val manufacturingCountry: String get() = chassis.manufacturingCountry
    val enginePosition: String get() = chassis.enginePosition
    val engineLayout: String get() = chassis.engineLayout
    val length: String get() = dimensions.length
    val width: String get() = dimensions.width
    val height: String get() = dimensions.height
    val wheelbase: String get() = dimensions.wheelbase
    val weight: String get() = dimensions.weight
    val bootSpace: String get() = dimensions.bootSpace
    val numberOfSeats: String get() = dimensions.numberOfSeats
    val numberOfDoors: String get() = dimensions.numberOfDoors
    val vehicleType: String get() = dimensions.vehicleType
    val frontSuspension: String get() = chassis.frontSuspension
    val rearSuspension: String get() = chassis.rearSuspension
    val frontBrakes: String get() = chassis.frontBrakes
    val rearBrakes: String get() = chassis.rearBrakes
    val tireWidth: String get() = chassis.tireWidth
    val tireAspectRatio: String get() = chassis.tireAspectRatio
    val tireDiameter: String get() = chassis.tireDiameter
    val tires: List<TireSizeSpec> get() = chassis.tires
}

data class BodyStyleData(
    val type: String = "",
    val name: String = "",
    val numberOfDoors: String = "",
    val numberOfSeats: String = "",
    val meta: GenerationMeta = GenerationMeta(),
    val engines: Map<String, List<EngineSpec>> = emptyMap(),
)

data class PhaseData(
    val name: String = "",
    val facelift: Boolean = false,
    val yearStart: String = "",
    val yearEnd: String = "",
    val manufacturingCountries: List<String> = emptyList(),
    val safety: GenerationSafety = GenerationSafety(),
    val bodyStyles: List<BodyStyleData> = emptyList(),
)

data class GenerationData(
    val meta: GenerationMeta = GenerationMeta(),
    val engines: Map<String, List<EngineSpec>> = emptyMap(),
    val bodyStyles: List<BodyStyleData> = emptyList(),
    val phases: List<PhaseData> = emptyList(),
)

data class EngineSpec(
    val name: String,
    val engineCode: String = "",
    val engineCodes: List<String> = emptyList(),
    val powerHp: String = "",
    val powerKw: String = "",
    val displacementCc: String = "",
    val torqueNm: String = "",
    val fuel: String = "",
    val cylinderLayout: String = "",
    val numberOfCylinders: String = "",
    val valvesPerCylinder: String = "",
    val valvetrain: String = "",
    val cylinders: String = "",
    val aspiration: String = "",
    val gearboxType: String = "",
    val gears: String = "",
    val gearbox: String = "",
    val drivetrain: String = "",
    val yearStart: String = "",
    val yearEnd: String = "",
    val euroStandard: String = "",
    val fuelCombinedL100: String = "",
    val fuelCityL100: String = "",
    val fuelHighwayL100: String = "",
    val co2Gkm: String = "",
    val topSpeedKmh: String = "",
    val zeroToHundredS: String = "",
    val fuelTankCapacityL: String = "",
    val fuelSystem: String = "",
    val particulateFilter: String = "",
    val adBlue: Boolean? = null,
    val facelift: Boolean = false,
    val faceliftName: String = "",
    val weight: String = "",
) {
    fun powerForUnit(powerUnit: String): String {
        val raw = if (powerUnit.equals("kw", ignoreCase = true)) powerKw else powerHp
        return raw.substringBefore(".").trim()
    }

    val mappedFuel: String get() = fuel.ifBlank { "" }.let { CarSpecsRepository.mapFuelType(it) }
    val mappedGearbox: String get() = gearboxType.ifBlank { CarSpecsRepository.mapGearboxType(gearbox) }
    val mappedGears: String get() = gears.ifBlank { CarSpecsRepository.extractGears(gearbox) }
    val mappedDrivetrain: String get() = drivetrain.takeIf { it in setOf("FWD", "RWD", "AWD") } ?: CarSpecsRepository.mapDrivetrain(drivetrain)
    val mappedCylinderLayout: String get() = cylinderLayout.takeIf { it in setOf("Inline", "V", "W", "Boxer") } ?: CarSpecsRepository.mapCylinderLayout(cylinders)
    val mappedCylinderCount: String get() = numberOfCylinders.ifBlank { cylinders.filter { it.isDigit() } }
    val mappedFuelSystem: String get() = fuelSystem.takeIf { it in CarSpecsRepository.validFuelSystems } ?: CarSpecsRepository.mapFuelSystem(fuelSystem, mappedFuel)
}

object CarSpecsRepository {
    val validFuelSystems = setOf(
        "Carburetor",
        "Single Point Injection",
        "Multi Point Injection",
        "Direct Injection",
        "Injection Pump",
        "Pumpe Duse",
        "Common Rail",
    )

    // Per-brand in-memory cache: brandSlug -> (model -> generation -> GenerationData)
    private val brandCache = ConcurrentHashMap<String, Map<String, Map<String, GenerationData>>>()

    fun brandSlug(brand: String): String {
        val ascii = Normalizer.normalize(brand.trim(), Normalizer.Form.NFKD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
        return ascii.replace(Regex("[^a-z0-9]+"), "_").trim('_')
    }

    private fun parseBodyStyles(
        bodyStylesArr: org.json.JSONArray,
        genObj: JSONObject,
        safety: GenerationSafety,
        phaseObj: JSONObject? = null,
        defaultFacelift: Boolean = false,
        defaultFaceliftName: String = "",
    ): Pair<List<BodyStyleData>, LinkedHashMap<String, MutableList<EngineSpec>>> {
        val bodyStyles = mutableListOf<BodyStyleData>()
        val mergedEngines = LinkedHashMap<String, MutableList<EngineSpec>>()

        for (i in 0 until bodyStylesArr.length()) {
            val bsObj = bodyStylesArr.optJSONObject(i) ?: continue
            val dimsObj = bsObj.optJSONObject("dimensions")
            val chassisObj = bsObj.optJSONObject("chassis")
            val enginesObj = bsObj.optJSONObject("engines")
            val defaultTank = bsObj.optString("tank", "")

            val parsedDims = CarDimensions.parse(dimsObj, genObj, bsObj)
            val chassis = CarChassis.parse(chassisObj, genObj, phaseObj)
            val enginesData = CarEnginesData.parse(
                enginesObj = enginesObj,
                defaultFacelift = defaultFacelift,
                defaultFaceliftName = defaultFaceliftName,
                defaultTank = defaultTank,
            )

            val fallbackWeight = parsedDims.weight.ifBlank {
                enginesData.badgeMap.values.flatten().firstOrNull { it.weight.isNotBlank() }?.weight.orEmpty()
            }
            val dimensions = parsedDims.copy(weight = fallbackWeight)

            val bsMeta = GenerationMeta(
                dimensions = dimensions,
                chassis = chassis,
                safety = safety,
            )
            bodyStyles.add(
                BodyStyleData(
                    type = bsObj.optString("type", ""),
                    name = bsObj.optString("name", ""),
                    numberOfDoors = bsObj.optString("numberOfDoors", ""),
                    numberOfSeats = bsObj.optString("numberOfSeats", ""),
                    meta = bsMeta,
                    engines = enginesData.badgeMap,
                )
            )

            for ((badge, specs) in enginesData.badgeMap) {
                mergedEngines.getOrPut(badge) { mutableListOf() }.addAll(specs)
            }
        }
        return bodyStyles to mergedEngines
    }

    private fun parseGeneration(genObj: JSONObject): GenerationData {
        // New schema: generation -> phases[] -> bodyStyles[] -> engines{}
        val phasesArr = genObj.optJSONArray("phases")
        if (phasesArr != null && phasesArr.length() > 0) {
            val parsedPhases = mutableListOf<PhaseData>()
            val allBodyStyles = mutableListOf<BodyStyleData>()
            val mergedEngines = LinkedHashMap<String, MutableList<EngineSpec>>()

            for (p in 0 until phasesArr.length()) {
                val phaseObj = phasesArr.optJSONObject(p) ?: continue
                val phaseName = phaseObj.optString("name", "")
                val phaseFacelift = phaseObj.optBoolean("facelift", false)
                val phaseSafety = GenerationSafety.parse(
                    phaseObj.optJSONObject("safety") ?: genObj.optJSONObject("safety")
                )
                val countriesArr = phaseObj.optJSONArray("manufacturingCountries")
                val countries = if (countriesArr != null) {
                    List(countriesArr.length()) { idx -> countriesArr.optString(idx, "") }
                        .filter { it.isNotBlank() }
                } else emptyList()

                val bsArr = phaseObj.optJSONArray("bodyStyles") ?: continue
                val (phaseBodyStyles, phaseEngines) = parseBodyStyles(
                    bodyStylesArr = bsArr,
                    genObj = genObj,
                    safety = phaseSafety,
                    phaseObj = phaseObj,
                    defaultFacelift = phaseFacelift,
                    defaultFaceliftName = if (phaseFacelift) phaseName else "",
                )

                parsedPhases.add(
                    PhaseData(
                        name = phaseName,
                        facelift = phaseFacelift,
                        yearStart = phaseObj.optString("y0", ""),
                        yearEnd = phaseObj.optString("y1", ""),
                        manufacturingCountries = countries,
                        safety = phaseSafety,
                        bodyStyles = phaseBodyStyles,
                    )
                )
                allBodyStyles.addAll(phaseBodyStyles)
                for ((badge, specs) in phaseEngines) {
                    mergedEngines.getOrPut(badge) { mutableListOf() }.addAll(specs)
                }
            }

            return GenerationData(
                meta = allBodyStyles.firstOrNull()?.meta
                    ?: GenerationMeta(safety = parsedPhases.firstOrNull()?.safety ?: GenerationSafety()),
                engines = mergedEngines,
                bodyStyles = allBodyStyles,
                phases = parsedPhases,
            )
        }

        // Previous schema fallback: generation -> bodyStyles[] -> engines{}
        val safety = GenerationSafety.parse(genObj.optJSONObject("safety"))
        val bodyStylesArr = genObj.optJSONArray("bodyStyles")
        if (bodyStylesArr != null && bodyStylesArr.length() > 0) {
            val (bodyStyles, mergedEngines) = parseBodyStyles(bodyStylesArr, genObj, safety)
            return GenerationData(
                meta = bodyStyles.firstOrNull()?.meta ?: GenerationMeta(safety = safety),
                engines = mergedEngines,
                bodyStyles = bodyStyles,
            )
        }

        // Legacy fallback when bodyStyles is absent
        val enginesObj = genObj.optJSONObject("engines") ?: genObj
        val dimsObj = genObj.optJSONObject("dimensions")
        val chassisObj = genObj.optJSONObject("chassis")

        val dimensions = CarDimensions.parse(dimsObj, genObj)
        val chassis = CarChassis.parse(chassisObj, genObj)
        val enginesData = CarEnginesData.parse(enginesObj)

        val meta = GenerationMeta(
            dimensions = dimensions,
            chassis = chassis,
            safety = safety,
        )
        return GenerationData(
            meta = meta,
            engines = enginesData.badgeMap,
        )
    }

    private fun loadBrand(
        context: Context,
        brand: String,
    ): Map<String, Map<String, GenerationData>> {
        val slug = brandSlug(brand)
        if (slug.isEmpty()) return emptyMap()
        brandCache[slug]?.let { return it }

        val modelMap = mutableMapOf<String, Map<String, GenerationData>>()

        try {
            val assetManager = context.assets
            val assetFiles = assetManager.list("cars/data/$slug") ?: emptyArray()

            if (assetFiles.isNotEmpty()) {
                // Read from assets/cars/data/$slug/<model>.json
                for (fileName in assetFiles) {
                    if (!fileName.endsWith(".json")) continue
                    try {
                        val raw = assetManager.open("cars/data/$slug/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
                        if (raw.trim().startsWith("{")) {
                            val modelObj = JSONObject(raw)
                            val modelName = modelObj.optString("model", "").ifBlank {
                                fileName.removeSuffix(".json").replace("_", " ").split(" ")
                                    .joinToString(" ") { word -> word.replaceFirstChar { c -> c.uppercase() } }
                            }
                            val gensObj = modelObj.optJSONObject("generations") ?: modelObj
                            val genMap = LinkedHashMap<String, GenerationData>()
                            val genKeys = gensObj.keys()
                            while (genKeys.hasNext()) {
                                val gen = genKeys.next()
                                val genObj = gensObj.optJSONObject(gen) ?: continue
                                genMap[gen] = parseGeneration(genObj)
                            }
                            if (genMap.isNotEmpty()) {
                                modelMap[modelName] = genMap
                            }
                        }
                    } catch (_: Exception) {}
                }
            } else {
                // Fallback to single brand file assets/cars/data/$slug.json
                val raw = assetManager.open("cars/data/$slug.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (raw.trim().startsWith("{")) {
                    val modelsObj = JSONObject(raw)
                    val modelKeys = modelsObj.keys()
                    while (modelKeys.hasNext()) {
                        val model = modelKeys.next()
                        val gensObj = modelsObj.optJSONObject(model) ?: continue
                        val genMap = LinkedHashMap<String, GenerationData>()
                        val genKeys = gensObj.keys()
                        while (genKeys.hasNext()) {
                            val gen = genKeys.next()
                            val genObj = gensObj.optJSONObject(gen) ?: continue
                            genMap[gen] = parseGeneration(genObj)
                        }
                        modelMap[model] = genMap
                    }
                }
            }
        } catch (_: Exception) {}

        brandCache[slug] = modelMap
        return modelMap
    }

    /** Returns all available brand names directly from assets/cars/index.json. */
    fun getAvailableBrands(context: Context): List<String> {
        val brandsSet = LinkedHashSet<String>()
        try {
            val text = context.assets.open("cars/index.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (text.trim().startsWith("{")) {
                val obj = JSONObject(text)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val titleName = key.replace("_", " ").split(" ")
                        .joinToString(" ") { word -> word.replaceFirstChar { c -> c.uppercase() } }
                    brandsSet.add(titleName)
                }
            }
        } catch (_: Exception) {}

        return brandsSet.toList().sorted()
    }

    /** Returns all model names for a brand directly from assets. */
    fun getModelsForBrand(context: Context, brand: String): List<String> {
        if (brand.isBlank()) return emptyList()
        val modelsMap = loadBrand(context.applicationContext, brand)
        return modelsMap.keys.toList().sorted()
    }

    private fun findModelEntry(
        context: Context,
        brand: String,
        model: String,
    ): Map<String, GenerationData>? {
        if (brand.isBlank() || model.isBlank()) return null
        val models = loadBrand(context.applicationContext, brand)
        models[model.trim()]?.let { return it }
        val target = model.trim().lowercase()
        return models.entries.firstOrNull { it.key.lowercase() == target }?.value
    }

    /** Returns car generations for the given brand and model. */
    fun getGenerations(context: Context, brand: String, model: String): List<String> {
        val entry = findModelEntry(context, brand, model) ?: return emptyList()
        return entry.keys.toList()
    }

    /** Returns all body styles for the given brand, model, and generation. */
    fun getBodyStyles(context: Context, brand: String, model: String, generation: String): List<BodyStyleData> {
        val entry = findModelEntry(context, brand, model) ?: return emptyList()
        val genData = entry[generation.trim()]
            ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            ?: return emptyList()
        return genData.bodyStyles
    }

    /** Returns generation-level metadata (dimensions, chassis, layout, tires). */
    fun getGenerationMeta(context: Context, brand: String, model: String, generation: String): GenerationMeta? {
        val entry = findModelEntry(context, brand, model) ?: return null
        val genData = entry[generation.trim()]
            ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            ?: return null
        return genData.meta
    }

    /** Returns sorted engine badges for the given brand, model, and generation. */
    fun getBadges(context: Context, brand: String, model: String, generation: String): List<String> {
        val entry = findModelEntry(context, brand, model) ?: return emptyList()
        if (generation.isBlank()) {
            return entry.values.flatMap { it.engines.keys }.distinct().sortedBy { it.lowercase() }
        }
        val genData = entry[generation.trim()]
            ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            ?: return emptyList()
        return genData.engines.keys.toList()
    }

    /** Returns all distinct spec variants for a given brand, model, generation, and engine badge. */
    fun getVariants(
        context: Context,
        brand: String,
        model: String,
        generation: String,
        badge: String,
    ): List<EngineSpec> {
        val entry = findModelEntry(context, brand, model) ?: return emptyList()
        val targetBadge = badge.trim().lowercase()

        if (targetBadge.isBlank()) {
            if (generation.isBlank()) {
                return entry.values.flatMap { genData -> genData.engines.values.flatten() }
            }
            val genData = entry[generation.trim()]
                ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            return genData?.engines?.values?.flatten() ?: entry.values.flatMap { genData -> genData.engines.values.flatten() }
        }

        if (generation.isBlank()) {
            return entry.values.flatMap { genData ->
                genData.engines.entries.firstOrNull { it.key.lowercase() == targetBadge }?.value ?: emptyList()
            }
        }
        val genData = entry[generation.trim()]
            ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            ?: return emptyList()
        genData.engines[badge.trim()]?.let { return it }
        return genData.engines.entries.firstOrNull { it.key.lowercase() == targetBadge }?.value ?: emptyList()
    }

    /** Progressively narrows variants based on already-selected fields. */
    fun filterSpecs(
        variants: List<EngineSpec>,
        power: String = "",
        powerUnit: String = "hp",
        engineSize: String = "",
        fuelType: String = "",
        gearboxType: String = "",
        gears: String = "",
        drivetrain: String = "",
        emissionStandard: String = "",
        excludeField: String = "",
    ): List<EngineSpec> {
        if (variants.isEmpty()) return emptyList()
        val filtered = variants.filter { spec ->
            (excludeField == "power" || power.isBlank() || spec.powerForUnit(powerUnit) == power.trim()) &&
                (excludeField == "engineSize" || engineSize.isBlank() || spec.displacementCc == engineSize.trim()) &&
                (excludeField == "fuelType" || fuelType.isBlank() || spec.mappedFuel.isBlank() || spec.mappedFuel == fuelType) &&
                (excludeField == "gearboxType" || gearboxType.isBlank() || spec.mappedGearbox.isBlank() || spec.mappedGearbox == gearboxType) &&
                (excludeField == "gears" || gears.isBlank() || spec.mappedGears.isBlank() || spec.mappedGears == gears.trim()) &&
                (excludeField == "drivetrain" || drivetrain.isBlank() || spec.mappedDrivetrain.isBlank() || spec.mappedDrivetrain == drivetrain) &&
                (excludeField == "emissionStandard" || emissionStandard.isBlank() || spec.euroStandard.isBlank() || spec.euroStandard == emissionStandard)
        }
        return filtered.ifEmpty { variants }
    }

    /** Returns distinct non-empty values for a field across the given specs. */
    fun distinctValues(specs: List<EngineSpec>, selector: (EngineSpec) -> String): List<String> =
        specs.map(selector)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedWith(compareBy({ it.toDoubleOrNull() ?: Double.MAX_VALUE }, { it }))

    /**
     * Returns the single unambiguous non-empty value ONLY if every spec agrees on it
     * (including empty/missing values, so one variant's data never leaks into another).
     */
    fun uniqueValue(specs: List<EngineSpec>, selector: (EngineSpec) -> String): String? {
        if (specs.isEmpty()) return null
        val values = specs.map { selector(it).trim() }.distinct()
        return if (values.size == 1 && values.first().isNotEmpty()) values.first() else null
    }

    /** Expands generation year range into selectable years. */
    fun getYearsForGeneration(generation: String, variants: List<EngineSpec>): List<String> {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val rangeMatch = Regex("""((?:18|19|20)\d{2})\s*-\s*((?:18|19|20)\d{2})""").find(generation)
        if (rangeMatch != null) {
            val y0 = rangeMatch.groupValues[1].toInt()
            val y1 = rangeMatch.groupValues[2].toInt().coerceAtMost(currentYear)
            if (y1 >= y0 && y1 - y0 <= 40) return (y1 downTo y0).map { it.toString() }
        }
        val openMatch = Regex("""((?:18|19|20)\d{2})\+""").find(generation)
        if (openMatch != null) {
            val y0 = openMatch.groupValues[1].toInt()
            val y1 = currentYear.coerceAtLeast(y0)
            if (y1 - y0 <= 40) return (y1 downTo y0).map { it.toString() }
        }
        val variantYears = variants.flatMap { v ->
            val a = v.yearStart.toIntOrNull()
            val b = v.yearEnd.toIntOrNull()
            when {
                a != null && b != null && b >= a && b - a <= 30 -> (a..b).toList()
                a != null -> listOf(a)
                else -> emptyList()
            }
        }.distinct().sortedDescending()
        return variantYears.map { it.toString() }
    }

    fun mapFuelType(raw: String): String {
        val s = raw.lowercase()
        return when {
            "diesel" in s -> "Diesel"
            "electric" in s && "hybrid" !in s -> "Electric"
            "hybrid" in s -> "Hybrid"
            "lpg" in s || "liquefied petroleum" in s -> "LPG"
            "cng" in s || "natural gas" in s -> "CNG"
            "hydrogen" in s -> "Hydrogen"
            "gasoline" in s || "petrol" in s || "benz" in s -> "Petrol"
            else -> ""
        }
    }

    fun mapGearboxType(raw: String): String {
        val s = raw.lowercase()
        return when {
            "cvt" in s -> "CVT"
            "dct" in s || "dsg" in s || "dual" in s || "s-tronic" in s || "stronic" in s || "pdk" in s -> "DCT"
            "amt" in s || "robot" in s -> "AMT"
            "manual" in s -> "Manual"
            "auto" in s || "tiptronic" in s -> "Automatic"
            else -> ""
        }
    }

    fun extractGears(raw: String): String =
        Regex("""\b(\d+)\s*-?\s*speed\b""", RegexOption.IGNORE_CASE)
            .find(raw)?.groupValues?.getOrNull(1) ?: ""

    fun mapDrivetrain(raw: String): String {
        val s = raw.lowercase()
        return when {
            "all" in s || "4wd" in s || "awd" in s || "4x4" in s -> "AWD"
            "rear" in s || "rwd" in s -> "RWD"
            "front" in s || "fwd" in s -> "FWD"
            else -> ""
        }
    }

    fun mapCylinderLayout(raw: String): String {
        val s = raw.uppercase()
        return when {
            s.startsWith("L") || s.startsWith("I") -> "Inline"
            s.startsWith("V") -> "V"
            s.startsWith("W") -> "W"
            s.startsWith("B") || s.startsWith("H") -> "Boxer"
            else -> ""
        }
    }

    fun mapFuelSystem(raw: String, mappedFuel: String): String {
        val s = raw.lowercase()
        if (s.isBlank()) return ""
        return when (mappedFuel) {
            "Diesel" -> when {
                "common rail" in s -> "Common Rail"
                "pumpe" in s || "unit injector" in s || "pd" in s -> "Pumpe Duse"
                "pump" in s || "indirect" in s -> "Injection Pump"
                else -> ""
            }
            "Petrol", "LPG" -> when {
                "direct" in s || "fsi" in s || "gdi" in s -> "Direct Injection"
                "multipoint" in s || "multi-point" in s || "multi point" in s || "mpi" in s -> "Multi Point Injection"
                "single" in s -> "Single Point Injection"
                "carburetor" in s || "carburettor" in s -> "Carburetor"
                else -> ""
            }
            else -> ""
        }
    }
}
