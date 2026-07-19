package com.brickly

import com.google.android.filament.Engine
import com.google.android.filament.Filament
import com.google.android.filament.Scene
import com.google.android.filament.View

class FilamentHolder {
    init {
        Filament.init()
    }

    private val engine: Engine = Engine.create()
    private val scene: Scene = engine.createScene()
    private val view: View = engine.createView()
    private var isDestroyed = false

    init {
        view.scene = scene
    }

    fun getEngine(): Engine = engine
    fun getScene(): Scene = scene
    fun getView(): View = view

    fun destroy() {
        if (isDestroyed) return
        isDestroyed = true
        engine.destroyView(view)
        engine.destroyScene(scene)
        engine.destroy()
    }
}
