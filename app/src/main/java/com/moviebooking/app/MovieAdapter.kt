package com.moviebooking.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.moviebooking.app.databinding.ItemMovieBinding

class MovieAdapter(
    private var movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(private val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) {
            binding.txtTitle.text = movie.title
            binding.txtGenre.text = movie.genre
            binding.txtDurationLang.text = "${movie.duration} • ${movie.language}"
            binding.txtRating.text = movie.rating.toString()

            Glide.with(binding.root.context)
                .load(movie.posterUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(R.drawable.ic_logo)
                .into(binding.imgPoster)

            binding.root.setOnClickListener {
                onMovieClick(movie)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size

    fun updateList(newList: List<Movie>) {
        movies = newList
        notifyDataSetChanged()
    }
}
