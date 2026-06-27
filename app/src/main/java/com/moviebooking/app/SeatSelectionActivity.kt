package com.moviebooking.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.moviebooking.app.databinding.ActivitySeatSelectionBinding

class SeatSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeatSelectionBinding
    private lateinit var adapter: SeatAdapter
    private val seatList = mutableListOf<Seat>()
    private val ticketPrice = 200.0
    private var movieTitle: String = "Movie"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeatSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        movieTitle = intent.getStringExtra("movie_title") ?: "Movie"
        binding.txtMovieName.text = movieTitle
        binding.txtDateShowTime.text = "Tomorrow, 7:30 PM"

        setupSeatGrid()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnProceed.setOnClickListener {
            val selected = adapter.getSelectedSeats()
            if (selected.isEmpty()) {
                Toast.makeText(this, "Please select at least one seat to proceed", Toast.LENGTH_SHORT).show()
            } else {
                val seatIds = selected.joinToString(", ") { it.id }
                val totalAmount = selected.size * ticketPrice

                val intent = Intent(this, PaymentActivity::class.java).apply {
                    putExtra("movie_title", movieTitle)
                    putExtra("selected_seats", seatIds)
                    putExtra("tickets_count", selected.size)
                    putExtra("price_per_ticket", ticketPrice)
                    putExtra("total_amount", totalAmount)
                }
                startActivity(intent)
            }
        }
    }

    private fun setupSeatGrid() {
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I")
        val columnsCount = 8

        for (row in rows) {
            for (col in 1..columnsCount) {
                val seatId = "$row$col"
                val status = if ((1..100).random() < 25) {
                    Seat.Status.BOOKED
                } else {
                    Seat.Status.AVAILABLE
                }
                seatList.add(Seat(seatId, row, col, status))
            }
        }

        binding.rvSeats.layoutManager = GridLayoutManager(this, columnsCount)
        adapter = SeatAdapter(seatList) { selectedSeats ->
            if (selectedSeats.isEmpty()) {
                binding.txtSelectedSeats.text = "Seats: None"
                binding.txtTotalPrice.text = "Total: Rs. 0"
            } else {
                val seatNames = selectedSeats.joinToString(", ") { it.id }
                val totalAmount = selectedSeats.size * ticketPrice
                binding.txtSelectedSeats.text = "Seats: $seatNames"
                binding.txtTotalPrice.text = "Total: Rs. ${totalAmount.toInt()}"
            }
        }
        binding.rvSeats.adapter = adapter
    }
}
