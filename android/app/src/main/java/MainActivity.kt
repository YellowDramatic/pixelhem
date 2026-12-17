package org.yellowdramatic.pixelhem

import android.content.ContentResolver
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val session = ViewModelProvider(this)[Session::class.java]
        setContent { PixelHem(session, window) }
    }
}

enum class Step {
    Home,
    Limits,
    Crop,
    Preview,
}

data class Output(val jpg: JpegResult, val preview: Bitmap)

class Session : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCleared() {
        scope.cancel()
    }

    var step by mutableStateOf(Step.Home)
    var photo by mutableStateOf<Bitmap?>(null)
    var result by mutableStateOf<Output?>(null)
    var spec by mutableStateOf(FitSpec(200, 230, 0, 20000))
    val fields = mutableStateListOf("200", "230", "", "20")
    var crop by mutableStateOf(Crop())
    var busy by mutableStateOf(false)
    var message by mutableIntStateOf(0)
    var issue by mutableStateOf<LimitIssue?>(null)
    var saved by mutableStateOf(false)
    var dark by mutableStateOf<Boolean?>(null)

    fun move(to: Step) {
        issue = null
        step = to
        message = 0
        saved = false
        if (to != Step.Preview) result = null
        if (to == Step.Home) {
            photo = null
            crop = Crop()
        }
    }

    fun adjust(next: Crop) {
        val image = photo ?: return
        crop = next.bounded(image.width, image.height, spec.width, spec.height)
        message = 0
    }

    fun edit() {
        try {
            val next = FitSpec.fromInput(fields[0], fields[1], fields[2], fields[3])
            if (next.width != spec.width || next.height != spec.height) crop = Crop()
            spec = next
            move(Step.Crop)
        } catch (e: InvalidLimit) {
            issue = e.issue
        }
    }

    private fun task(error: Int, block: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = 0
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = error
            } catch (_: OutOfMemoryError) {
                message = R.string.memory
            } finally {
                busy = false
            }
        }
    }

    fun load(resolver: ContentResolver, uri: Uri) =
        task(R.string.read_error) {
            val image = withContext(Dispatchers.IO) { readImage(resolver, uri) }
            photo = image
            crop = Crop()
            move(Step.Limits)
        }

    fun preview() =
        task(R.string.encode_error) {
            val image = checkNotNull(photo)
            val target = spec
            val position = crop
            result =
                withContext(Dispatchers.Default) {
                    val jpg =
                        encodeBitmap(image, target, position) { ensureActive() }
                            ?: return@withContext null
                    val options =
                        BitmapFactory.Options().apply {
                            while (
                                maxOf(jpg.width, jpg.height) / inSampleSize.coerceAtLeast(1) > 1200
                            ) inSampleSize = inSampleSize.coerceAtLeast(1) * 2
                        }
                    Output(
                        jpg,
                        checkNotNull(
                            BitmapFactory.decodeByteArray(jpg.bytes, 0, jpg.bytes.size, options)
                        ),
                    )
                }
            if (result == null) message = R.string.no_fit else move(Step.Preview)
        }

    fun save(resolver: ContentResolver, uri: Uri) =
        task(R.string.save_error) {
            saved = false
            val bytes = checkNotNull(result).jpg.bytes
            withContext(Dispatchers.IO) {
                checkNotNull(resolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
            }
            saved = true
        }
}

private fun kb(n: Int) = n.toBigDecimal().movePointLeft(3).stripTrailingZeros().toPlainString()

private val ink = Color(0xFF181815)
private val cream = Color(0xFFFFFDEF)
private val lemon = Color(0xFFFFEA32)
private val heading = FontFamily(Font(R.font.dm_sans, FontWeight.ExtraBold))

