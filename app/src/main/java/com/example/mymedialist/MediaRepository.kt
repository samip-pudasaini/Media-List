package com.example.mymedialist

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mymedialist.data.Movie
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class MediaRepository {
    val database = FirebaseDatabase.getInstance("https://medialist-a8595-default-rtdb.asia-southeast1.firebasedatabase.app/")
    val movieRef = database.getReference("movies")

    private val _allMovies = MutableLiveData<List<Movie>>()
    val allMovies: LiveData<List<Movie>> = _allMovies

    init {
        //Firebase change listeners
        movieRef.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot  : DataSnapshot) {
                val list = mutableListOf<Movie>()
                for (child in snapshot.children) {
                    val movie = child.getValue(Movie::class.java)
                    movie?.let { list.add(it) }
                }
                _allMovies.value = list
            }

            override fun onCancelled(error: DatabaseError) {
                _allMovies.value = emptyList()
            }
        })
    }

    suspend fun addMovie(movie: Movie): Result<String> {
        return try {
            movieRef.child(movie.id).setValue(movie).await()
            Log.d("add", "Added movie: ${movie.title}")
            Result.success(movie.id)
        } catch (e: Exception){
            Log.e("add", "Error adding movie: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun updateMovie(movie: Movie): Result<Unit> {
        return try {
            movieRef.child(movie.id).setValue(movie).await()
            Log.d("update", "Updated movie: ${movie.title}")
            Result.success(Unit)
        } catch (e : Exception){
            Log.e("update", "Error updating movie: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteMovie(id: String, title: String): Result<Unit> {
        return try {
            movieRef.child(id).removeValue().await()
            Log.d("delete", "Deleted movie: $title")
            Result.success(Unit)
        } catch (e : Exception){
            Log.e("update", "Error updating movie: ${e.message}")
            Result.failure(e)
        }
    }

    fun getMoviesByGenre(genre: String): LiveData<List<Movie>> {
        val filteredMovies = MutableLiveData<List<Movie>>()

        allMovies.observeForever { movieList ->
            filteredMovies.value = movieList.filter { movie ->
                movie.genre.any {it.equals(genre, ignoreCase = true)}
            }
        }
        return filteredMovies
    }

    fun getMoviesByRating(): LiveData<List<Movie>>{
        val sortedMovies = MutableLiveData<List<Movie>>()

        allMovies.observeForever { movieList ->
            sortedMovies.value =  movieList.sortedByDescending { it.rating ?: 0f}
        }
        return sortedMovies
    }
}