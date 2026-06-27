package com.moviebooking.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.moviebooking.app.databinding.ItemSeatBinding

class SeatAdapter(
    private val seats: List<Seat>,
    private val onSeatSelectedListener: (List<Seat>) -> Unit
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    private val selectedSeats = mutableListOf<Seat>()

    inner class SeatViewHolder(private val binding: ItemSeatBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(seat: Seat) {
            binding.txtSeatNumber.text = seat.id

            val context = binding.root.context
            when (seat.status) {
                Seat.Status.AVAILABLE -> {
                    binding.txtSeatNumber.setBackgroundResource(R.drawable.bg_seat_available)
                    binding.txtSeatNumber.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                }
                Seat.Status.SELECTED -> {
                    binding.txtSeatNumber.setBackgroundResource(R.drawable.bg_seat_selected)
                    binding.txtSeatNumber.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                }
                Seat.Status.BOOKED -> {
                    binding.txtSeatNumber.setBackgroundResource(R.drawable.bg_seat_booked)
                    binding.txtSeatNumber.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                }
            }

            binding.root.setOnClickListener {
                if (seat.status == Seat.Status.BOOKED) return@setOnClickListener

                if (seat.status == Seat.Status.SELECTED) {
                    seat.status = Seat.Status.AVAILABLE
                    selectedSeats.remove(seat)
                } else {
                    seat.status = Seat.Status.SELECTED
                    selectedSeats.add(seat)
                }
                notifyItemChanged(adapterPosition)
                onSeatSelectedListener(selectedSeats)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val binding = ItemSeatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SeatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        holder.bind(seats[position])
    }

    override fun getItemCount(): Int = seats.size

    fun getSelectedSeats(): List<Seat> = selectedSeats
}
