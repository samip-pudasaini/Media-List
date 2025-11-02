package com.example.mymedialist

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RatingBar
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mymedialist.data.Movie
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import java.util.UUID

class AddEditMovieFragment : Fragment() {
    private var movie: Movie? = null
    private var repository: MediaRepository? = null
    private var imageUrl: String = ""

    private lateinit var ivAEClose : ImageView
    // Views
    private lateinit var ivMovieImage: ImageView
    private lateinit var btnUploadImage: MaterialButton
    private lateinit var etTitle: TextInputEditText
    private lateinit var etGenre: TextInputEditText
    private lateinit var etYear: TextInputEditText
    private lateinit var etRating: TextInputEditText
    private lateinit var ratingBarInput: RatingBar
    private lateinit var rbPlanToWatch: RadioButton
    private lateinit var rbCompleted: RadioButton
    private lateinit var etDescription: TextInputEditText
    private lateinit var etPersonalReview: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                movie = it.getParcelable(ARG_MOVIE, Movie::class.java)
            } else {
                @Suppress("DEPRECATION")
                movie = it.getParcelable(ARG_MOVIE)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.add_edit_movie, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Handle keyboard properly
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBarInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply bottom padding when keyboard is shown
            v.setPadding(
                systemBarInsets.left,
                systemBarInsets.top,
                systemBarInsets.right,
                imeInsets.bottom
            )
            insets
        }

        repository = (activity as? MainActivity)?.let { MediaRepository() }

        initializeViews(view)
        setupListeners()

        // If editing, populate fields
        movie?.let { populateFields(it) }
    }

    private fun initializeViews(view: View) {
        ivAEClose = view.findViewById(R.id.iv_addedit_close)
        ivMovieImage = view.findViewById(R.id.iv_movie_image)
        btnUploadImage = view.findViewById(R.id.btn_upload_image)
        etTitle = view.findViewById(R.id.et_title)
        etGenre = view.findViewById(R.id.et_genre)
        etYear = view.findViewById(R.id.et_year)
        etRating = view.findViewById(R.id.et_rating)
        ratingBarInput = view.findViewById(R.id.rating_bar_input)
        rbPlanToWatch = view.findViewById(R.id.rb_plan_to_watch)
        rbCompleted = view.findViewById(R.id.rb_completed)
        etDescription = view.findViewById(R.id.et_description)
        etPersonalReview = view.findViewById(R.id.et_personal_review)
        btnSave = view.findViewById(R.id.btn_save)
        webView = view.findViewById(R.id.webView)

        // Update button text based on mode
        btnSave.text = if (movie == null) "Save Movie" else "Update Movie"

        // Ensure WebView is hidden initially
        webView?.visibility = View.GONE
    }

    private fun setupListeners() {
        // Close button - put this FIRST before other listeners
        ivAEClose.setOnClickListener {
            // Close keyboard if open
            val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(requireView().windowToken, 0)

            // Hide fragment container
            requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.GONE

            // Pop back stack
            parentFragmentManager.popBackStack()
        }

        // Image upload button
        btnUploadImage.setOnClickListener {
            webView?.let { wv ->
                // Show WebView
                wv.visibility = View.VISIBLE
                setupWebView()
                wv.loadUrl("https://images.google.com")
            } ?: run {
                Toast.makeText(context, "WebView not available", Toast.LENGTH_SHORT).show()
            }
        }

        // Sync rating bar with text input
        ratingBarInput.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                etRating.setText(rating.toString())
            }
        }

        // Sync text input with rating bar
        etRating.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val ratingText = etRating.text.toString()
                if (ratingText.isNotEmpty()) {
                    try {
                        val rating = ratingText.toFloat().coerceIn(0f, 5f)
                        ratingBarInput.rating = rating
                    } catch (e: NumberFormatException) {
                        //ignore
                    }
                }
            }
        }

        // Radio button listeners for automatic rating updates
        rbPlanToWatch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                etRating.setText("")
                ratingBarInput.rating = 0f
            }
        }

        rbCompleted.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && ratingBarInput.rating == 0f) {
                ratingBarInput.rating = 3f // Default rating
                etRating.setText("3.0")
            }
        }

        // Save button
        btnSave.setOnClickListener {
            saveMovie()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.apply {
            this?.settings.apply {
                this?.javaScriptEnabled = true
                this?.domStorageEnabled = true
                this?.loadWithOverviewMode = true
                this?.useWideViewPort = true
            }

            this!!.addJavascriptInterface(WebAppInterface(), "AndroidInterface")

            webViewClient = object : android.webkit.WebViewClient() {
                override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    injectImageClickListener()
                }
            }
        }
    }

    private fun injectImageClickListener() {
        val javascript = """
        (function() {
            document.addEventListener('click', function(e) {
                var target = e.target;
                while(target && target.tagName !== 'IMG') {
                    target = target.parentElement;
                }
                if(target && target.tagName === 'IMG') {
                    var imageUrl = target.src || target.dataset.src || target.currentSrc;
                    if(imageUrl && imageUrl.startsWith('http')) {
                        AndroidInterface.onImageSelected(imageUrl);
                        return false;
                    }
                }
            }, true);
        })();
    """.trimIndent()

        webView?.evaluateJavascript(javascript, null)
    }

    inner class WebAppInterface {
        @android.webkit.JavascriptInterface
        fun onImageSelected(url: String) {
            activity?.runOnUiThread {
                handleImageUrlSelected(url)
            }
        }
    }

    private fun handleImageUrlSelected(url: String) {
        webView?.visibility = View.GONE
        imageUrl = url

        Picasso.get()
            .load(imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(ivMovieImage)

        ivMovieImage.visibility = View.VISIBLE
        btnUploadImage.text = " + "
        btnUploadImage.visibility = View.VISIBLE

        Toast.makeText(context, "Image selected!", Toast.LENGTH_SHORT).show()
    }

    private fun populateFields(movie: Movie) {
        imageUrl = movie.imageURL

        // Load image if available
        if (imageUrl.isNotEmpty()) {
            Picasso.get()
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivMovieImage)

            // Keep both visible so user can change the image
            ivMovieImage.visibility = View.VISIBLE
            btnUploadImage.text = " + "
            btnUploadImage.visibility = View.VISIBLE
        }

        etTitle.setText(movie.title)
        etGenre.setText(movie.genre.joinToString(", "))
        etYear.setText(movie.year?.toString() ?: "")

        val rating = movie.rating ?: 0f
        etRating.setText(if (rating > 0) rating.toString() else "")
        ratingBarInput.rating = rating

        // Set status based on rating
        if (rating > 0) {
            rbCompleted.isChecked = true
        } else {
            rbPlanToWatch.isChecked = true
        }

        etDescription.setText(movie.description)
        etPersonalReview.setText(movie.personalReview ?: "")
    }

    private fun saveMovie() {
        // Validate inputs
        val title = etTitle.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(context, "Please enter a title", Toast.LENGTH_SHORT).show()
            etTitle.requestFocus()
            return
        }

        val genreText = etGenre.text.toString().trim()
        val genreList = if (genreText.isNotEmpty()) {
            genreText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val year = etYear.text.toString().toIntOrNull()

        // Get rating from input
        val ratingText = etRating.text.toString()
        var rating = if (ratingText.isNotEmpty()) {
            ratingText.toFloatOrNull()?.coerceIn(0f, 5f) ?: 0f
        } else {
            0f
        }

        // Override rating based on status selection
        // If "Plan to Watch" is selected, force rating to 0
        if (rbPlanToWatch.isChecked) {
            rating = 0f
        }
        // If "Completed" is selected but rating is 0, set a default rating
        else if (rbCompleted.isChecked && rating == 0f) {
            // Keep the rating from rating bar or text input
            // If still 0, user should have entered a rating
            if (ratingBarInput.rating == 0f) {
                Toast.makeText(context, "Please provide a rating for completed movie", Toast.LENGTH_SHORT).show()
                etRating.requestFocus()
                return
            }
            rating = ratingBarInput.rating
        }

        val description = etDescription.text.toString().trim()
        val personalReview = etPersonalReview.text.toString().trim()

        // Create or update movie object
        val movieToSave = Movie(
            id = movie?.id ?: "movie_${UUID.randomUUID().toString().take(8)}",
            title = title,
            genre = genreList,
            description = description,
            imageURL = imageUrl,
            year = year,
            rating = rating,
            personalReview = personalReview.ifEmpty { null }
        )

        // Save to repository
        lifecycleScope.launch {
            val result = if (movie == null) {
                repository?.addMovie(movieToSave)
            } else {
                repository?.updateMovie(movieToSave)
            }

            result?.onSuccess {
                Toast.makeText(
                    context,
                    if (movie == null) "Movie added successfully" else "Movie updated successfully",
                    Toast.LENGTH_SHORT
                ).show()

                // Hide fragment container and go back
                requireActivity().findViewById<View>(R.id.fragment_container).visibility = View.GONE
                parentFragmentManager.popBackStack()
            }?.onFailure { exception ->
                Toast.makeText(
                    context,
                    "Error: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    companion object {
        private const val ARG_MOVIE = "movie"

        fun newInstance(movie: Movie? = null): AddEditMovieFragment {
            return AddEditMovieFragment().apply {
                arguments = Bundle().apply {
                    if (movie != null) {
                        putParcelable(ARG_MOVIE, movie)
                    }
                }
            }
        }
    }
}