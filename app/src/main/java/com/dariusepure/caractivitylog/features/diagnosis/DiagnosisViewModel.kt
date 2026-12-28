package com.dariusepure.caractivitylog.features.diagnosis

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dariusepure.caractivitylog.R
import com.dariusepure.caractivitylog.features.add_edit_car.CarQueryRepository
import com.dariusepure.caractivitylog.features.diagnosis.GeminiRepository
import com.dariusepure.caractivitylog.features.cars.CarRepository
import com.dariusepure.caractivitylog.core.domain.Car
import com.dariusepure.caractivitylog.core.domain.displayName
import com.dariusepure.caractivitylog.core.util.DiagnosticUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiagnosisViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository,
    private val carRepository: CarRepository,
    private val carQueryRepository: CarQueryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(DiagnosisUiState())
    val state = _state.asStateFlow()

    private val _currentCar = MutableStateFlow<Car?>(null)

    fun loadCar(carId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val car = carRepository.getCar(carId)
                if (car != null) {
                    _currentCar.value = car
                    carRepository.getDiagnosisMessages(carId).collect { history ->
                        _state.update { it.copy(
                            isLoading = false, 
                            messages = history, 
                            carName = car.displayName
                        ) }
                    }
                } else {
                    _state.update { it.copy(isLoading = false, errorMessage = context.getString(R.string.error_car_not_found)) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: context.getString(R.string.error_generic)) }
            }
        }
    }

    fun onSendMessage(carId: String, message: String) {
        val car = _currentCar.value ?: return
        val currentMessages = _state.value.messages
        
        val newUserMessage = ChatMessage(text = message, isUser = true)
        val updatedMessages = currentMessages + newUserMessage
        
        _state.update { it.copy(messages = updatedMessages, isTyping = true) }

        viewModelScope.launch {
            try {
                carRepository.addDiagnosisMessage(carId, newUserMessage)
                
                // Fetch snapshots of car history for rich context
                val mileageLogs = carRepository.getMileageLogs(carId).firstOrNull() ?: emptyList()
                val maintenanceLogs = carRepository.getMaintenanceLogs(carId).firstOrNull() ?: emptyList()
                val fuelLogs = carRepository.getFuelLogs(carId).firstOrNull() ?: emptyList()
                val tireSets = carRepository.getTireSets(carId).firstOrNull() ?: emptyList()
                val inspections = carRepository.getInspections(carId).firstOrNull() ?: emptyList()
                val insurances = carRepository.getInsurances(carId).firstOrNull() ?: emptyList()
                val vignettes = carRepository.getVignettes(carId).firstOrNull() ?: emptyList()

                val currentMileage = mileageLogs.firstOrNull()?.km ?: 0.0
                val activeTire = tireSets.find { it.isActive }
                val lastMaintenance = maintenanceLogs.firstOrNull()
                val avgConsumption = if (fuelLogs.isNotEmpty()) {
                    // Simple average for context
                    val totalKm = fuelLogs.maxOfOrNull { it.km } ?: 0.0
                    val totalLiters = fuelLogs.sumOf { it.liters }
                    if (totalKm > 0) (totalLiters / totalKm) * 100 else null
                } else null

                val isRomanian = context.resources.configuration.locales[0].language == "ro"
                val inspectionLabel = if (isRomanian) "ITP" else "Inspection"
                val insuranceLabel = if (isRomanian) "RCA" else "Insurance"
                val vignetteLabel = if (isRomanian) "Rovinietă" else "Vignette"

                val carQuerySpecs = carQueryRepository.findBestTrim(
                    make = car.make,
                    model = car.model,
                    year = car.year.takeIf { it > 0 },
                    engineSizeCc = car.engineSize.toDoubleOrNull(),
                    powerHp = car.power.toDouble().takeIf { it > 0 },
                    fuelType = car.fuelType
                )?.toScannedCarData()

                val extraFactorySpecs = buildList {
                    val effectiveTorque = car.torque.takeIf { it > 0 } ?: carQuerySpecs?.torque?.toInt()
                    val effectiveWeight = car.weight.takeIf { it > 0 } ?: carQuerySpecs?.weight?.toInt()
                    val effectiveTank = car.fuelTankCapacity.takeIf { it > 0 } ?: carQuerySpecs?.fuelTankCapacity
                    val effectiveTopSpeed = car.topSpeed.takeIf { it > 0 } ?: carQuerySpecs?.topSpeed
                    val effectiveAccel = car.acceleration0to100.takeIf { it > 0 } ?: carQuerySpecs?.acceleration0to100
                    val effectiveCo2 = car.co2Emissions.takeIf { it > 0 } ?: carQuerySpecs?.co2Emissions?.toInt()
                    val effectiveCombined = car.fuelConsumptionCombined.takeIf { it > 0 } ?: carQuerySpecs?.fuelConsumptionCombined
                    val effectiveGearbox = car.gearboxType.ifBlank { carQuerySpecs?.gearboxType.orEmpty() }
                    val effectiveDrivetrain = car.drivetrain.ifBlank { carQuerySpecs?.drivetrain.orEmpty() }
                    val effectiveBody = car.vehicleType.ifBlank { carQuerySpecs?.vehicleType.orEmpty() }
                    val effectiveCylLayout = car.cylinderLayout.ifBlank { carQuerySpecs?.cylinderLayout.orEmpty() }

                    if (effectiveTorque != null && effectiveTorque > 0) add("Cuplu: $effectiveTorque Nm")
                    if (effectiveWeight != null && effectiveWeight > 0) add("Greutate: $effectiveWeight kg")
                    if (effectiveTank != null && effectiveTank > 0) add("Rezervor: $effectiveTank L")
                    if (effectiveTopSpeed != null && effectiveTopSpeed > 0) add("Viteză max: ${effectiveTopSpeed.toInt()} km/h")
                    if (effectiveAccel != null && effectiveAccel > 0) add("0-100: $effectiveAccel s")
                    if (effectiveCo2 != null && effectiveCo2 > 0) add("CO2: $effectiveCo2 g/km")
                    if (effectiveCombined != null && effectiveCombined > 0) add("Consum mixt fabrică: $effectiveCombined L/100km")
                    if (effectiveGearbox.isNotBlank()) add("Transmisie: $effectiveGearbox")
                    if (effectiveDrivetrain.isNotBlank()) add("Tracțiune: $effectiveDrivetrain")
                    if (effectiveBody.isNotBlank()) add("Caroserie: $effectiveBody")
                    if (effectiveCylLayout.isNotBlank()) add("Cilindri: $effectiveCylLayout")
                }.joinToString(", ")

                val carContext = if (isRomanian) {
                    """
                        Informații complete despre vehicul:
                        - Marcă și Model: ${car.make} ${car.model} (${car.year})
                        - Kilometraj actual: ${currentMileage.toInt()} km
                        - Motorizare: ${car.engineSize} cc, ${car.fuelType}, ${car.power} ${car.powerUnit}
                        - Ultima revizie: ${lastMaintenance?.let { "${it.description} la ${it.km.toInt()} km pe data de ${it.date}" } ?: "Nicio înregistrare"}
                        - Anvelope active: ${activeTire?.let { "${it.brand} ${it.width}/${it.ratio} R${it.diameter} (${it.season})" } ?: "Nespecificat"}
                        - Consum mediu: ${avgConsumption?.let { "%.2f L/100km".format(it) } ?: "Necunoscut"}
                        - Status documente (valabilitate):
                            * $inspectionLabel: ${inspections.firstOrNull()?.expiryDate ?: "Necunoscut"}
                            * $insuranceLabel: ${insurances.firstOrNull()?.expiryDate ?: "Necunoscut"}
                            * $vignetteLabel: ${vignettes.firstOrNull()?.expiryDate ?: "Necunoscut"}
                        - Detalii tehnice: Serie șasiu (final): ${car.vin.takeLast(6)}${if (extraFactorySpecs.isNotBlank()) ", $extraFactorySpecs" else ""}
                    """.trimIndent()
                } else {
                    """
                        Complete vehicle information:
                        - Make and Model: ${car.make} ${car.model} (${car.year})
                        - Current mileage: ${currentMileage.toInt()} km
                        - Engine: ${car.engineSize} cc, ${car.fuelType}, ${car.power} ${car.powerUnit}
                        - Last service: ${lastMaintenance?.let { "${it.description} at ${it.km.toInt()} km on ${it.date}" } ?: "No records"}
                        - Active tires: ${activeTire?.let { "${it.brand} ${it.width}/${it.ratio} R${it.diameter} (${it.season})" } ?: "Not specified"}
                        - Avg consumption: ${avgConsumption?.let { "%.2f L/100km".format(it) } ?: "Unknown"}
                        - Document status (validity):
                            * $inspectionLabel: ${inspections.firstOrNull()?.expiryDate ?: "Unknown"}
                            * $insuranceLabel: ${insurances.firstOrNull()?.expiryDate ?: "Unknown"}
                            * $vignetteLabel: ${vignettes.firstOrNull()?.expiryDate ?: "Unknown"}
                        - Technical details: VIN (last 6): ${car.vin.takeLast(6)}${if (extraFactorySpecs.isNotBlank()) ", $extraFactorySpecs" else ""}
                    """.trimIndent()
                }
                
                val language = if (isRomanian) "Romanian" else "English"
                
                val response = geminiRepository.getDiagnosisResponse(
                    prompt = message,
                    carContext = carContext,
                    history = updatedMessages,
                    language = language
                )

                val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                val aiMessage = ChatMessage(text = aiText, isUser = false)
                
                carRepository.addDiagnosisMessage(carId, aiMessage)
                
                _state.update { it.copy(messages = updatedMessages + aiMessage, isTyping = false) }
            } catch (t: Throwable) {
                val errorMessage = when {
                    t.message?.contains("403") == true || t.message?.contains("PERMISSION_DENIED") == true -> {
                        val sha1 = DiagnosticUtils.getAppSignatureSha1(context, withColons = true)
                        context.getString(R.string.error_ai_access_denied, context.packageName, sha1)
                    }
                    t.message?.contains("404") == true -> {
                        context.getString(R.string.error_ai_model_not_found)
                    }
                    else -> context.getString(R.string.error_ai_generic, t.localizedMessage ?: context.getString(R.string.common_not_applicable))
                }
                _state.update { it.copy(isTyping = false, errorMessage = errorMessage) }
            }
        }
    }

    fun resetChat(carId: String) {
        viewModelScope.launch {
            try {
                carRepository.clearDiagnosisMessages(carId)
                _state.update { it.copy(messages = emptyList()) }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.localizedMessage ?: context.getString(R.string.error_generic)) }
            }
        }
    }
}
