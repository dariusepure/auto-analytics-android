package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context
import org.json.JSONObject
import java.io.File

data class ExtractedCarData(
    val brand: String,
    val model: String,
    val generation: String,
    val dimensions: CarDimensions,
    val chassis: CarChassis,
    val engines: CarEnginesData,
)

class CarDataExtractor(private val context: Context) {

    fun extractGenerationData(
        brand: String,
        model: String,
        generation: String
    ): ExtractedCarData? {
        val slug = CarEngines.brandSlug(brand)
        if (slug.isEmpty()) return null

        val rawText = try {
            val cacheFile = File(context.applicationContext.filesDir, "engines/$slug.json")
            if (cacheFile.exists()) {
                cacheFile.readText(Charsets.UTF_8)
            } else {
                context.assets.open("engines/$slug.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        } catch (_: Exception) {
            return null
        }

        return try {
            val modelsObj = JSONObject(rawText)
            val modelKey = modelsObj.keys().asSequence().firstOrNull { it.trim().equals(model.trim(), ignoreCase = true) }
                ?: return null
            val gensObj = modelsObj.getJSONObject(modelKey)
            val genKey = gensObj.keys().asSequence().firstOrNull { it.trim().equals(generation.trim(), ignoreCase = true) }
                ?: return null
            val genObj = gensObj.getJSONObject(genKey)

            val dimsObj = genObj.optJSONObject("dimensions")
            val chassisObj = genObj.optJSONObject("chassis")
            val enginesObj = genObj.optJSONObject("engines") ?: genObj

            val dimensions = CarDimensions.parse(dimsObj, genObj)
            val chassis = CarChassis.parse(chassisObj, genObj)
            val engines = CarEnginesData.parse(enginesObj)

            ExtractedCarData(
                brand = brand,
                model = modelKey,
                generation = genKey,
                dimensions = dimensions,
                chassis = chassis,
                engines = engines,
            )
        } catch (e: Exception) {
            null
        }
    }
}
