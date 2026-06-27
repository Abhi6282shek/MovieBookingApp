package com.moviebooking.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.moviebooking.app.databinding.ActivityMovieDetailBinding

class MovieDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMovieDetailBinding
    private var movie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovieDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        movie = intent.getSerializableExtra("selected_movie") as? Movie

        if (movie != null) {
            populateDetails(movie!!)
        } else {
            finish()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnTrailer.setOnClickListener {
            val movieTitle = movie?.title ?: ""
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(movieTitle)}+official+trailer")
            )
            startActivity(intent)
        }

        binding.btnBookNow.setOnClickListener {
            val intent = Intent(this, SeatSelectionActivity::class.java).apply {
                putExtra("movie_title", movie?.title)
            }
            startActivity(intent)
        }
    }

    private fun populateDetails(movie: Movie) {
        binding.txtMovieTitle.text = movie.title
        binding.txtMovieRating.text = movie.rating.toString()
        binding.txtMovieMetadata.text = "${movie.genre}  |  ${movie.language}  |  ${movie.duration}"
        binding.txtSynopsis.text = movie.description

        Glide.with(this)
            .load(movie.posterUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(R.drawable.ic_logo)
            .into(binding.imgDetailPoster)

        setupCastList(movie.cast)
    }

    private fun setupCastList(cast: List<String>) {
        binding.castContainer.removeAllViews()

        val castImageSize = resources.getDimensionPixelSize(R.dimen.cast_image_size)
        val marginMedium = resources.getDimensionPixelSize(R.dimen.margin_medium)

        for (actorName in cast) {
            val actorLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, marginMedium, 0)
                }
            }

            val avatar = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(castImageSize, castImageSize)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundResource(R.drawable.bg_card)
                setImageResource(android.R.drawable.ic_menu_myplaces)
                setPadding(12, 12, 12, 12)
            }

            val nameText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 0)
                }
                text = actorName
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MovieDetailActivity, R.color.text_secondary))
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                maxWidth = castImageSize + 20
            }

            actorLayout.addView(avatar)
            actorLayout.addView(nameText)
            binding.castContainer.addView(actorLayout)
        }
    }
}
