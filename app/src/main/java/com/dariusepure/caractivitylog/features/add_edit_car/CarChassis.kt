package com.dariusepure.caractivitylog.features.add_edit_car

import org.json.JSONObject

data class CarChassis(
    val manufacturingCountry: String = "",
    val enginePosition: String = "",
    val engineLayout: String = "",
    val frontSuspension: String = "",
    val rearSuspension: String = "",
    val frontBrakes: String = "",
    val rearBrakes: String = "",
    val tireWidth: String = "",
    val tireAspectRatio: String = "",
    val tireDiameter: String = "",
) {
    companion object {
        fun parse(chassisObj: JSONObject?, genObj: JSONObject): CarChassis {
            val countries = genObj.optJSONArray("manufacturingCountries")
            val firstCountry = if (countries != null && countries.length() > 0) countries.optString(0, "") else ""

            val tires = chassisObj?.optJSONArray("tires")
            val firstTire = if (tires != null && tires.length() > 0) tires.optJSONObject(0) else null

            return CarChassis(
                manufacturingCountry = firstCountry,
                enginePosition = genObj.optString("enginePosition", ""),
                engineLayout = genObj.optString("engineLayout", genObj.optString("engineOrientation", "")),
                frontSuspension = chassisObj?.optString("frontSuspension", "") ?: "",
                rearSuspension = chassisObj?.optString("rearSuspension", "") ?: "",
                frontBrakes = chassisObj?.optString("frontBrakes", "") ?: "",
                rearBrakes = chassisObj?.optString("rearBrakes", "") ?: "",
                tireWidth = firstTire?.optString("width", "") ?: "",
                tireAspectRatio = firstTire?.optString("aspectRatio", "") ?: "",
                tireDiameter = firstTire?.optString("diameter", "") ?: "",
            )
        }
    }
}
