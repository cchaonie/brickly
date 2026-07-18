package com.brickly

import com.google.android.filament.Engine
import com.google.android.filament.Scene
import com.google.android.filament.View

class FilamentHolder {
    val engine: Engine = Engine.create()
    val scene: Scene = engine.createScene()
    val view: View = engine.createView()

    init {
        view.scene = scene
    }

    fun destroy() {
        engine.destroyView(view)
        engine.destroyScene(scene)
        engine.destroy()
    }
}
