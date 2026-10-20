package io.github.halilozel1903.numberpicker.wearsample

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.MaterialTheme

/**
 * Wear OS pickers turned with the crown: a number wheel, a time picker and a date picker. Values are generic demo
 * values. `scripts/screenshots.sh` starts it with `--es scene <number|time>` to open one screen (see [Scene]).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scene = Scene.from(intent.getStringExtra(EXTRA_SCENE))
        if (scene != null) {
            // Keeps the watch from dimming into ambient mode while screenshots are taken.
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        setContent {
            MaterialTheme(colorScheme = PickerColors) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    WearSampleApp(startScreen = scene?.screen)
                    ReportSceneReady(scene)
                }
            }
        }
    }

    companion object {
        const val EXTRA_SCENE = "scene"
    }
}
