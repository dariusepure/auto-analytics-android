package com.dariusepure.caractivitylog.features.add_edit_car

import org.json.JSONArray
import org.json.JSONObject

data class CarEnginesData(
    val badgeMap: Map<String, List<EngineSpec>> = emptyMap()
) {
    companion object {
        private fun parseEngineCodes(obj: JSONObject): List<String> {
            val raw = obj.opt("engineCode") ?: return emptyList()
            return when (raw) {
                is JSONArray -> List(raw.length()) { idx -> raw.optString(idx, "").trim() }
                    .filter { it.isNotEmpty() }
                is String -> raw.trim().takeIf { it.isNotEmpty() }?.let { listOf(it) } ?: emptyList()
                else -> emptyList()
            }
        }

        fun parse(enginesObj: JSONObject?): CarEnginesData {
            if (enginesObj == null) return CarEnginesData()
            val badgeMap = LinkedHashMap<String, List<EngineSpec>>()
            val badgeKeys = enginesObj.keys()
            while (badgeKeys.hasNext()) {
                val badge = badgeKeys.next()
                val arr = enginesObj.optJSONArray(badge) ?: continue
                val specs = List(arr.length()) { idx ->
                    val o = arr.getJSONObject(idx)
                    val codes = parseEngineCodes(o)
                    EngineSpec(
                        name = o.optString("name", ""),
                        engineCode = codes.joinToString(", "),
                        engineCodes = codes,
                        powerHp = o.optString("hp", ""),
                        powerKw = o.optString("kw", ""),
                        displacementCc = o.optString("cc", ""),
                        torqueNm = o.optString("tq", ""),
                        fuel = o.optString("fuel", ""),
                        cylinderLayout = o.optString("cylinderLayout", ""),
                        numberOfCylinders = o.optString("numberOfCylinders", ""),
                        valvesPerCylinder = if (!o.isNull("valvesPerCylinder")) {
                            o.optInt("valvesPerCylinder", 0).takeIf { it > 0 }?.toString().orEmpty()
                        } else "",
                        valvetrain = if (!o.isNull("valvetrain")) o.optString("valvetrain", "") else "",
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
                        particulateFilter = o.optString("particulateFilter", ""),
                        adBlue = if (!o.isNull("adBlue")) o.optBoolean("adBlue") else null,
                        facelift = o.optBoolean("facelift", false),
                        faceliftName = o.optString("faceliftName", ""),
                        weight = o.optString("weight", ""),
                    )
                }
                badgeMap[badge] = specs
            }
            return CarEnginesData(badgeMap)
        }
    }
}
