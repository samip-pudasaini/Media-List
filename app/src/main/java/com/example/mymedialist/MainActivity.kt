package com.example.mymedialist

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mymedialist.data.Movie
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var searchView: SearchView
    private lateinit var btnAll: MaterialButton
    private lateinit var btnPlanToWatch: MaterialButton
    private lateinit var btnCompleted: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var addBtn: FloatingActionButton
    //for dummy data
    // private lateinit var btn_upload_dummy_data: FloatingActionButton
    private lateinit var mainContent: View
    private lateinit var fragmentContainer: View

    private lateinit var adapter: MovieAdapter
    private lateinit var repository: MediaRepository

    private var allMovies: List<Movie> = emptyList()
    private var currentFilter = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = MediaRepository()

        initializeViews()
        setupRecyclerView()
        setupListeners()
        observeMovies()

        /*
        // Upload dummy data only once
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        if (!prefs.getBoolean("dummy_data_uploaded", false)) {
            DummyData.addDummyMovies(repository)
            prefs.edit().putBoolean("dummy_data_uploaded", true).apply()
            Toast.makeText(this, "Loading movies...", Toast.LENGTH_SHORT).show()
        }
         */

        // Set initial filter
        updateFilterButtons()

        // Setup back press handler
        setupBackPressHandler()
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this) {
            if (supportFragmentManager.backStackEntryCount > 0) {
                // Hide fragment container when going back
                fragmentContainer.visibility = View.GONE
                supportFragmentManager.popBackStack()
            } else {
                // Let the system handle the back press (exit app)
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private fun observeMovies() {
        repository.allMovies.observe(this) { movies ->
            allMovies = movies
            applyFilter()
        }
    }

    private fun initializeViews() {
        mainContent = findViewById(R.id.main_content)
        fragmentContainer = findViewById(R.id.fragment_container)
        searchView = findViewById(R.id.search_view)
        btnAll = findViewById(R.id.btn_all)
        btnPlanToWatch = findViewById(R.id.btn_plan_to_watch)
        btnCompleted = findViewById(R.id.btn_completed)
        recyclerView = findViewById(R.id.recycler_view)
        addBtn = findViewById(R.id.add_btn)
       // btn_upload_dummy_data = findViewById(R.id.btn_upload_dummy_data)
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(
            movieList = emptyList(),
            onItemClick = { movie -> openMovieDetail(movie) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        // Filter buttons
        btnAll.setOnClickListener {
            currentFilter = "All"
            updateFilterButtons()
            applyFilter()
        }

        btnPlanToWatch.setOnClickListener {
            currentFilter = "Plan to Watch"
            updateFilterButtons()
            applyFilter()
        }

        btnCompleted.setOnClickListener {
            currentFilter = "Completed"
            updateFilterButtons()
            applyFilter()
        }

        // Search functionality
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                applyFilter()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilter()
                return true
            }
        })

        // Add button
        addBtn.setOnClickListener {
            openAddMovie()
        }

        /*
        // Debug button to upload dummy data
        btn_upload_dummy_data.setOnClickListener {
            DummyData.addDummyMovies(repository)
            Toast.makeText(this, "Uploading dummy data...", Toast.LENGTH_SHORT).show()
        }

         */
    }

    private fun openMovieDetail(movie: Movie) {
        val fragment = MovieDetailFragment.newInstance(
            movie = movie,
            onEdit = { editMovie -> openEditMovie(editMovie) },
            onDelete = { deleteMovie -> showDeleteConfirmation(deleteMovie) }
        )

        // Show fragment container and hide main content
        fragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun openAddMovie() {
        val fragment = AddEditMovieFragment.newInstance(movie = null)

        //showing the fragment
        fragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun openEditMovie(movie: Movie) {
        val fragment = AddEditMovieFragment.newInstance(movie = movie)

        // Fragment container is already visible, just replace
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showDeleteConfirmation(movie: Movie) {
        AlertDialog.Builder(this)
            .setTitle("Delete Movie")
            .setMessage("Are you sure you want to delete '${movie.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                deleteMovie(movie)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteMovie(movie: Movie) {
        // Call repository to delete movie using coroutine
        lifecycleScope.launch {
            val result = repository.deleteMovie(movie.id, movie.title)

            result.onSuccess {
                Toast.makeText(
                    this@MainActivity,
                    "'${movie.title}' deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()

                // Hide fragment container and pop back stack
                fragmentContainer.visibility = View.GONE
                supportFragmentManager.popBackStack()
            }.onFailure { exception ->
                Toast.makeText(
                    this@MainActivity,
                    "Failed to delete: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun applyFilter() {
        val query = searchView.query.toString()
        var filteredList = allMovies

        // Apply status filter
        filteredList = when (currentFilter) {
            "Plan to Watch" -> filteredList.filter {
                it.rating == null || it.rating == 0f
            }
            "Completed" -> filteredList.filter {
                it.rating != null && it.rating > 0
            }
            else -> filteredList
        }

        // Apply search filter
        if (query.isNotEmpty()) {
            filteredList = filteredList.filter { movie ->
                movie.title.contains(query, ignoreCase = true) ||
                        movie.genre.any { it.contains(query, ignoreCase = true) }
            }
        }

        adapter.updateMovies(filteredList)
    }

    private fun updateFilterButtons() {
        // Reset all buttons
        btnAll.isSelected = false
        btnPlanToWatch.isSelected = false
        btnCompleted.isSelected = false

        // Highlight selected button
        when (currentFilter) {
            "All" -> btnAll.isSelected = true
            "Plan to Watch" -> btnPlanToWatch.isSelected = true
            "Completed" -> btnCompleted.isSelected = true
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh filter when returning from add/edit
        applyFilter()
    }
}