package com.moviebooking.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.moviebooking.app.databinding.ActivityProfileBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var adapter: BookingHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtUserEmail.text = FirebaseHelper.getCurrentUserEmail() ?: "anonymous@cinepass.com"
        FirebaseHelper.getCurrentUserName { name ->
            binding.txtUserName.text = name ?: "CinePass User"
        }

        setupHistoryRecyclerView()
        loadBookingHistory()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLogout.setOnClickListener {
            FirebaseHelper.logoutUser()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun setupHistoryRecyclerView() {
        binding.rvBookingHistory.layoutManager = LinearLayoutManager(this)
    }

    private fun loadBookingHistory() {
        FirebaseHelper.getBookings { history ->
            if (history.isEmpty()) {
                binding.txtNoBookings.visibility = View.VISIBLE
                binding.rvBookingHistory.visibility = View.GONE
            } else {
                binding.txtNoBookings.visibility = View.GONE
                binding.rvBookingHistory.visibility = View.VISIBLE
                adapter = BookingHistoryAdapter(history)
                binding.rvBookingHistory.adapter = adapter
            }
        }
    }

    private fun Int.dpToPx(): Int {
        val density = resources.displayMetrics.density
        return (this * density).toInt()
    }

    inner class BookingHistoryAdapter(private val bookings: List<Map<String, Any>>) :
        RecyclerView.Adapter<BookingHistoryAdapter.HistoryViewHolder>() {

        inner class HistoryViewHolder(container: androidx.cardview.widget.CardView) : RecyclerView.ViewHolder(container) {
            val txtMovieName: TextView
            val txtBookingDetails: TextView
            val txtAmount: TextView

            init {
                container.apply {
                    val margin = 8.dpToPx()
                    val params = ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, margin, 0, margin)
                    }
                    layoutParams = params
                    radius = 8.dpToPx().toFloat()
                    elevation = 2.dpToPx().toFloat()
                    setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface))
                }

                val rootLayout = LinearLayout(container.context).apply {
                    orientation = LinearLayout.VERTICAL
                    val pad = 16.dpToPx()
                    setPadding(pad, pad, pad, pad)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                txtMovieName = TextView(container.context).apply {
                    textSize = 16f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                }

                txtBookingDetails = TextView(container.context).apply {
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    setPadding(0, 4.dpToPx(), 0, 0)
                }

                txtAmount = TextView(container.context).apply {
                    textSize = 14f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.primary))
                    setPadding(0, 8.dpToPx(), 0, 0)
                }

                rootLayout.addView(txtMovieName)
                rootLayout.addView(txtBookingDetails)
                rootLayout.addView(txtAmount)
                container.addView(rootLayout)
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
            val cardView = androidx.cardview.widget.CardView(parent.context)
            return HistoryViewHolder(cardView)
        }

        override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
            val booking = bookings[position]
            val movieName = booking["movieName"] as? String ?: "Movie"
            val bookingId = booking["bookingId"] as? String ?: ""
            val seatsList = booking["seats"] as? String ?: ""
            val count = booking["ticketsCount"] as? Int ?: 0
            val amount = booking["amount"] as? Double ?: 0.0
            val timestamp = booking["timestamp"] as? Long ?: 0L

            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestamp))

            holder.txtMovieName.text = movieName
            holder.txtBookingDetails.text = "Booking ID: $bookingId\nSeats: $seatsList ($count Tickets)\nDate: $dateStr"
            holder.txtAmount.text = "Paid: Rs. ${amount.toInt()}"
        }

        override fun getItemCount(): Int = bookings.size
    }
}
