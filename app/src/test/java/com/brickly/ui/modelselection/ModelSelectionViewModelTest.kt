package com.brickly.ui.modelselection

import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ModelSelectionViewModelTest {

    @Test
    fun `loadModels returns models from registry`() {
        val models = listOf(
            ModelData("a", "Model A", 10, emptyList()),
            ModelData("b", "Model B", 20, emptyList())
        )
        val registry = mockk<ModelRegistry>()
        every { registry.loadModels() } returns models

        val vm = ModelSelectionViewModel(registry)
        val result = vm.loadModels()

        assertEquals(2, result.size)
        assertEquals("Model A", result[0].name)
    }

    @Test
    fun `loadModels returns empty when registry empty`() {
        val registry = mockk<ModelRegistry>()
        every { registry.loadModels() } returns emptyList()

        val vm = ModelSelectionViewModel(registry)
        val result = vm.loadModels()

        assertTrue(result.isEmpty())
    }
}
