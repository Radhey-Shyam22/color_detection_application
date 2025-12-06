package com.radiumix.colorpicker

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.FileProvider
import androidx.palette.graphics.Palette
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.chrisbanes.photoview.PhotoView
import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    // UI Components
    private lateinit var toolbar: Toolbar
    private lateinit var imageView: PhotoView
    private lateinit var colorView: View
    private lateinit var hexValue: TextView
    private lateinit var rgbValue: TextView
    private lateinit var hslValue: TextView
    private lateinit var hsvValue: TextView
    private lateinit var btnGallery: Button
    private lateinit var btnCamera: Button
    private lateinit var btnClearHistory: Button
    private lateinit var btnExtractPalette: Button
    private lateinit var btnExportJson: Button
    private lateinit var btnExportImage: Button

    // RecyclerViews
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var paletteRecyclerView: RecyclerView

    // Adapters
    private lateinit var colorHistoryAdapter: ColorHistoryAdapter
    private lateinit var paletteAdapter: PaletteAdapter

    // Data
    private val colorHistory = mutableListOf<ColorInfo>()
    private val paletteColors = mutableListOf<PaletteColor>()

    private var bitmap: Bitmap? = null
    private var photoUri: Uri? = null

    // Gallery picker
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { loadImageFromUri(it) }
    }

    // Camera capture
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoUri?.let { loadImageFromUri(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupToolbar()
        setupRecyclerViews()
        setupClickListeners()
        setupTouchListener()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        imageView = findViewById(R.id.imageView)
        colorView = findViewById(R.id.colorView)
        hexValue = findViewById(R.id.hexValue)
        rgbValue = findViewById(R.id.rgbValue)
        hslValue = findViewById(R.id.hslValue)
        hsvValue = findViewById(R.id.hsvValue)
        btnGallery = findViewById(R.id.btnGallery)
        btnCamera = findViewById(R.id.btnCamera)
        btnClearHistory = findViewById(R.id.btnClearHistory)
        btnExtractPalette = findViewById(R.id.btnExtractPalette)
        btnExportJson = findViewById(R.id.btnExportJson)
        btnExportImage = findViewById(R.id.btnExportImage)
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        paletteRecyclerView = findViewById(R.id.paletteRecyclerView)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
    }

    // Inflate the menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // Handle menu item clicks
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                Toast.makeText(this, "Color Picker Pro v1.0\nDeveloped with ❤️", Toast.LENGTH_LONG).show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_share -> {
                Toast.makeText(this, "Share functionality coming soon!", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_rate -> {
                Toast.makeText(this, "Thank you for your support!", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerViews() {
        // History RecyclerView
        colorHistoryAdapter = ColorHistoryAdapter(
            colors = colorHistory,
            onColorClick = { colorInfo ->
                displayColorInfo(colorInfo)
            },
            onDeleteClick = { position ->
                colorHistoryAdapter.removeAt(position)
                Toast.makeText(this, "Color removed", Toast.LENGTH_SHORT).show()
            }
        )
        historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = colorHistoryAdapter
        }

        // Palette RecyclerView
        paletteAdapter = PaletteAdapter(
            paletteColors = paletteColors,
            onColorClick = { paletteColor ->
                val colorInfo = ColorUtils.createColorInfo(paletteColor.color)
                displayColorInfo(colorInfo)
                addToHistory(colorInfo)
            }
        )
        paletteRecyclerView.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = paletteAdapter
        }
    }

    private fun setupClickListeners() {
        btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnCamera.setOnClickListener {
            openCamera()
        }

        btnClearHistory.setOnClickListener {
            colorHistoryAdapter.clear()
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
        }

        btnExtractPalette.setOnClickListener {
            bitmap?.let {
                extractPalette(it)
            } ?: Toast.makeText(this, "Load an image first", Toast.LENGTH_SHORT).show()
        }

        btnExportJson.setOnClickListener {
            exportAsJson()
        }

        btnExportImage.setOnClickListener {
            exportAsImage()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupTouchListener() {
        imageView.setOnTouchListener { view, event ->
            if (bitmap == null) {
                Toast.makeText(this, "Please load an image first", Toast.LENGTH_SHORT).show()
                return@setOnTouchListener false
            }

            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    pickColorFromTouch(event.x, event.y)
                }
            }
            true
        }
    }

    private fun loadImageFromUri(uri: Uri) {
        try {
            val inputBitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            bitmap = inputBitmap
            imageView.setImageBitmap(inputBitmap)

            Toast.makeText(this, "Image loaded. Tap to pick color!", Toast.LENGTH_SHORT).show()

            // Auto-extract palette
            extractPalette(inputBitmap)
        } catch (e: Exception) {
            Toast.makeText(this, "Error loading image: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCamera() {
        val photoFile = File(externalCacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
        photoUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )
        cameraLauncher.launch(photoUri)
    }

    private fun pickColorFromTouch(touchX: Float, touchY: Float) {
        bitmap?.let { bmp ->
            val drawable = imageView.drawable as? BitmapDrawable ?: return

            val imageMatrix = imageView.imageMatrix
            val values = FloatArray(9)
            imageMatrix.getValues(values)

            val scaleX = values[0]
            val scaleY = values[4]
            val transX = values[2]
            val transY = values[5]

            val bitmapX = ((touchX - transX) / scaleX).toInt()
            val bitmapY = ((touchY - transY) / scaleY).toInt()

            if (bitmapX >= 0 && bitmapX < bmp.width && bitmapY >= 0 && bitmapY < bmp.height) {
                val pixel = bmp.getPixel(bitmapX, bitmapY)
                val colorInfo = ColorUtils.createColorInfo(pixel)

                displayColorInfo(colorInfo)
                addToHistory(colorInfo)
            }
        }
    }

    private fun displayColorInfo(colorInfo: ColorInfo) {
        colorView.setBackgroundColor(colorInfo.color)
        hexValue.text = colorInfo.hex
        rgbValue.text = colorInfo.rgb
        hslValue.text = colorInfo.hsl
        hsvValue.text = colorInfo.hsv
    }

    private fun addToHistory(colorInfo: ColorInfo) {
        if (colorHistory.none { it.hex == colorInfo.hex }) {
            colorHistory.add(0, colorInfo)
            colorHistoryAdapter.notifyItemInserted(0)
            historyRecyclerView.scrollToPosition(0)
        }
    }

    private fun extractPalette(bitmap: Bitmap) {
        Palette.from(bitmap).generate { palette ->
            palette?.let {
                paletteColors.clear()

                it.vibrantSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Vibrant", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                it.lightVibrantSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Light Vibrant", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                it.darkVibrantSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Dark Vibrant", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                it.mutedSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Muted", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                it.lightMutedSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Light Muted", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                it.darkMutedSwatch?.let { swatch ->
                    paletteColors.add(PaletteColor("Dark Muted", swatch.rgb,
                        ColorUtils.rgbToHex(Color.red(swatch.rgb), Color.green(swatch.rgb), Color.blue(swatch.rgb))))
                }

                paletteAdapter.notifyDataSetChanged()
                Toast.makeText(this, "Extracted ${paletteColors.size} palette colors", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun exportAsJson() {
        if (colorHistory.isEmpty()) {
            Toast.makeText(this, "No colors to export", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val colorPalette = ColorPalette(colors = colorHistory)
            val gson = Gson()
            val json = gson.toJson(colorPalette)

            val fileName = "color_palette_${System.currentTimeMillis()}.json"
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                fileName
            )

            file.writeText(json)
            Toast.makeText(this, "Exported to Downloads/$fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportAsImage() {
        if (colorHistory.isEmpty()) {
            Toast.makeText(this, "No colors to export", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val width = 800
            val colorHeight = 100
            val height = colorHistory.size * colorHeight

            val exportBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(exportBitmap)

            colorHistory.forEachIndexed { index, colorInfo ->
                val paint = android.graphics.Paint()
                paint.color = colorInfo.color
                canvas.drawRect(
                    0f,
                    (index * colorHeight).toFloat(),
                    width.toFloat(),
                    ((index + 1) * colorHeight).toFloat(),
                    paint
                )

                val textPaint = android.graphics.Paint()
                textPaint.color = Color.WHITE
                textPaint.textSize = 40f
                textPaint.isAntiAlias = true

                canvas.drawText(
                    colorInfo.hex,
                    20f,
                    (index * colorHeight + 50).toFloat(),
                    textPaint
                )
            }

            val fileName = "color_palette_${System.currentTimeMillis()}.png"
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                fileName
            )

            FileOutputStream(file).use { out ->
                exportBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            Toast.makeText(this, "Exported to Pictures/$fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
