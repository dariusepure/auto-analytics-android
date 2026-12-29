package com.dariusepure.caractivitylog.features.add_edit_car

import android.content.Context

fun getCarModels(context: Context, brand: String): List<String> =
    CarSpecsRepository.getModelsForBrand(context, brand)
