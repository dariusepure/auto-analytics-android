package com.dariusepure.caractivitylog.core.util

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

@HiltWorker
class CarSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val httpClient: HttpClient,
    private val remoteConfig: FirebaseRemoteConfig
): CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val baseUrl = remoteConfig.getString("car_data_base_url").takeIf { it.isNotBlank() }
                ?: "https://raw.githubusercontent.com/dariusepure/car-specs-dataset/main/engines/"

            val manifestUrl = baseUrl.replace("engines/", "manifest.json")

            val brandSlugs = try {
                val manifestJson = httpClient.get(manifestUrl).bodyAsText()
                val jsonArray = JSONArray(manifestJson)
                List(jsonArray.length()) { jsonArray.getString(it) }
            } catch (e: Exception) {
                // Fallback list of key brands if manifest fails
                listOf(
                    "abarth", "acura", "alfa_romeo", "alpine", "aston_martin", "audi",
                    "bentley", "bmw", "bugatti", "buick", "byd", "cadillac", "caterham",
                    "chevrolet", "chrysler", "citroen", "cupra", "dacia", "daewoo",
                    "daihatsu", "dodge", "ds", "ferrari", "fiat", "ford", "genesis",
                    "gmc", "honda", "hummer", "hyundai", "infiniti", "isuzu", "jaguar",
                    "jeep", "kia", "koenigsegg", "lada", "lamborghini", "lancia",
                    "land_rover", "lexus", "lincoln", "lotus", "lucid", "maserati",
                    "maybach", "mazda", "mclaren", "mercedes_benz", "mg", "mini",
                    "mitsubishi", "morgan", "moskvitch", "nissan", "opel", "pagani",
                    "peugeot", "polestar", "porsche", "ram", "renault", "rimac",
                    "rolls_royce", "rover", "saab", "seat", "skoda", "smart",
                    "ssangyong", "subaru", "suzuki", "tesla", "toyota", "trabant",
                    "triumph", "tvr", "vauxhall", "volkswagen", "volvo", "wartburg"
                )
            }

            val enginesDir = File(applicationContext.filesDir, "engines")
            if (!enginesDir.exists()) enginesDir.mkdirs()

            for (slug in brandSlugs) {
                try {
                    val fileUrl = "$baseUrl$slug.json"
                    val jsonContent = httpClient.get(fileUrl).bodyAsText()
                    val targetFile = File(enginesDir, "$slug.json")
                    targetFile.writeText(jsonContent, Charsets.UTF_8)
                } catch (e: Exception) {
                    // Ignore individual brand sync failures and continue
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
