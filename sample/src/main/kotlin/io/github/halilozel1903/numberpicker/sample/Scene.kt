package io.github.halilozel1903.numberpicker.sample

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay

/**
 * README screenshot scenes, opened with `--es scene <id>`. Each opens one tab of the sample with fixed demo values
 * (no live data is involved: this is a UI library). [ReportSceneReady] logs `SCENE_READY <id>` once the wheels have
 * been laid out and settled; `scripts/screenshots.sh` waits for that line before it captures.
 */
enum class Scene(val id: String, val tab: SampleTab) {
    Time("time", SampleTab.Time),
    Date("date", SampleTab.Date),
    Number("number", SampleTab.Number),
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
        try {
            // Let the first frames run and the wheels settle on their items.
            withFrameNanos { }
            delay(1_500)
            withFrameNanos { }
            Log.i(Scene.TAG, "SCENE_READY ${scene.id}")
        } catch (e: IllegalStateException) {
            Log.e(Scene.TAG, "SCENE_FAILED ${scene.id}: ${e.message}")
        }
    }
}
