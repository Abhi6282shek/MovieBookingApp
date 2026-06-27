package com.moviebooking.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.moviebooking.app.databinding.ActivityPaymentBinding

class PaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentBinding
    private var movieTitle: String = ""
    private var seats: String = ""
    private var ticketsCount: Int = 0
    private var pricePerTicket: Double = 0.0
    private var subtotal: Double = 0.0
    private var taxes: Double = 0.0
    private var totalPayable: Double = 0.0

    private val UPI_PAYMENT_REQUEST_CODE = 4321

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        movieTitle = intent.getStringExtra("movie_title") ?: "Movie"
        seats = intent.getStringExtra("selected_seats") ?: ""
        ticketsCount = intent.getIntExtra("tickets_count", 0)
        pricePerTicket = intent.getDoubleExtra("price_per_ticket", 200.0)

        calculatePrices()
        populateUI()
        setupListeners()
    }

    private fun calculatePrices() {
        subtotal = ticketsCount * pricePerTicket
        taxes = subtotal * 0.18
        totalPayable = subtotal + taxes
    }

    private fun populateUI() {
        binding.txtSummaryMovieName.text = movieTitle
        binding.txtSummarySeats.text = seats
        binding.txtSummaryTicketsCount.text = ticketsCount.toString()

        binding.txtSubtotal.text = "Rs. ${subtotal.toInt()}"
        binding.txtTaxFees.text = "Rs. ${taxes.toInt()}"
        binding.txtTotalPayable.text = "Rs. ${totalPayable.toInt()}"
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnGPay.setOnClickListener {
            payUsingUPI("com.google.android.apps.nbu.paisa.user")
        }

        binding.btnPhonePe.setOnClickListener {
            payUsingUPI("com.phonepe.app")
        }

        binding.btnPaytm.setOnClickListener {
            payUsingUPI("net.one97.paytm")
        }
    }

    private fun payUsingUPI(packageName: String) {
        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", "cinepass@upi")
            .appendQueryParameter("pn", "CinePass Cinema")
            .appendQueryParameter("mc", "5812")
            .appendQueryParameter("tr", "TXN-${System.currentTimeMillis()}")
            .appendQueryParameter("tn", "CinePass Tickets: $movieTitle")
            .appendQueryParameter("am", String.format("%.2f", totalPayable))
            .appendQueryParameter("cu", "INR")
            .build()

        val intent = Intent(Intent.ACTION_VIEW, upiUri)
        intent.setPackage(packageName)

        try {
            startActivityForResult(intent, UPI_PAYMENT_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Selected UPI App not found. Launching Mock payment simulator...", Toast.LENGTH_SHORT).show()
            simulateMockPayment()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UPI_PAYMENT_REQUEST_CODE) {
            val responseText = data?.getStringExtra("response")
            
            // Extract whether UPI response confirms success
            val isSuccess = responseText != null && (
                responseText.contains("Status=Success", ignoreCase = true) || 
                responseText.contains("Status=SUCCESS", ignoreCase = true) ||
                responseText.contains("SUCCESS", ignoreCase = true)
            )

            if (isSuccess) {
                saveBooking()
            } else {
                Toast.makeText(this, "Payment Cancelled or Failed. Please try again.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun simulateMockPayment() {
        Handler(Looper.getMainLooper()).postDelayed({
            saveBooking()
        }, 1500)
    }

    private fun saveBooking() {
        FirebaseHelper.addBooking(movieTitle, seats, ticketsCount, totalPayable) { success, bookingId ->
            if (success && bookingId != null) {
                Toast.makeText(this, "Payment Successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, BookingSuccessActivity::class.java).apply {
                    putExtra("booking_id", bookingId)
                    putExtra("movie_title", movieTitle)
                    putExtra("seats", seats)
                    putExtra("total_amount", totalPayable)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Failed to save booking history.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
