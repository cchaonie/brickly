package com.brickly.data.repository

import android.content.Context
import com.brickly.model.ModelData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelRegistry @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var cache: List<ModelData>? = null

    fun loadModels(): List<ModelData> {
        cache?.let { return it }

        val models = mutableListOf<ModelData>()
        val assetManager = context.assets
        try {
            val files = assetManager.list("models") ?: emptyArray()
            for (file in files) {
                if (!file.endsWith(".json")) continue
                try {
                    val inputStream = assetManager.open("models/$file")
                    val content = inputStream.bufferedReader().use { it.readText() }
                    val model = json.decodeFromString<ModelData>(content)
                    models.add(model)
                } catch (_: Exception) {
                    // Skip invalid files
                }
            }
        } catch (_: Exception) {
            // Assets directory issue
        }

        models.sortBy { it.name }
        cache = models.toList()
        return models
    }

    fun getModel(slug: String): ModelData? {
        return loadModels().find { it.slug == slug }
    }

    fun clearCache() {
        cache = null
    }
}
