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
import io.ktor.client.statement.readBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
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
            val rawRepoUrl = remoteConfig.getString("car_data_base_url").takeIf { it.isNotBlank() }
                ?: "https://raw.githubusercontent.com/dariusepure/car-specs-dataset/main/"

            val filesDir = applicationContext.filesDir

            val dataDir = File(filesDir, "data")
            if (!dataDir.exists()) dataDir.mkdirs()

            val logosDir = File(filesDir, "logos")
            if (!logosDir.exists()) logosDir.mkdirs()

            // 1. Sync manifest.json by default to both filesDir and filesDir/data
            try {
                val manifestUrl = "${rawRepoUrl.trimEnd('/')}/manifest.json"
                val manifestJsonText = httpClient.get(manifestUrl).bodyAsText()
                if (manifestJsonText.trim().startsWith("{") || manifestJsonText.trim().startsWith("[")) {
                    File(filesDir, "manifest.json").writeText(manifestJsonText, Charsets.UTF_8)
                    File(dataDir, "manifest.json").writeText(manifestJsonText, Charsets.UTF_8)
                }
            } catch (_: Exception) {}

            // 2. Sync index.json by default to both filesDir and filesDir/data
            val indexUrl = "${rawRepoUrl.trimEnd('/')}/index.json"
            val indexJsonText = try {
                httpClient.get(indexUrl).bodyAsText()
            } catch (_: Exception) {
                ""
            }

            if (indexJsonText.trim().startsWith("{")) {
                try {
                    File(filesDir, "index.json").writeText(indexJsonText, Charsets.UTF_8)
                    File(dataDir, "index.json").writeText(indexJsonText, Charsets.UTF_8)
                } catch (_: Exception) {}

                val indexObj = JSONObject(indexJsonText)
                val brandKeys = indexObj.keys()

                while (brandKeys.hasNext()) {
                    val brandSlug = brandKeys.next()
                    val modelsArr = indexObj.optJSONArray(brandSlug) ?: continue

                    // 3. Download brand logo
                    try {
                        val logoUrl = "${rawRepoUrl.trimEnd('/')}/logos/$brandSlug.png"
                        val logoBytes = httpClient.get(logoUrl).readBytes()
                        if (logoBytes.isNotEmpty()) {
                            val targetLogoFile = File(logosDir, "$brandSlug.png")
                            targetLogoFile.writeBytes(logoBytes)
                        }
                    } catch (_: Exception) {}

                    // 4. Download models
                    val brandDir = File(dataDir, brandSlug)
                    if (!brandDir.exists()) brandDir.mkdirs()

                    for (i in 0 until modelsArr.length()) {
                        val item = modelsArr.optJSONObject(i) ?: continue
                        val modelPath = item.optString("path", "")
                        if (modelPath.isBlank()) continue

                        val fileUrl = "${rawRepoUrl.trimEnd('/')}/$modelPath"
                        try {
                            val modelJsonText = httpClient.get(fileUrl).bodyAsText()
                            if (modelJsonText.trim().startsWith("{")) {
                                val targetFileName = modelPath.substringAfterLast("/")
                                val targetFile = File(brandDir, targetFileName)
                                targetFile.writeText(modelJsonText, Charsets.UTF_8)
                            }
                        } catch (_: Exception) {
                            // Ignore individual model sync failures and continue
                        }
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
