package com.dariusepure.caractivitylog.features.add_edit_car

import org.json.JSONObject

data class CarDimensions(
    val length: String = "",
    val width: String = "",
    val height: String = "",
    val wheelbase: String = "",
    val weight: String = "",
    val bootSpace: String = "",
    val numberOfSeats: String = "",
    val numberOfDoors: String = "",
    val vehicleType: String = "",
) {
    companion object {
        fun parse(
            dimsObj: JSONObject?,
            genObj: JSONObject,
            bodyStyleObj: JSONObject? = null,
        ): CarDimensions {
            return CarDimensions(
                length = dimsObj?.optString("length", "") ?: "",
                width = dimsObj?.optString("width", "") ?: "",
                height = dimsObj?.optString("height", "") ?: "",
                wheelbase = dimsObj?.optString("wheelbase", "") ?: "",
                weight = dimsObj?.optString("weight", "") ?: "",
                bootSpace = dimsObj?.optString("bootSpace", "") ?: "",
                numberOfSeats = bodyStyleObj?.optString("numberOfSeats", "")?.ifBlank { null }
                    ?: dimsObj?.optString("numberOfSeats", "") ?: "",
                numberOfDoors = bodyStyleObj?.optString("numberOfDoors", "")?.ifBlank { null }
                    ?: dimsObj?.optString("numberOfDoors", "") ?: "",
                vehicleType = bodyStyleObj?.optString("type", "")?.ifBlank { null }
                    ?: dimsObj?.optString("vehicleType", genObj.optString("vehicleType", "")) ?: "",
            )
        }
    }
}
