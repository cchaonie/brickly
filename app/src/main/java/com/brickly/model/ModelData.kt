package com.brickly.model

import kotlinx.serialization.Serializable

@Serializable
data class ModelData(
    val slug: String,
    val name: String,
    val brickCount: Int,
    val bricks: List<BrickData>
)

@Serializable
data class BrickData(
    val x: Float,
    val y: Float,
    val z: Float,
    val color: String
)

@Serializable
data class ModelList(
    val models: List<ModelData>
)
