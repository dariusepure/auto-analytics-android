package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context
import coil.request.CachePolicy
import coil.request.ImageRequest
import org.json.JSONObject

object TireSpecsRepository {
    private var cachedBrands: List<String>? = null
    private var cachedLogoSlugs: Set<String>? = null

    fun brandSlug(brand: String): String =
        brand.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    /** Returns all available tire brand names directly from assets/tires/index.json. */
    fun getAvailableBrands(context: Context): List<String> {
        cachedBrands?.let { return it }

        val brandsSet = LinkedHashSet<String>()
        try {
            val text = context.assets.open("tires/index.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (text.trim().startsWith("{")) {
                val obj = JSONObject(text)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val displayName = key.replace("_", " ").split(" ")
                        .filter { it.isNotBlank() }
                        .joinToString(" ") { word -> word.replaceFirstChar { c -> c.uppercase() } }
                    brandsSet.add(displayName)
                }
            }
        } catch (_: Exception) {}

        val sorted = brandsSet.sorted()
        cachedBrands = sorted
        return sorted
    }

    private fun getAvailableLogoSlugs(context: Context): Set<String> {
        cachedLogoSlugs?.let { return it }
        val slugs = try {
            context.assets.list("tires/logos")
                ?.filter { it.endsWith(".png", ignoreCase = true) }
                ?.map { it.substringBeforeLast(".").lowercase() }
                ?.toSet()
                ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        cachedLogoSlugs = slugs
        return slugs
    }

    /** Returns a Coil ImageRequest for the tire brand logo if available in assets/tires/logos/, else null. */
    fun getBrandLogoModel(context: Context, brand: String): Any? {
        if (brand.isBlank() || brand.equals("Other", ignoreCase = true)) return null
        val slug = brandSlug(brand)
        if (slug !in getAvailableLogoSlugs(context)) return null

        val updateTime = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        } catch (_: Exception) {
            0L
        }
        return ImageRequest.Builder(context)
            .data("file:///android_asset/tires/logos/$slug.png")
            .memoryCacheKey("tire_brand_logo_${slug}_$updateTime")
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
    }
}
