package com.moviebooking.app

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

object FirebaseHelper {
    private const val TAG = "FirebaseHelper"

    // Fallback Mock State Storage (In-Memory for offline demonstration)
    private var mockCurrentUserEmail: String? = null
    private var mockCurrentUserName: String? = null
    private val mockBookingsList = mutableListOf<Map<String, Any>>()

    // Safe check if Firebase configuration is present and initialized
    private val isFirebaseAvailable: Boolean
        get() {
            return try {
                val app = com.google.firebase.FirebaseApp.getInstance()
                val apiKey = app.options.apiKey
                if (apiKey == null || apiKey.contains("dummy") || apiKey == "dummy_api_key_for_compilation_only") {
                    Log.d(TAG, "Dummy API Key detected. Running in Mock Mode.")
                    false
                } else {
                    FirebaseAuth.getInstance()
                    FirebaseFirestore.getInstance()
                    true
                }
            } catch (e: Exception) {
                Log.w(TAG, "Firebase not fully initialized: ${e.message}. Running in Mock Mode.")
                false
            }
        }

    fun getCurrentUserEmail(): String? {
        return if (isFirebaseAvailable) {
            FirebaseAuth.getInstance().currentUser?.email
        } else {
            mockCurrentUserEmail
        }
    }

    fun getCurrentUserName(onComplete: (String?) -> Unit) {
        val email = getCurrentUserEmail()
        if (email == null) {
            onComplete(null)
            return
        }

        if (isFirebaseAvailable) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users")
                .document(email)
                .get()
                .addOnSuccessListener { doc ->
                    onComplete(doc.getString("name"))
                }
                .addOnFailureListener {
                    onComplete(email.substringBefore("@"))
                }
        } else {
            onComplete(mockCurrentUserName ?: email.substringBefore("@"))
        }
    }

    fun loginUser(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        if (isFirebaseAvailable) {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        onComplete(true, null)
                    } else {
                        onComplete(false, task.exception?.message ?: "Login failed")
                    }
                }
        } else {
            // Mock Login: Accept simple credentials
            if (password.length >= 6) {
                mockCurrentUserEmail = email
                mockCurrentUserName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                onComplete(true, null)
            } else {
                onComplete(false, "Password must be at least 6 characters")
            }
        }
    }

    fun registerUser(name: String, email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        if (isFirebaseAvailable) {
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val db = FirebaseFirestore.getInstance()
                        val userMap = hashMapOf("name" to name, "email" to email)
                        db.collection("users").document(email).set(userMap)
                            .addOnCompleteListener {
                                onComplete(true, null)
                            }
                    } else {
                        onComplete(false, task.exception?.message ?: "Registration failed")
                    }
                }
        } else {
            // Mock Register
            mockCurrentUserEmail = email
            mockCurrentUserName = name
            onComplete(true, null)
        }
    }

    fun logoutUser() {
        if (isFirebaseAvailable) {
            FirebaseAuth.getInstance().signOut()
        } else {
            mockCurrentUserEmail = null
            mockCurrentUserName = null
            mockBookingsList.clear()
        }
    }

    // Fetches Movie Catalog
    fun getMovies(onComplete: (List<Movie>) -> Unit) {
        val defaultMovies = listOf(
            Movie(
                id = "m1",
                title = "Dune: Part Two",
                genre = "Sci-Fi | Action",
                duration = "2h 46m",
                language = "English",
                rating = 4.9,
                description = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
                posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                cast = listOf("Timothée Chalamet", "Zendaya", "Rebecca Ferguson", "Josh Brolin")
            ),
            Movie(
                id = "m2",
                title = "Oppenheimer",
                genre = "Biography | Drama",
                duration = "3h 0m",
                language = "English",
                rating = 4.8,
                description = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.",
                posterUrl = "https://images.unsplash.com/photo-1440404653325-ab127d49abc1?w=500&auto=format&fit=crop",
                cast = listOf("Cillian Murphy", "Emily Blunt", "Matt Damon", "Robert Downey Jr.")
            ),
            Movie(
                id = "m3",
                title = "The Batman",
                genre = "Action | Crime",
                duration = "2h 56m",
                language = "English",
                rating = 4.7,
                description = "Batman ventures into Gotham City's underworld when a sadistic killer leaves behind a trail of cryptic clues.",
                posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=500&auto=format&fit=crop",
                cast = listOf("Robert Pattinson", "Zoë Kravitz", "Paul Dano", "Jeffrey Wright")
            ),
            Movie(
                id = "m4",
                title = "Spider-Man: Across the Spider-Verse",
                genre = "Animation | Adventure",
                duration = "2h 20m",
                language = "English",
                rating = 4.9,
                description = "Miles Morales catapults across the Multiverse, where he encounters a team of Spider-People charged with protecting its very existence.",
                posterUrl = "https://images.unsplash.com/photo-1635805737707-575885ab0820?w=500&auto=format&fit=crop",
                cast = listOf("Shameik Moore", "Hailee Steinfeld", "Oscar Isaac", "Jake Johnson")
            )
        )

        if (isFirebaseAvailable) {
            val db = FirebaseFirestore.getInstance()
            db.collection("movies").get()
                .addOnSuccessListener { result ->
                    if (result.isEmpty) {
                        for (movie in defaultMovies) {
                            db.collection("movies").document(movie.id).set(movie)
                        }
                        onComplete(defaultMovies)
                    } else {
                        val movies = result.mapNotNull { it.toObject(Movie::class.java) }
                        onComplete(movies)
                    }
                }
                .addOnFailureListener {
                    onComplete(defaultMovies)
                }
        } else {
            onComplete(defaultMovies)
        }
    }

    fun addBooking(movieName: String, seats: String, ticketsCount: Int, amount: Double, onComplete: (Boolean, String?) -> Unit) {
        val bookingId = "CINE-${(100000..999999).random()}"
        val userEmail = getCurrentUserEmail() ?: "anonymous@example.com"
        val timestamp = Date().time

        val bookingMap = hashMapOf(
            "bookingId" to bookingId,
            "userEmail" to userEmail,
            "movieName" to movieName,
            "seats" to seats,
            "ticketsCount" to ticketsCount,
            "amount" to amount,
            "timestamp" to timestamp
        )

        if (isFirebaseAvailable) {
            val db = FirebaseFirestore.getInstance()
            db.collection("bookings")
                .document(bookingId)
                .set(bookingMap)
                .addOnSuccessListener {
                    onComplete(true, bookingId)
                }
                .addOnFailureListener { e ->
                    onComplete(false, e.message)
                }
        } else {
            mockBookingsList.add(bookingMap)
            onComplete(true, bookingId)
        }
    }

    fun getBookings(onComplete: (List<Map<String, Any>>) -> Unit) {
        if (isFirebaseAvailable) {
            val userEmail = getCurrentUserEmail()
            if (userEmail == null) {
                onComplete(emptyList())
                return
            }

            val db = FirebaseFirestore.getInstance()
            db.collection("bookings")
                .whereEqualTo("userEmail", userEmail)
                .get()
                .addOnSuccessListener { result ->
                    val list = result.map { it.data }
                    onComplete(list.sortedByDescending { it["timestamp"] as? Long ?: 0L })
                }
                .addOnFailureListener {
                    onComplete(emptyList())
                }
        } else {
            onComplete(mockBookingsList.sortedByDescending { it["timestamp"] as? Long ?: 0L })
        }
    }
}
