package pl.mosconidsp

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.mosconidsp.dsp.DspState
import pl.mosconidsp.ui.ChannelsScreen
import pl.mosconidsp.ui.EqScreen
import pl.mosconidsp.ui.MosconiTheme
import pl.mosconidsp.ui.RoutingScreen

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private fun shot(name: String, content: @Composable () -> Unit) {
        compose.setContent { MosconiTheme { Surface { content() } } }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test
    fun routing() = shot("routing") { RoutingScreen(DspState()) {} }

    @Test
    fun eq() = shot("eq") { EqScreen(DspState(), 0, {}) {} }

    @Test
    fun channels() = shot("kanaly") { ChannelsScreen(DspState(), 0, {}) {} }
}
