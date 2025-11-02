package com.example.mymedialist

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.example.mymedialist.data.Movie
import com.google.android.material.chip.Chip

class MovieAdapter(
    private var movieList: List<Movie>,
    private val onItemClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPoster: ImageView = itemView.findViewById(R.id.iv_movie_poster)
        val tvTitle: TextView = itemView.findViewById(R.id.tv_movie_title)
        val tvGenre: TextView = itemView.findViewById(R.id.tv_movie_genre)
        val ratingBar: RatingBar = itemView.findViewById(R.id.rating_bar)
        val chipStatus: Chip = itemView.findViewById(R.id.chip_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_list, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movieList[position]

        // Bind data
        holder.tvTitle.text = movie.title
        holder.tvGenre.text = movie.genre.joinToString(", ")
        holder.ratingBar.rating = movie.rating ?: 0f
        holder.chipStatus.text = getStatusText(movie)

        // Load image
        if (movie.imageURL.isNotEmpty()) {
            Picasso.get()
                .load(movie.imageURL)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivPoster)

        } else {
            holder.ivPoster.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Set status chip color
        updateStatusChipColor(holder.chipStatus, movie)

        // Click listener for entire card
        holder.itemView.setOnClickListener {
            onItemClick(movie)
        }
    }

    override fun getItemCount(): Int = movieList.size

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

    @SuppressLint("NotifyDataSetChanged")
    fun updateMovies(newMovies: List<Movie>) {
        movieList = newMovies
        notifyDataSetChanged()
    }
}