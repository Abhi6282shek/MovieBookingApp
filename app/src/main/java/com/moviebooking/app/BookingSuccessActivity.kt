package com.moviebooking.app

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.moviebooking.app.databinding.ActivityBookingSuccessBinding
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve booking details
        val bookingId = intent.getStringExtra("booking_id") ?: "CINE-000000"
        val movieTitle = intent.getStringExtra("movie_title") ?: "Movie Title"
        val seats = intent.getStringExtra("seats") ?: ""
        val totalAmount = intent.getDoubleExtra("total_amount", 0.0)

        // Populate details
        binding.txtBookingId.text = bookingId
        binding.txtSuccessMovieName.text = movieTitle
        binding.txtSuccessSeats.text = seats
        binding.txtSuccessTotalAmount.text = "Rs. ${totalAmount.toInt()}"

        // Set date time to current time
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val now = Date()
        binding.txtSuccessDateTime.text = "${dateFormat.format(now)}, ${timeFormat.format(now)}"

        // Generate QR code
        val qrCodeBitmap = generateQRCodeBitmap(bookingId)
        binding.imgQRCode.setImageBitmap(qrCodeBitmap)

        binding.btnDownload.setOnClickListener {
            // Trigger layout layout binding check
            binding.ticketCard.post {
                downloadTicket()
            }
        }

        binding.btnBackHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun generateQRCodeBitmap(text: String): Bitmap {
        val size = 300
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply { isAntiAlias = false }

        // Background white
        paint.color = Color.WHITE
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)

        // Draw random dark blocks (simulating QR coding pixels)
        paint.color = Color.BLACK
        val gridSize = 15
        val cellSize = size / gridSize

        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                // Corner patterns (top-left, top-right, bottom-left)
                val isTopLeft = row < 5 && col < 5
                val isTopRight = row < 5 && col >= gridSize - 5
                val isBottomLeft = row >= gridSize - 5 && col < 5

                if (isTopLeft || isTopRight || isBottomLeft) {
                    val isOuter = (row == 0 || row == 4 || col == 0 || col == 4) ||
                                  (row == 0 || row == 4 || col == gridSize - 1 || col == gridSize - 5) ||
                                  (row == gridSize - 1 || row == gridSize - 5 || col == 0 || col == 4)
                    
                    val isInner = (row == 2 && col == 2) ||
                                  (row == 2 && col == gridSize - 3) ||
                                  (row == gridSize - 3 && col == 2)

                    if (isOuter || isInner) {
                        canvas.drawRect(
                            (col * cellSize).toFloat(),
                            (row * cellSize).toFloat(),
                            ((col + 1) * cellSize).toFloat(),
                            ((row + 1) * cellSize).toFloat(),
                            paint
                        )
                    }
                } else {
                    val hash = (text.hashCode() + row * 31 + col * 17)
                    if (hash % 3 == 0 || hash % 5 == 0) {
                        canvas.drawRect(
                            (col * cellSize).toFloat(),
                            (row * cellSize).toFloat(),
                            ((col + 1) * cellSize).toFloat(),
                            ((row + 1) * cellSize).toFloat(),
                            paint
                        )
                    }
                }
            }
        }
        return bitmap
    }

    private fun downloadTicket() {
        val cardView = binding.ticketCard
        val bitmap = Bitmap.createBitmap(cardView.width, cardView.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        cardView.draw(canvas)

        val filename = "CinePass_Ticket_${System.currentTimeMillis()}.png"
        try {
            val outStream: OutputStream?
            val resolver = contentResolver

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CinePass")
                }
                val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                outStream = imageUri?.let { resolver.openOutputStream(it) }
            } else {
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
                val myDir = File(imagesDir, "CinePass")
                if (!myDir.exists()) myDir.mkdirs()
                val file = File(myDir, filename)
                outStream = FileOutputStream(file)
            }

            if (outStream != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)
                outStream.flush()
                outStream.close()
                Toast.makeText(this, "Ticket downloaded successfully to Pictures/CinePass!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Error downloading ticket.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Save error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
