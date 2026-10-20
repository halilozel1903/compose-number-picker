package io.github.halilozel1903.numberpicker.wearsample

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay

/**
 * README screenshot scenes, opened with `--es scene <id>`. Each opens one picker screen with fixed demo values
 * (this is a UI library; no live data is involved). [ReportSceneReady] logs `SCENE_READY <id>` once the wheels
 * are laid out and have taken focus; `scripts/screenshots.sh` waits for that line before it captures.
 */
enum class Scene(val id: String, val screen: Screen) {
    Number("number", Screen.Number),
    Time("time", Screen.Time),
    ;

    companion object {
        const val TAG = "PickerScene"

        fun from(id: String?): Scene? = entries.firstOrNull { it.id == id }
    }
}

@Composable
fun ReportSceneReady(scene: Scene?) {
    if (scene == null) return
    LaunchedEffect(scene) {
        withFrameNanos { }
        delay(2_000)
        withFrameNanos { }
        Log.i(Scene.TAG, "SCENE_READY ${scene.id}")
    }
}
