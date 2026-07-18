package com.brickly.data.repository

import android.content.Context
import android.content.res.AssetManager
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

class ModelRegistryTest {

    @Test
    fun `loadModels returns empty list when no assets`() {
        val context = mockk<Context>()
        val assetManager = mockk<AssetManager>()
        every { context.assets } returns assetManager
        every { assetManager.list("models") } returns emptyArray()

        val registry = ModelRegistry(context)
        val models = registry.loadModels()

        assertTrue(models.isEmpty())
    }

    @Test
    fun `loadModels parses valid JSON files`() {
        val json = """
            {
                "slug": "test-model",
                "name": "Test Model",
                "brickCount": 5,
                "bricks": [
                    {"x": 0.0, "y": 0.0, "z": 0.0, "color": "#FF0000"},
                    {"x": 1.0, "y": 0.0, "z": 0.0, "color": "#00FF00"}
                ]
            }
        """.trimIndent()

        val context = mockk<Context>()
        val assetManager = mockk<AssetManager>()
        every { context.assets } returns assetManager
        every { assetManager.list("models") } returns arrayOf("test.json")
        every { assetManager.open("models/test.json") } returns ByteArrayInputStream(json.toByteArray())

        val registry = ModelRegistry(context)
        val models = registry.loadModels()

        assertEquals(1, models.size)
        assertEquals("test-model", models[0].slug)
        assertEquals("Test Model", models[0].name)
        assertEquals(5, models[0].brickCount)
        assertEquals(2, models[0].bricks.size)
        assertEquals("#FF0000", models[0].bricks[0].color)
    }

    @Test
    fun `loadModels skips invalid files`() {
        val invalidJson = "not valid json"

        val context = mockk<Context>()
        val assetManager = mockk<AssetManager>()
        every { context.assets } returns assetManager
        every { assetManager.list("models") } returns arrayOf("invalid.json")
        every { assetManager.open("models/invalid.json") } returns ByteArrayInputStream(invalidJson.toByteArray())

        val registry = ModelRegistry(context)
        val models = registry.loadModels()

        assertTrue(models.isEmpty())
    }

    @Test
    fun `getModel returns correct model by slug`() {
        val json = """
            {
                "slug": "my-model",
                "name": "My Model",
                "brickCount": 3,
                "bricks": [{"x": 0.0, "y": 0.0, "z": 0.0, "color": "#FFF"}]
            }
        """.trimIndent()

        val context = mockk<Context>()
        val assetManager = mockk<AssetManager>()
        every { context.assets } returns assetManager
        every { assetManager.list("models") } returns arrayOf("my.json")
        every { assetManager.open("models/my.json") } returns ByteArrayInputStream(json.toByteArray())

        val registry = ModelRegistry(context)
        val model = registry.getModel("my-model")

        assertEquals("my-model", model?.slug)
        assertEquals("My Model", model?.name)
    }

    @Test
    fun `getModel returns null for unknown slug`() {
        val context = mockk<Context>()
        val assetManager = mockk<AssetManager>()
        every { context.assets } returns assetManager
        every { assetManager.list("models") } returns emptyArray()

        val registry = ModelRegistry(context)
        val model = registry.getModel("nonexistent")

        assertEquals(null, model)
    }

}
