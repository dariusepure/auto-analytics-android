package com.dariusepure.caractivitylog.features.add_edit_car

import org.json.JSONObject

data class TireSizeSpec(
    val width: String = "",
    val aspectRatio: String = "",
    val diameter: String = "",
    val raw: String = "",
)

data class CarChassis(
    val manufacturingCountry: String = "",
    val manufacturingCountries: List<String> = emptyList(),
    val enginePosition: String = "",
    val engineLayout: String = "",
    val frontSuspension: String = "",
    val rearSuspension: String = "",
    val frontBrakes: String = "",
    val rearBrakes: String = "",
    val tireWidth: String = "",
    val tireAspectRatio: String = "",
    val tireDiameter: String = "",
    val tires: List<TireSizeSpec> = emptyList(),
) {
    companion object {
        fun parse(
            chassisObj: JSONObject?,
            genObj: JSONObject,
            phaseObj: JSONObject? = null,
        ): CarChassis {
            val countriesArr = phaseObj?.optJSONArray("manufacturingCountries")
                ?: genObj.optJSONArray("manufacturingCountries")
            val countries = if (countriesArr != null) {
                List(countriesArr.length()) { idx -> countriesArr.optString(idx, "") }
                    .filter { it.isNotBlank() }
            } else {
                emptyList()
            }

            val tiresArr = chassisObj?.optJSONArray("tires")
            val parsedTires = if (tiresArr != null) {
                List(tiresArr.length()) { idx ->
                    val t = tiresArr.optJSONObject(idx) ?: return@List null
                    TireSizeSpec(
                        width = t.optString("width", ""),
                        aspectRatio = t.optString("aspectRatio", ""),
                        diameter = t.optString("diameter", ""),
                        raw = t.optString("raw", ""),
                    )
                }.filterNotNull()
            } else {
                emptyList()
            }
            val firstTire = parsedTires.firstOrNull()

            return CarChassis(
                manufacturingCountry = countries.firstOrNull().orEmpty(),
                manufacturingCountries = countries,
                enginePosition = genObj.optString("enginePosition", ""),
                engineLayout = genObj.optString("engineLayout", genObj.optString("engineOrientation", "")),
                frontSuspension = chassisObj?.optString("frontSuspension", "") ?: "",
                rearSuspension = chassisObj?.optString("rearSuspension", "") ?: "",
                frontBrakes = chassisObj?.optString("frontBrakes", "") ?: "",
                rearBrakes = chassisObj?.optString("rearBrakes", "") ?: "",
                tireWidth = firstTire?.width.orEmpty(),
                tireAspectRatio = firstTire?.aspectRatio.orEmpty(),
                tireDiameter = firstTire?.diameter.orEmpty(),
                tires = parsedTires,
            )
        }
    }
}
