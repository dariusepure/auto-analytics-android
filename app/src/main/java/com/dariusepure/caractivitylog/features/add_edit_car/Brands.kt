package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context

fun getCarBrands(context: Context): List<String> =
    CarSpecsRepository.getAvailableBrands(context) + "Other"