@Composable
private fun PixelHem(s: Session, window: android.view.Window) {
    val dark = s.dark ?: isSystemInDarkTheme()
    SideEffect {
        val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
        bars.isAppearanceLightStatusBars = !dark
        bars.isAppearanceLightNavigationBars = !dark
    }
    val colors =
        if (dark)
            darkColorScheme(
                background = ink,
                surface = Color(0xFF262622),
                onSurface = cream,
                onBackground = cream,
                primary = Color(0xFFBDB2FF),
            )
        else
            lightColorScheme(
                background = cream,
                surface = Color.White,
                onBackground = ink,
                onSurface = ink,
                primary = Color(0xFF5142AC),
            )
    val resolver = LocalContext.current.applicationContext.contentResolver
    val contract = ActivityResultContracts.StartActivityForResult()
    val pick =
        rememberLauncherForActivityResult(contract) {
            if (it.resultCode == android.app.Activity.RESULT_OK)
                it.data?.data?.let { uri -> s.load(resolver, uri) }
        }
    val save =
        rememberLauncherForActivityResult(contract) {
            if (it.resultCode == android.app.Activity.RESULT_OK)
                it.data?.data?.let { uri -> s.save(resolver, uri) }
        }
    BackHandler(s.busy || s.step != Step.Home) {
        if (!s.busy) s.move(Step.entries[s.step.ordinal - 1])
    }
    val density = LocalDensity.current
    val widthDp = (LocalWindowInfo.current.containerSize.width / density.density).toInt()
    val compact = stackControls(widthDp, density.fontScale)
    MaterialTheme(colorScheme = colors) {
        var about by rememberSaveable { mutableStateOf(false) }
        if (about) {
            About { about = false }
            return@MaterialTheme
        }
        Scaffold { padding ->
            Column(
                Modifier.padding(padding)
                    .fillMaxWidth()
                    .verticalScroll(key(s.step) { rememberScrollState() })
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(44.dp))
                        Text(
                            stringResource(R.string.app_name),
                            Modifier.weight(1f).padding(8.dp),
                            fontFamily = heading,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        if (!compact) ThemeToggle(s, dark)
                    }
                    if (compact) ThemeToggle(s, dark)
                    key(s.step) {
                        Text(
                            stringResource(
                                when (s.step) {
                                    Step.Home -> R.string.home
                                    Step.Limits -> R.string.limits
                                    Step.Crop -> R.string.editor
                                    Step.Preview -> R.string.check
                                }
                            ),
                            fontFamily = heading,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        if (s.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        if (s.message != 0)
                            Text(
                                stringResource(s.message),
                                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = colors.error,
                            )
                        when (s.step) {
                            Step.Home -> {
                                Image(
                                    painterResource(R.drawable.art),
                                    null,
                                    Modifier.fillMaxWidth().aspectRatio(1.7f),
                                )
                                Text(stringResource(R.string.description))
                                Action(R.string.choose, !s.busy) {
                                    try {
                                        pick.launch(
                                            Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                                addCategory(Intent.CATEGORY_OPENABLE)
                                                type = "image/*"
                                                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                                            }
                                        )
                                    } catch (_: android.content.ActivityNotFoundException) {
                                        s.message = R.string.read_error
                                    }
                                }
                                Text(stringResource(R.string.local))
                                TextButton(onClick = { about = true }, enabled = !s.busy) {
                                    Text(stringResource(R.string.about))
                                }
                            }
                            Step.Limits -> {
                                Image(
                                    checkNotNull(s.photo).asImageBitmap(),
                                    null,
                                    Modifier.height(94.dp),
                                )
                                val labels =
                                    listOf(
                                        R.string.width,
                                        R.string.height,
                                        R.string.minimum,
                                        R.string.maximum,
                                    )
                                val focus = remember { List(4) { FocusRequester() } }
                                val problem = s.issue
                                LaunchedEffect(problem) {
                                    problem?.let { focus[it.field].requestFocus() }
                                }
                                val columns = if (compact) 1 else 2
                                labels.chunked(columns).forEachIndexed { row, pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        pair.forEachIndexed { col, label ->
                                            val i = row * columns + col
                                            val hint =
                                                problem
                                                    ?.takeIf { it.field == i }
                                                    ?.let { limitHint(it, s.fields[3]) }
                                            OutlinedTextField(
                                                s.fields[i],
                                                {
                                                    if (it.length <= 10) {
                                                        s.fields[i] = it
                                                        s.message = 0
                                                        if (
                                                            problem?.field == i ||
                                                                (problem == LimitIssue.RANGE &&
                                                                    i == 3) ||
                                                                (problem == LimitIssue.AREA &&
                                                                    i == 0)
                                                        )
                                                            s.issue = null
                                                    }
                                                },
                                                Modifier.weight(1f)
                                                    .focusRequester(focus[i])
                                                    .semantics { if (hint != null) error(hint) },
                                                enabled = !s.busy,
                                                label = { Text(stringResource(label)) },
                                                isError = hint != null,
                                                supportingText =
                                                    if (hint == null) null
                                                    else {
                                                        {
                                                            Text(
                                                                hint,
                                                                Modifier.semantics {
                                                                    liveRegion =
                                                                        LiveRegionMode.Polite
                                                                },
                                                            )
                                                        }
                                                    },
                                                singleLine = true,
                                                shape = RoundedCornerShape(16.dp),
                                                keyboardOptions =
                                                    KeyboardOptions(
                                                        keyboardType =
                                                            if (i < 2) KeyboardType.Number
                                                            else KeyboardType.Decimal
                                                    ),
                                            )
                                        }
                                    }
                                }
                                Text(stringResource(R.string.units))
                                Action(R.string.editor, !s.busy) { s.edit() }
                                TextButton({ s.move(Step.Home) }, enabled = !s.busy) {
                                    Text(stringResource(R.string.change))
                                }
                            }
                            Step.Crop -> {
                                Editor(s, compact)
                                Action(R.string.preview, !s.busy) { s.preview() }
                                TextButton({ s.move(Step.Limits) }, enabled = !s.busy) {
                                    Text(stringResource(R.string.edit))
                                }
                            }
                            Step.Preview -> {
                                val output = checkNotNull(s.result)
                                Image(
                                    output.preview.asImageBitmap(),
                                    stringResource(R.string.preview),
                                    Modifier.fillMaxWidth().height(300.dp),
                                )
                                Text(
                                    stringResource(
                                        R.string.stats,
                                        s.spec.width,
                                        s.spec.height,
                                        kb(output.jpg.bytes.size),
                                    ),
                                    color = colors.primary,
                                )
                                if (s.saved)
                                    Text(
                                        stringResource(R.string.saved),
                                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                    )
                                Action(R.string.save, !s.busy) {
                                    s.saved = false
                                    try {
                                        save.launch(
                                            Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                                addCategory(Intent.CATEGORY_OPENABLE)
                                                type = "image/jpeg"
                                                putExtra(Intent.EXTRA_TITLE, "PixelHem.jpg")
                                                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                                            }
                                        )
                                    } catch (_: android.content.ActivityNotFoundException) {
                                        s.message = R.string.save_error
                                    }
                                }
                                ActionGroup(compact) {
                                    TextButton({ s.move(Step.Crop) }, enabled = !s.busy) {
                                        Text(stringResource(R.string.editor))
                                    }
                                    TextButton({ s.move(Step.Home) }, enabled = !s.busy) {
                                        Text(stringResource(R.string.again))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Action(label: Int, enabled: Boolean, click: () -> Unit) {
    Button(
        click,
        Modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, ink),
        colors = ButtonDefaults.buttonColors(containerColor = lemon, contentColor = ink),
    ) {
        Text(stringResource(label))
    }
}

@Composable
private fun Editor(s: Session, compact: Boolean) {
    val image = checkNotNull(s.photo)
    val spec = s.spec
    val label = stringResource(R.string.crop_area)
    val position = stringResource(R.string.position, s.crop.x * 100, s.crop.y * 100)
    val directions =
        listOf(
            Triple(Key.DirectionLeft, stringResource(R.string.move_left), -0.05f to 0f),
            Triple(Key.DirectionRight, stringResource(R.string.move_right), 0.05f to 0f),
            Triple(Key.DirectionUp, stringResource(R.string.move_up), 0f to -0.05f),
            Triple(Key.DirectionDown, stringResource(R.string.move_down), 0f to 0.05f),
        )
    fun moveImage(delta: Pair<Float, Float>): Boolean {
        if (s.busy) return false
        val old = s.crop
        s.adjust(old.copy(x = old.x + delta.first, y = old.y + delta.second))
        return old != s.crop
    }
    Text(
        stringResource(
            R.string.target,
            spec.width,
            spec.height,
            kb(spec.minBytes),
            kb(spec.maxBytes),
        )
    )
    Surface(shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                Modifier.heightIn(max = 320.dp)
                    .aspectRatio(spec.width.toFloat() / spec.height)
                    .semantics {
                        contentDescription = label
                        stateDescription = position
                        if (!s.busy)
                            customActions =
                                directions.map { (_, name, delta) ->
                                    CustomAccessibilityAction(name) { moveImage(delta) }
                                }
                    }
                    .onKeyEvent { event ->
                        val direction = directions.firstOrNull { it.first == event.key }
                        direction != null &&
                            event.type == KeyEventType.KeyDown &&
                            moveImage(direction.third)
                    }
                    .focusable(enabled = !s.busy)
                    .clipToBounds()
                    .pointerInput(s.busy) {
                        if (!s.busy)
                            detectTransformGestures { _, pan, zoom, _ ->
                                val c = s.crop
                                s.adjust(
                                    c.copy(
                                        zoom = (c.zoom * zoom).coerceIn(1f, 3f),
                                        x = c.x + pan.x / size.width,
                                        y = c.y + pan.y / size.height,
                                    )
                                )
                            }
                    }
            ) {
                val canvas = drawContext.canvas.nativeCanvas
                canvas.save()
                canvas.scale(size.width / spec.width, size.height / spec.height)
                paintCrop(canvas, image, spec, s.crop)
                canvas.restore()
            }
            Text(stringResource(R.string.drag))
            Text(stringResource(R.string.zoom, s.crop.zoom))
            val zoomLabel = stringResource(R.string.zoom, s.crop.zoom)
            Slider(
                s.crop.zoom,
                { s.adjust(s.crop.copy(zoom = it)) },
                modifier = Modifier.semantics { contentDescription = zoomLabel },
                enabled = !s.busy,
                valueRange = 1f..3f,
            )
            ActionGroup(compact) {
                OutlinedButton({ s.adjust(s.crop.rotated()) }, enabled = !s.busy) {
                    Text(stringResource(R.string.rotate))
                }
                OutlinedButton({ s.adjust(Crop()) }, enabled = !s.busy) {
                    Text(stringResource(R.string.reset))
                }
            }
        }
    }
}

internal fun stackControls(widthDp: Int, fontScale: Float): Boolean =
    widthDp < 350 || widthDp - 36 < 300 * fontScale

@Composable
private fun ActionGroup(compact: Boolean, content: @Composable () -> Unit) {
    if (compact) Column { content() }
    else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}

@Composable
private fun ThemeToggle(session: Session, dark: Boolean) {
    TextButton(onClick = { session.dark = !dark }) {
        Text(stringResource(if (dark) R.string.light else R.string.dark))
    }
}
