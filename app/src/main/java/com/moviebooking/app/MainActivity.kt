package com.moviebooking.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.moviebooking.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MovieAdapter
    private var allMovies = listOf<Movie>()
    private var currentTab = "Now Showing"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadMovies()
        setupListeners()
    }

    private fun setupRecyclerView() {
        binding.rvMovies.layoutManager = GridLayoutManager(this, 2)
        adapter = MovieAdapter(emptyList()) { selectedMovie ->
            val intent = Intent(this, MovieDetailActivity::class.java).apply {
                putExtra("selected_movie", selectedMovie)
            }
            startActivity(intent)
        }
        binding.rvMovies.adapter = adapter
    }

    private fun loadMovies() {
        FirebaseHelper.getMovies { moviesList ->
            allMovies = moviesList
            filterMovies()
        }
    }

    private fun setupListeners() {
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterMovies()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.tabNowShowing.setOnClickListener {
            selectTab(binding.tabNowShowing, "Now Showing")
        }

        binding.tabComingSoon.setOnClickListener {
            selectTab(binding.tabComingSoon, "Coming Soon")
        }

        binding.tabTrending.setOnClickListener {
            selectTab(binding.tabTrending, "Trending")
        }
    }

    private fun selectTab(selectedView: TextView, tabName: String) {
        currentTab = tabName

        val inactiveBg = R.drawable.bg_card
        val activeBg = R.drawable.bg_button
        val activeColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tabNowShowing.setBackgroundResource(inactiveBg)
        binding.tabNowShowing.setTextColor(inactiveColor)

        binding.tabComingSoon.setBackgroundResource(inactiveBg)
        binding.tabComingSoon.setTextColor(inactiveColor)

        binding.tabTrending.setBackgroundResource(inactiveBg)
        binding.tabTrending.setTextColor(inactiveColor)

        selectedView.setBackgroundResource(activeBg)
        selectedView.setTextColor(activeColor)

        filterMovies()
    }

    private fun filterMovies() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        var filteredList = allMovies.filter { movie ->
            movie.title.lowercase().contains(query) || movie.genre.lowercase().contains(query)
        }

        filteredList = when (currentTab) {
            "Coming Soon" -> {
                filteredList.filter { it.id == "m3" || it.id == "m4" }
            }
            "Trending" -> {
                filteredList.filter { it.id == "m1" || it.id == "m4" }
            }
            else -> {
                filteredList
            }
        }

        adapter.updateList(filteredList)
    }
}
