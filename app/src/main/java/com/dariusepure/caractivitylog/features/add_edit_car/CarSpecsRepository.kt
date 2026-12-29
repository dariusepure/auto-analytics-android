package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.text.Normalizer
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

typealias CarEngines = CarSpecsRepository

data class GenerationMeta(
    val dimensions: CarDimensions = CarDimensions(),
    val chassis: CarChassis = CarChassis(),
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
}

data class GenerationData(
    val meta: GenerationMeta = GenerationMeta(),
    val engines: Map<String, List<EngineSpec>> = emptyMap(),
)

data class EngineSpec(
    val name: String,
    val engineCode: String = "",
    val powerHp: String = "",
    val powerKw: String = "",
    val displacementCc: String = "",
    val torqueNm: String = "",
    val fuel: String = "",
    val cylinderLayout: String = "",
    val numberOfCylinders: String = "",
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

    // Per-brand lazy cache: brandSlug -> (model -> generation -> GenerationData)
    private val brandCache = ConcurrentHashMap<String, Map<String, Map<String, GenerationData>>>()

    fun brandSlug(brand: String): String {
        val ascii = Normalizer.normalize(brand.trim(), Normalizer.Form.NFKD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
        return ascii.replace(Regex("[^a-z0-9]+"), "_").trim('_')
    }

    private fun parseEngineList(obj: JSONObject): Map<String, List<EngineSpec>> {
        val badgeMap = LinkedHashMap<String, List<EngineSpec>>()
        val badgeKeys = obj.keys()
        while (badgeKeys.hasNext()) {
            val badge = badgeKeys.next()
            val arr = obj.optJSONArray(badge) ?: continue
            val specs = List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                EngineSpec(
                    name = o.optString("name", ""),
                    engineCode = o.optString("engineCode", ""),
                    powerHp = o.optString("hp", ""),
                    powerKw = o.optString("kw", ""),
                    displacementCc = o.optString("cc", ""),
                    torqueNm = o.optString("tq", ""),
                    fuel = o.optString("fuel", ""),
                    cylinderLayout = o.optString("cylinderLayout", ""),
                    numberOfCylinders = o.optString("numberOfCylinders", ""),
                    cylinders = o.optString("cyl", ""),
                    aspiration = o.optString("aspiration", ""),
                    gearboxType = o.optString("gearboxType", ""),
                    gears = o.optString("gears", ""),
                    gearbox = o.optString("gb", ""),
                    drivetrain = o.optString("drv", ""),
                    yearStart = o.optString("y0", ""),
                    yearEnd = o.optString("y1", ""),
                    euroStandard = o.optString("euro", ""),
                    fuelCombinedL100 = o.optString("comb", ""),
                    fuelCityL100 = o.optString("city", ""),
                    fuelHighwayL100 = o.optString("hwy", ""),
                    co2Gkm = o.optString("co2", ""),
                    topSpeedKmh = o.optString("top", ""),
                    zeroToHundredS = o.optString("acc", ""),
                    fuelTankCapacityL = o.optString("tank", ""),
                    fuelSystem = o.optString("fsys", ""),
                )
            }
            badgeMap[badge] = specs
        }
        return badgeMap
    }

    private fun parseGeneration(genObj: JSONObject): GenerationData {
        val enginesObj = genObj.optJSONObject("engines") ?: genObj
        val dimsObj = genObj.optJSONObject("dimensions")
        val chassisObj = genObj.optJSONObject("chassis")

        val dimensions = CarDimensions.parse(dimsObj, genObj)
        val chassis = CarChassis.parse(chassisObj, genObj)
        val enginesData = CarEnginesData.parse(enginesObj)

        val meta = GenerationMeta(
            dimensions = dimensions,
            chassis = chassis,
        )
        return GenerationData(
            meta = meta,
            engines = enginesData.badgeMap,
        )
    }

    fun clearCache(context: Context) {
        brandCache.clear()
        try {
            File(context.applicationContext.filesDir, "engines").deleteRecursively()
            File(context.applicationContext.filesDir, "data").deleteRecursively()
        } catch (_: Exception) {}
    }

    private fun loadBrand(
        context: Context,
        brand: String,
    ): Map<String, Map<String, GenerationData>> {
        val slug = brandSlug(brand)
        if (slug.isEmpty()) return emptyMap()
        brandCache[slug]?.let { return it }

        val modelMap = mutableMapOf<String, Map<String, GenerationData>>()

        // 1. Try reading model files from internal storage cache: filesDir/data/$slug/
        val cacheBrandDir = File(context.applicationContext.filesDir, "data/$slug")
        if (cacheBrandDir.exists() && cacheBrandDir.isDirectory) {
            val files = cacheBrandDir.listFiles()?.filter { it.extension == "json" } ?: emptyList()
            for (file in files) {
                try {
                    val raw = file.readText(Charsets.UTF_8)
                    if (raw.trim().startsWith("{")) {
                        val modelObj = JSONObject(raw)
                        val modelName = modelObj.optString("model", "").ifBlank {
                            file.nameWithoutExtension.replace("_", " ").split(" ")
                                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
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
        }

        // 2. Fallback to assets/data/$slug/ or assets/data/$slug.json
        if (modelMap.isEmpty()) {
            try {
                val assetManager = context.assets
                val assetFiles = assetManager.list("data/$slug") ?: emptyArray()
                if (assetFiles.isNotEmpty()) {
                    for (fileName in assetFiles) {
                        if (!fileName.endsWith(".json")) continue
                        try {
                            val raw = assetManager.open("data/$slug/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
                            if (raw.trim().startsWith("{")) {
                                val modelObj = JSONObject(raw)
                                val modelName = modelObj.optString("model", "").ifBlank {
                                    fileName.removeSuffix(".json").replace("_", " ").split(" ")
                                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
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
                    // Fallback to single brand file assets/data/$slug.json if present
                    val raw = assetManager.open("data/$slug.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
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
        }

        brandCache[slug] = modelMap
        return modelMap
    }

    /** Downloads or updates brand data from a remote repository (e.g. GitHub raw URL) and saves it to local storage. */
    suspend fun syncBrandFromRemote(
        context: Context,
        httpClient: io.ktor.client.HttpClient,
        brand: String,
        remoteBaseUrl: String
    ): Boolean {
        val slug = brandSlug(brand)
        if (slug.isEmpty()) return false
        return try {
            val jsonText = httpClient.get("$remoteBaseUrl$slug.json").bodyAsText()
            val dataDir = File(context.applicationContext.filesDir, "data")
            if (!dataDir.exists()) dataDir.mkdirs()
            val targetFile = File(dataDir, "$slug.json")
            targetFile.writeText(jsonText, Charsets.UTF_8)
            brandCache.remove(slug)
            true
        } catch (e: Exception) {
            false
        }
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

    /** Returns car generations (newest-first, Auto-Data.net style) for the given brand and model. */
    fun getGenerations(context: Context, brand: String, model: String): List<String> {
        val entry = findModelEntry(context, brand, model) ?: return emptyList()
        return entry.keys.toList()
    }

    /** Returns generation-level metadata (dimensions, chassis, brakes, layout, country, tires). */
    fun getGenerationMeta(context: Context, brand: String, model: String, generation: String): GenerationMeta? {
        val entry = findModelEntry(context, brand, model) ?: return null
        val genData = entry[generation.trim()]
            ?: entry.entries.firstOrNull { it.key.equals(generation.trim(), ignoreCase = true) }?.value
            ?: return null
        return genData.meta
    }

    /** Returns sorted engine badges (e.g. "2.0 TDI") for the given brand, model, and generation. */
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

    /** Progressively narrows variants based on already-selected fields (ignoring a specific field if excludeKey is set). */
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

    /** Returns distinct non-empty values for a field across the given specs, sorted numerically if possible. */
    fun distinctValues(specs: List<EngineSpec>, selector: (EngineSpec) -> String): List<String> =
        specs.map(selector)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedWith(compareBy({ it.toDoubleOrNull() ?: Double.MAX_VALUE }, { it }))

    /** Returns the single unambiguous value if all specs agree on it, or null if ambiguous/empty. */
    fun uniqueValue(specs: List<EngineSpec>, selector: (EngineSpec) -> String): String? {
        val values = distinctValues(specs, selector)
        return if (values.size == 1) values.first() else null
    }

    /** Expands generation year range (e.g. "B8 (2007-2016)" or "Mk3 (2024+)") into selectable years newest-first. */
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
