package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context

fun getCarBrands(context: Context): List<String> =
    CarSpecsRepository.getAvailableBrands(context) + "Other"

val tireBrands = listOf(
    "Michelin", "Continental", "Bridgestone", "Goodyear", "Pirelli", "Dunlop", "Hankook", "Yokohama",
    "Nokian", "Kumho", "Toyo", "Vredestein", "Falken", "Bfgoodrich", "Cooper", "General Tire", "Uniroyal",
    "Kleber", "Fulda", "Debica", "Sava", "Tigar", "Matador", "Viking", "Barum", "Laufenn", "Firestone",
    "Nexen", "Apollo", "Gt Radial"
).sorted() + "Other"
