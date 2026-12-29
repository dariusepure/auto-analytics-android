package com.dariusepure.caractivitylog.features.add_edit_car

import org.json.JSONObject

data class CarEnginesData(
    val badgeMap: Map<String, List<EngineSpec>> = emptyMap()
) {
    companion object {
        fun parse(enginesObj: JSONObject?): CarEnginesData {
            if (enginesObj == null) return CarEnginesData()
            val badgeMap = LinkedHashMap<String, List<EngineSpec>>()
            val badgeKeys = enginesObj.keys()
            while (badgeKeys.hasNext()) {
                val badge = badgeKeys.next()
                val arr = enginesObj.optJSONArray(badge) ?: continue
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
            return CarEnginesData(badgeMap)
        }
    }
}
