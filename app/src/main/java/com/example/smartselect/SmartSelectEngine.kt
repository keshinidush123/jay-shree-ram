package com.example.smartselect

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Patterns
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs

@Immutable
data class SmartDetectedItem(
  val label: String,
  val category: String,
  val copyableValue: String,
)

@Immutable
data class SmartSelectAnalysis(
  val detectedSubject: String,
  val contentType: String,
  val extractedText: String,
  val detectedItems: List<SmartDetectedItem>,
  val paletteColors: List<Long>,
  val widthPx: Int,
  val heightPx: Int,
)

sealed interface SmartSelectState {
  data object Idle : SmartSelectState
  data object Analyzing : SmartSelectState
  data class Success(val result: SmartSelectAnalysis) : SmartSelectState
  data class Error(val message: String) : SmartSelectState
}

class SmartSelectEngine {

  private val textRecognizer by lazy {
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  }

  private val barcodeScanner by lazy {
    BarcodeScanning.getClient()
  }

  suspend fun analyzeSelectedRegion(bitmap: Bitmap): SmartSelectAnalysis {
    val prepared = downscaleIfNeeded(bitmap, maxDim = 1600)
    val image = InputImage.fromBitmap(prepared, 0)

    val recognizedText = runCatching {
      awaitTask(textRecognizer.process(image))
    }.getOrNull()

    val barcodes = runCatching {
      awaitTask(barcodeScanner.process(image))
    }.getOrElse { emptyList() }

    val rawText = recognizedText?.text?.trim().orEmpty()
    val qrValues = barcodes.mapNotNull { code ->
      code.rawValue?.trim()?.takeIf { it.isNotBlank() }
    }.distinct()

    val combinedText = buildString {
      if (rawText.isNotBlank()) append(rawText)
      if (qrValues.isNotEmpty()) {
        if (isNotEmpty()) append("\n\n")
        append(qrValues.joinToString("\n"))
      }
    }.trim()

    val items = buildDetectedItems(rawText, qrValues)
    val palette = withContext(Dispatchers.Default) { extractDominantPalette(prepared) }

    val contentType = when {
      qrValues.isNotEmpty() && rawText.isBlank() -> "QR / CODE"
      rawText.isNotBlank() && qrValues.isNotEmpty() -> "TEXT + QR"
      rawText.isNotBlank() -> "TEXT CAPTURE"
      else -> "IMAGE CROP"
    }

    val lineCount = rawText.lines().count { it.isNotBlank() }
    val wordCount = rawText.split(Regex("\\s+")).count { it.isNotBlank() }
    val subject = when {
      qrValues.isNotEmpty() -> "Found ${qrValues.size} QR/Barcode & $wordCount words"
      rawText.isNotBlank() -> "Extracted $wordCount words across $lineCount lines"
      else -> "Visual crop (${bitmap.width} × ${bitmap.height} px) — ready to save or share"
    }

    return SmartSelectAnalysis(
      detectedSubject = subject,
      contentType = contentType,
      extractedText = combinedText,
      detectedItems = items,
      paletteColors = palette,
      widthPx = bitmap.width,
      heightPx = bitmap.height,
    )
  }

  private fun buildDetectedItems(rawText: String, qrValues: List<String>): List<SmartDetectedItem> {
    val result = mutableListOf<SmartDetectedItem>()
    val seen = hashSetOf<String>()

    fun addItem(label: String, category: String, value: String) {
      val clean = value.trim()
      if (clean.isNotBlank() && seen.add(clean)) {
        result.add(SmartDetectedItem(label = label, category = category, copyableValue = clean))
      }
    }

    qrValues.forEachIndexed { idx, qr ->
      addItem(label = "QR #${idx + 1}", category = "QR", value = qr)
    }

    if (rawText.isNotBlank()) {
      val urlMatcher = Patterns.WEB_URL.matcher(rawText)
      while (urlMatcher.find()) {
        val url = urlMatcher.group().orEmpty()
        if (url.length >= 5) addItem("Link", "URL", url)
      }

      val emailMatcher = Patterns.EMAIL_ADDRESS.matcher(rawText)
      while (emailMatcher.find()) {
        addItem("Email", "EMAIL", emailMatcher.group().orEmpty())
      }

      Regex("\\+?\\d[\\d\\s\\-()]{6,15}\\d").findAll(rawText).forEach { match ->
        val phone = match.value.trim()
        if (phone.count { it.isDigit() } in 7..15) {
          addItem("Phone", "PHONE", phone)
        }
      }

      Regex("\\b\\d{4,8}\\b").findAll(rawText).take(3).forEach { match ->
        addItem("Code", "NUMBER", match.value)
      }

      rawText.lines()
        .map { it.trim() }
        .filter { it.length >= 2 }
        .take(6)
        .forEach { line ->
          addItem("Line", "TEXT", line)
        }
    }

    return result.take(10)
  }

