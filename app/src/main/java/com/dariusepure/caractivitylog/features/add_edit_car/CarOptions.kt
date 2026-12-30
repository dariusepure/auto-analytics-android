package com.dariusepure.caractivitylog.features.add_edit_car

object CarOptions {
    val fuelTypes = listOf("Petrol", "Diesel", "Electric", "Hybrid", "LPG", "CNG", "Hydrogen")
    val fuelSystemsByFuel = mapOf(
        "Petrol" to listOf("Carburetor", "Single Point Injection", "Multi Point Injection", "Direct Injection"),
        "LPG" to listOf("Carburetor", "Single Point Injection", "Multi Point Injection", "Direct Injection"),
        "Diesel" to listOf("Injection Pump", "Pumpe Duse", "Common Rail"),
    )

    fun fuelSystemsFor(fuelType: String): List<String> = fuelSystemsByFuel[fuelType].orEmpty()

    val enginePositions = listOf("Front", "Middle", "Rear")
    val engineLayouts = listOf("Transverse", "Longitudinal")
    val cylinderLayouts = listOf("Inline", "V", "W", "Boxer")
    val valvetrainOptions = listOf("DOHC", "SOHC", "OHC", "OHV")
    val aspirationOptions = listOf("Naturally Aspirated", "Turbocharged", "Supercharged")
    val emissionStandards = listOf("Non-Euro", "Euro 1", "Euro 2", "Euro 3", "Euro 4", "Euro 5", "Euro 6", "Euro 6d")
    val gearboxTypes = listOf("Manual", "Automatic", "CVT", "DCT", "AMT")
    val brakeOptions = listOf("Ventilated Discs", "Solid Discs", "Drums", "Ceramic Discs")
    val frontSuspensionOptions = listOf("MacPherson", "Double Wishbone", "Multi-link")
    val rearSuspensionOptions = listOf("Torsion Beam", "Multi-link", "Solid Axle")
    val drivetrainOptions = listOf("FWD", "RWD", "AWD")
    val vehicleTypes = listOf(
        "Saloon", "Estate", "Hatchback", "Liftback", "MPV", "SUV", "Crossover", "Coupe", "Convertible", "Van", "Pickup",
        "Fastback", "Targa", "Roadster", "Spider", "Coupe-Cabriolet", "Shooting Brake", "Minivan",
    )
    val carColors = listOf("White", "Black", "Silver", "Gray", "Blue", "Red", "Brown", "Green", "Yellow", "Orange")
}
