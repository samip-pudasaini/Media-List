package com.example.mymedialist

import com.example.mymedialist.data.Movie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DummyData {

    fun addDummyMovies(repository: MediaRepository) {
        val dummyMovies = listOf(
            Movie(
                id = "movie_001",
                title = "The Shawshank Redemption",
                genre = listOf("Drama", "Crime"),
                description = "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BNDE3ODcxYzMtY2YzZC00NmNlLWJiNDMtZDViZWM2MzIxZDYwXkEyXkFqcGdeQXVyNjAwNDUxODI@._V1_SX300.jpg",
                year = 1994,
                rating = 5f,
                personalReview = "An absolute masterpiece! The storytelling is perfect and Morgan Freeman's narration is iconic."
            ),
            Movie(
                id = "movie_002",
                title = "The Dark Knight",
                genre = listOf("Action", "Crime", "Drama"),
                description = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BMTMxNTMwODM0NF5BMl5BanBnXkFtZTcwODAyMTk2Mw@@._V1_SX300.jpg",
                year = 2008,
                rating = 5f,
                personalReview = "Heath Ledger's Joker performance is unforgettable. The best superhero movie ever made!"
            ),
            Movie(
                id = "movie_003",
                title = "Inception",
                genre = listOf("Action", "Sci-Fi", "Thriller"),
                description = "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_SX300.jpg",
                year = 2010,
                rating = 4.5f,
                personalReview = "Mind-bending and visually stunning. Had to watch it twice to fully understand everything!"
            ),
            Movie(
                id = "movie_004",
                title = "Pulp Fiction",
                genre = listOf("Crime", "Drama"),
                description = "The lives of two mob hitmen, a boxer, a gangster and his wife intertwine in four tales of violence and redemption.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BNGNhMDIzZTUtNTBlZi00MTRlLWFjM2ItYzViMjE3YzI5MjljXkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_SX300.jpg",
                year = 1994,
                rating = 4.5f,
                personalReview = "Tarantino at his finest. Non-linear storytelling done perfectly."
            ),
            Movie(
                id = "movie_005",
                title = "Interstellar",
                genre = listOf("Adventure", "Drama", "Sci-Fi"),
                description = "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BZjdkOTU3MDktN2IxOS00OGEyLWFmMjktY2FiMmZkNWIyODZiXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_SX300.jpg",
                year = 2014,
                rating = 5f,
                personalReview = "Emotionally powerful and scientifically fascinating. The docking scene is incredible!"
            ),
            Movie(
                id = "movie_006",
                title = "The Matrix",
                genre = listOf("Action", "Sci-Fi"),
                description = "A computer hacker learns from mysterious rebels about the true nature of his reality and his role in the war against its controllers.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BNzQzOTk3OTAtNDQ0Zi00ZTVkLWI0MTEtMDllZjNkYzNjNTc4L2ltYWdlXkEyXkFqcGdeQXVyNjU0OTQ0OTY@._V1_SX300.jpg",
                year = 1999,
                rating = 4.5f,
                personalReview = "Revolutionary for its time. The action sequences still hold up today."
            ),
            Movie(
                id = "movie_007",
                title = "Forrest Gump",
                genre = listOf("Drama", "Romance"),
                description = "The presidencies of Kennedy and Johnson, the Vietnam War, and other historical events unfold from the perspective of an Alabama man.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BNWIwODRlZTUtY2U3ZS00Yzg1LWJhNzYtMmZiYmEyNmU1NjMzXkEyXkFqcGdeQXVyMTQxNzMzNDI@._V1_SX300.jpg",
                year = 1994,
                rating = 5f,
                personalReview = "Heartwarming and inspiring. Tom Hanks delivers an Oscar-worthy performance."
            ),
            Movie(
                id = "movie_008",
                title = "Parasite",
                genre = listOf("Drama", "Thriller"),
                description = "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BYWZjMjk3ZTItODQ2ZC00NTY5LWE0ZDYtZTI3MjcwN2Q5NTVkXkEyXkFqcGdeQXVyODk4OTc3MTY@._V1_SX300.jpg",
                year = 2019,
                rating = 4.5f,
                personalReview = "Brilliant social commentary. The plot twists kept me on edge throughout."
            ),
            Movie(
                id = "movie_009",
                title = "Dune",
                genre = listOf("Action", "Adventure", "Sci-Fi"),
                description = "Paul Atreides arrives on Arrakis after his father accepts the stewardship of the dangerous planet.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BN2FjNmEyNWMtYzM0ZS00NjIyLTg5YzYtYThlMGVjNzE1OGViXkEyXkFqcGdeQXVyMTkxNjUyNQ@@._V1_SX300.jpg",
                year = 2021,
                rating = 0f,
                personalReview = null
            ),
            Movie(
                id = "movie_010",
                title = "Spider-Man: Across the Spider-Verse",
                genre = listOf("Animation", "Action", "Adventure"),
                description = "Miles Morales catapults across the Multiverse, where he encounters a team of Spider-People charged with protecting its very existence.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BMzI0NmVkMjEtYmY4MS00ZDMxLTlkZmEtMzU4MDQxYTMzMjU2XkEyXkFqcGdeQXVyMzQ0MzA0NTM@._V1_SX300.jpg",
                year = 2023,
                rating = 0f,
                personalReview = null
            ),
            Movie(
                id = "movie_011",
                title = "Oppenheimer",
                genre = listOf("Biography", "Drama", "History"),
                description = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BMDBmYTZjNjUtN2M1MS00MTQ2LTk2ODgtNzc2M2QyZGE5NTVjXkEyXkFqcGdeQXVyNzAwMjU2MTY@._V1_SX300.jpg",
                year = 2023,
                rating = 0f,
                personalReview = null
            ),
            Movie(
                id = "movie_012",
                title = "The Godfather",
                genre = listOf("Crime", "Drama"),
                description = "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.",
                imageURL = "https://m.media-amazon.com/images/M/MV5BM2MyNjYxNmUtYTAwNi00MTYxLWJmNWYtYzZlODY3ZTk3OTFlXkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_SX300.jpg",
                year = 1972,
                rating = 5f,
                personalReview = "The quintessential mob movie. Marlon Brando's performance is legendary."
            )
        )

        // Add movies to Firebase using coroutine
        CoroutineScope(Dispatchers.IO).launch {
            dummyMovies.forEach { movie ->
                repository.addMovie(movie)
            }
        }
    }
}