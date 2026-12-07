package hmcompose.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import hmcompose.HmTheme
import java.io.File
import kotlin.system.exitProcess
import org.jetbrains.skia.EncodedImageFormat

/**
 * Usage:
 *  - no arguments: the interactive catalog
 *  - `--compare` / `--shell [tabs]`: a phone-sized window with one comparison scene
 *  - `--render <scene> <out.png> [--dark]`: render a scene headlessly at the HarmonyOS emulator's
 *    geometry (1080×2340 px, 3× density, 39vp status bar, 28vp navigation area) for pixel diffs.
 *    Scenes: `compare`, `shell`, `shell2`, `shell4`, `shell5`.
 *  - `--record <scene> <dir> <x,y> [WxH+X+Y]`: tap at device pixel (x, y) — press at 0ms, release at
 *    230ms, as `uitest uiInput click` does on the emulator — and write 60fps frames (optionally cropped)
 *    to <dir>/frame-NNN.png with times.txt, for comparison with `tools/hm-record.py`.
 */
fun main(args: Array<String>) {
    val record = args.indexOf("--record")
    if (record >= 0) {
        val gesture = args[record + 3]
        val points by lazy { gesture.substringAfter(":").split(",").map { it.toFloat() } }
        // "x,y" taps; "drag:x1,y1,x2,y2,ms" drags linearly then releases.
        val path: (Long) -> Offset? = if (gesture.startsWith("drags:")) {
            // "drags:x1,y1,x2,y2,startMs,durMs;…" — several linear drags, each released at its end.
            val segments = gesture.removePrefix("drags:").split(";").map { seg -> seg.split(",").map { it.toFloat() } };
            { ms: Long ->
                segments.firstOrNull { ms >= it[4] && ms <= it[4] + it[5] }?.let { g ->
                    val f = (ms - g[4]) / g[5]
                    Offset(g[0] + (g[2] - g[0]) * f, g[1] + (g[3] - g[1]) * f)
                }
            }
        } else if (gesture.startsWith("drag:")) {
            { ms -> if (ms > points[4]) null else Offset(points[0] + (points[2] - points[0]) * ms / points[4], points[1] + (points[3] - points[1]) * ms / points[4]) }
        } else {
            { ms -> if (ms > 230) null else Offset(points[0], points[1]) }
        }
        val frames = args.indexOf("--frames").takeIf { it >= 0 }?.let { args[it + 1].toInt() } ?: 120
        recordGesture(args[record + 1], File(args[record + 2]), path, args.getOrNull(record + 4)?.takeUnless { it.startsWith("--") }, frames, dark = "--dark" in args)
        exitProcess(0)
    }
    val render = args.indexOf("--render")
    if (render >= 0) {
        renderScene(args[render + 1], File(args[render + 2]), dark = "--dark" in args)
        exitProcess(0)
    }
    val shell = args.indexOf("--shell")
    val compare = "--compare" in args
    application {
        val phone = compare || shell >= 0
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(size = if (phone) DpSize(360.dp, 780.dp) else DpSize(800.dp, 760.dp)),
            title = "HMCompose",
        ) {
            when {
                shell >= 0 -> HmTheme { AppShell(args.getOrNull(shell + 1)?.toIntOrNull() ?: 3) }
                compare -> ComparisonCatalog()
                "--catalog" in args -> Catalog()
                else -> hmcompose.example.gallery.SampleApp()
            }
        }
    }
}

