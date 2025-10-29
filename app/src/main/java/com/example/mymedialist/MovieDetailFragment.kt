package com.example.mymedialist

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.squareup.picasso.Picasso
import com.example.mymedialist.data.Movie
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class MovieDetailFragment : Fragment() {
    private var movie: Movie? = null
    private var onEditClick: ((Movie) -> Unit)? = null
    private var onDeleteClick: ((Movie) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                movie = it.getParcelable(ARG_MOVIE, Movie::class.java)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.movie_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        movie?.let { setupViews(view, it) }
    }

    private fun setupViews(view: View, movie: Movie) {
        val ivClose: ImageView = view.findViewById(R.id.iv_close)
        val ivPosterLarge: ImageView = view.findViewById(R.id.iv_movie_poster_large)
        val tvTitle: TextView = view.findViewById(R.id.tv_movie_title)
        val tvGenre: TextView = view.findViewById(R.id.tv_movie_genre)
        val tvYear: TextView = view.findViewById(R.id.tv_movie_year)
        val ratingBar: RatingBar = view.findViewById(R.id.rating_bar)
        val chipStatus: Chip = view.findViewById(R.id.chip_status)
        val tvDescription: TextView = view.findViewById(R.id.tv_movie_description)
        val tvPersonalReview: TextView = view.findViewById(R.id.tv_personal_review)
        val btnEdit: MaterialButton = view.findViewById(R.id.btn_edit)
        val btnDelete: MaterialButton = view.findViewById(R.id.btn_delete)

        // Bind data
        tvTitle.text = movie.title
        tvGenre.text = movie.genre.joinToString(", ")
        tvYear.text = movie.year?.toString() ?: "N/A"
        ratingBar.rating = movie.rating ?: 0f
        chipStatus.text = getStatusText(movie)
        tvDescription.text = movie.description.ifEmpty { "No description" }
        tvPersonalReview.text = movie.personalReview?.ifEmpty { "No review yet" } ?: "No review yet"

        // Load image
        if (movie.imageURL.isNotEmpty()) {
            Picasso.get()
                .load(movie.imageURL)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivPosterLarge)
        } else {
            ivPosterLarge.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Set status chip color
        updateStatusChipColor(chipStatus, movie)

        // Click listeners
        ivClose.setOnClickListener {
            requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.GONE
            parentFragmentManager.popBackStack()
        }

        btnEdit.setOnClickListener {
            onEditClick?.invoke(movie)
        }

        btnDelete.setOnClickListener {
            onDeleteClick?.invoke(movie)
        }
    }

    private fun getStatusText(movie: Movie): String {
        return if (movie.rating != null && movie.rating > 0) {
            "Completed"
        } else {
            "Plan to Watch"
        }
    }

    private fun updateStatusChipColor(chip: Chip, movie: Movie) {
        val status = getStatusText(movie)
        when (status) {
            "Completed" -> {
                chip.setChipBackgroundColorResource(android.R.color.holo_green_light)
            }
            "Plan to Watch" -> {
                chip.setChipBackgroundColorResource(android.R.color.holo_blue_light)
            }
        }
    }

    fun setCallbacks(
        onEdit: (Movie) -> Unit,
        onDelete: (Movie) -> Unit
    ) {
        this.onEditClick = onEdit
        this.onDeleteClick = onDelete
    }

    companion object {
        private const val ARG_MOVIE = "movie"

        fun newInstance(
            movie: Movie,
            onEdit: (Movie) -> Unit,
            onDelete: (Movie) -> Unit
        ): MovieDetailFragment {
            return MovieDetailFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_MOVIE, movie)
                }
                setCallbacks(onEdit, onDelete)
            }
        }
    }
}