  private suspend fun <T> awaitTask(task: com.google.android.gms.tasks.Task<T>): T =
    suspendCancellableCoroutine { cont ->
      task
        .addOnSuccessListener { result ->
          if (cont.isActive) cont.resume(result)
        }
        .addOnFailureListener { exc ->
          if (cont.isActive) cont.resumeWithException(exc)
        }
        .addOnCanceledListener {
          cont.cancel()
        }
    }

  private fun downscaleIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
    val w = source.width
    val h = source.height
    if (w <= maxDim && h <= maxDim) return source
    val ratio = minOf(maxDim.toFloat() / w.coerceAtLeast(1), maxDim.toFloat() / h.coerceAtLeast(1))
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, targetW, targetH, true)
  }
}

fun extractDominantPalette(bitmap: Bitmap): List<Long> {
  val sampleW = 24
  val sampleH = 24
  val scaled = Bitmap.createScaledBitmap(bitmap, sampleW, sampleH, true)
  val buckets = LinkedHashMap<Int, Int>()

  for (y in 0 until sampleH) {
    for (x in 0 until sampleW) {
      val pixel = scaled.getPixel(x, y)
      if (Color.alpha(pixel) < 128) continue
      val r = (Color.red(pixel) / 28) * 28
      val g = (Color.green(pixel) / 28) * 28
      val b = (Color.blue(pixel) / 28) * 28
      val quantized = Color.rgb(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
      buckets[quantized] = (buckets[quantized] ?: 0) + 1
    }
  }
  if (!scaled.isRecycled && scaled != bitmap) scaled.recycle()

  val sorted = buckets.entries.sortedByDescending { it.value }.map { it.key }
  val chosen = mutableListOf<Int>()
  for (c in sorted) {
    val distinct = chosen.none { existing ->
      abs(Color.red(existing) - Color.red(c)) +
        abs(Color.green(existing) - Color.green(c)) +
        abs(Color.blue(existing) - Color.blue(c)) < 75
    }
    if (distinct) {
      chosen.add(c)
      if (chosen.size >= 5) break
    }
  }
  if (chosen.isEmpty()) {
    chosen.addAll(listOf(0xFF56E0E0.toInt(), 0xFFB79CFF.toInt(), 0xFFFF8E72.toInt()))
  }
  return chosen.map { (it.toLong() and 0xFFFFFFFFL) }
}

object SmartSelectMediaHelper {

  fun applyShapeMaskIfNeeded(source: Bitmap, circular: Boolean, rounded: Boolean): Bitmap {
    if (!circular && !rounded) return source
    val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rect = RectF(0f, 0f, source.width.toFloat(), source.height.toFloat())
    val path = Path().apply {
      if (circular) {
        addOval(rect, Path.Direction.CW)
      } else {
        val radius = minOf(rect.width(), rect.height()) * 0.10f
        addRoundRect(rect, radius, radius, Path.Direction.CW)
      }
    }
    canvas.clipPath(path)
    canvas.drawBitmap(source, 0f, 0f, paint)
    return out
  }

  suspend fun saveScreenshotToGallery(
    context: Context,
    bitmap: Bitmap,
    circular: Boolean = false,
    rounded: Boolean = false,
  ): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val finalBitmap = applyShapeMaskIfNeeded(bitmap, circular = circular, rounded = rounded)
      val fileName = "LockCraft_Capture_${System.currentTimeMillis()}.png"

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
          put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
          put(MediaStore.Images.Media.MIME_TYPE, "image/png")
          put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LockCraft")
          put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
          ?: throw IllegalStateException("Could not create MediaStore record")
        resolver.openOutputStream(uri)?.use { stream ->
          finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        } ?: throw IllegalStateException("Could not write screenshot")

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        "Saved to Pictures/LockCraft/$fileName"
      } else {
        val dir = File(
          context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
          "LockCraft",
        ).apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
          finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        "Saved screenshot: ${file.name}"
      }
    }
  }

  suspend fun shareScreenshot(
    context: Context,
    bitmap: Bitmap,
    circular: Boolean = false,
    rounded: Boolean = false,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val finalBitmap = applyShapeMaskIfNeeded(bitmap, circular = circular, rounded = rounded)
      val cacheDir = File(context.cacheDir, "shared_captures").apply { mkdirs() }
      cacheDir.listFiles()?.forEach { old ->
        if (System.currentTimeMillis() - old.lastModified() > 60 * 60 * 1000L) {
          old.delete()
        }
      }
      val file = File(cacheDir, "capture_${System.currentTimeMillis()}.png")
      FileOutputStream(file).use { out ->
        finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
      )
      val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(sendIntent, "Share Cropped Screenshot").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
    }
  }

  fun shareExtractedText(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Extracted Text").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }
}