@Composable
private fun Scene(name: String) {
    when {
        name.startsWith("sample") -> {
            // sample[:tab][:Route], e.g. sample:2 or sample:0:Refresh
            val parts = name.split(":")
            val navigator = hmcompose.example.gallery.rememberSampleNavigator()
            parts.getOrNull(2)?.let { r -> androidx.compose.runtime.remember { navigator.push(hmcompose.example.gallery.Route.valueOf(r)); 0 } }
            hmcompose.example.gallery.SampleApp(navigator, parts.getOrNull(1)?.toIntOrNull() ?: 0, if (HmTheme.dark) 2 else 1)
        }
        name == "compare" -> ComparisonCatalog(dark = HmTheme.dark)
        name.startsWith("compare@") -> ComparisonCatalog(name.substringAfter("@").toInt(), HmTheme.dark)
        name == "controls-rtl" -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { ControlsScene() }
        name == "spinner" -> SpinnerScene()
        name == "segments" -> SegmentsScene()
        name == "longlist" -> LongListScene()
        name == "chips" -> ChipsScene()
        name == "pickers" -> PickersScene()
        name == "refresh" -> RefreshScene()
        name == "popups" -> PopupsScene()
        name == "controls" -> ControlsScene()
        name == "charts" -> ChartsScene()
        name == "misc" -> MiscScene()
        name == "navfree" -> NavFreeScene()
        name == "forms" -> FormsScene()
        name == "paging" -> PagingScene()
        name == "hdsnav" -> HdsNavScene()
        name == "glassalign" -> GlassAlignScene()
        name == "segv2" -> SegV2Scene()
        name == "tip" -> TipScene()
        name == "hdstab" -> HdsTabScene()
        name == "hdstab-wide" -> HdsTabScene(wide = true)
        name == "hdsnav-wide" -> HdsNavScene(wide = true)
        name == "toggles" -> TogglesScene()
        name == "navpush" -> NavPushScene()
        name == "navpush-pop" -> NavPushScene(pushed = true)
        name.startsWith("appdialogs-") -> AppDialogsScene(name.removePrefix("appdialogs-"))
        name == "navfree-search" -> NavFreeScene(initialQuery = "wifi")
        name == "inputs" -> InputsScene()
        name == "inputs-menu" -> InputsScene(menu = true)
        name == "inputs-tapmenu" -> InputsScene(tapToOpen = true)
        name.startsWith("overlay-") -> OverlaysScene(name.removePrefix("overlay-"))
        name == "shellmini" -> AppShell(mini = true)
        name.startsWith("shell") -> AppShell(name.removePrefix("shell").toIntOrNull() ?: 3)
        else -> error("Unknown scene $name")
    }
}

private fun renderScene(name: String, out: File, dark: Boolean) {
    ImageComposeScene(width = 1080, height = 2340, density = Density(3f)).use { scene ->
        scene.setContent {
            HmTheme(dark = dark) {
                // Status bar and navigation-indicator areas show the (white) window background.
                Box(Modifier.fillMaxSize().background(if (dark) Color.Black else Color.White).padding(top = 39.dp, bottom = 28.dp)) {
                    Scene(name)
                }
            }
        }
        // Let resources load and animations settle.
        var image = scene.render(0)
        for (frame in 1..90) image = scene.render(frame * 16_666_667L)
        out.parentFile?.mkdirs()
        out.writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
        println(out)
    }
}

@OptIn(androidx.compose.ui.InternalComposeUiApi::class)
private fun recordGesture(name: String, dir: File, path: (Long) -> Offset?, crop: String?, frames: Int, dark: Boolean = false) {
    dir.mkdirs()
    val rect = crop?.let {
        val (w, rest) = it.split("x"); val (h, cx, cy) = rest.split("+")
        org.jetbrains.skia.IRect.makeXYWH(cx.toInt(), cy.toInt(), w.toInt(), h.toInt())
    }
    ImageComposeScene(width = 1080, height = 2340, density = Density(3f)).use { scene ->
        scene.setContent {
            HmTheme(dark = dark) {
                Box(Modifier.fillMaxSize().background(if (dark) Color.Black else Color.White).padding(top = 39.dp, bottom = 28.dp)) { Scene(name) }
            }
        }
        val frame = 16_666_667L
        var t = 0L
        repeat(90) { scene.render(t); t += frame }
        val start = t
        val times = StringBuilder()
        var down: Offset? = null
        for (i in 0 until frames) {
            val now = start + i * frame
            val ms = (now - start) / 1_000_000
            val at = path(ms)
            when {
                at != null && down == null -> scene.sendPointerEvent(PointerEventType.Press, at, timeMillis = ms, type = PointerType.Touch)
                at != null -> scene.sendPointerEvent(PointerEventType.Move, at, timeMillis = ms, type = PointerType.Touch)
                down != null -> scene.sendPointerEvent(PointerEventType.Release, down, timeMillis = ms, type = PointerType.Touch)
            }
            down = at
            val image = scene.render(now)
            val out = if (rect == null) image else {
                val surface = org.jetbrains.skia.Surface.makeRasterN32Premul(rect.width, rect.height)
                surface.canvas.drawImageRect(image, org.jetbrains.skia.Rect.makeXYWH(rect.left.toFloat(), rect.top.toFloat(), rect.width.toFloat(), rect.height.toFloat()), org.jetbrains.skia.Rect.makeWH(rect.width.toFloat(), rect.height.toFloat()))
                surface.makeImageSnapshot()
            }
            File(dir, "frame-%03d.png".format(i)).writeBytes(checkNotNull(out.encodeToData(EncodedImageFormat.PNG)).bytes)
            times.append(ms).append('\n')
        }
        File(dir, "times.txt").writeText(times.toString())
        println(dir)
    }
}
