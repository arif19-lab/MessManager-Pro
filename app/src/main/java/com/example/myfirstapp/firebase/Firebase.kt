package com.example.myfirstapp.firebase

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Complete Firebase Setup & Implementation
 * All Firebase operations in one place
 */
@Singleton
class Firebase @Inject constructor(
    private val context: Context
) {
    
    // Firebase instances
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance().apply {
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(false)  // Disable offline persistence
            .build()
        firestoreSettings = settings
    }
    
    // Google Sign-In configuration
    @Suppress("DEPRECATION")
    val googleSignInOptions: GoogleSignInOptions by lazy {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("974629329962-85eipphd5g2hvj11dqrtv2u5lnt0s0kb.apps.googleusercontent.com")
            .requestEmail()
            .build()
    }
    
    // Current user
    val currentUser: FirebaseUser? get() = auth.currentUser
    val currentUserId: String? get() = auth.currentUser?.uid
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * Email/Password Sign Up
     */
    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser?> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                saveUserToFirestore(user)
            }
            Log.d("Firebase", "Sign up successful: ${result.user?.email}")
            Result.success(result.user)
        } catch (e: Exception) {
            Log.e("Firebase", "Sign up failed: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Email/Password Sign In
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                updateUserLoginTime(user.uid)
            }
            Log.d("Firebase", "Sign in successful: ${result.user?.email}")
            Result.success(result.user)
        } catch (e: Exception) {
            Log.e("Firebase", "Sign in failed: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Google Sign In
     */
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser?> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            result.user?.let { user ->
                saveUserToFirestore(user)
            }
            Log.d("Firebase", "Google sign in successful: ${result.user?.email}")
            Result.success(result.user)
        } catch (e: Exception) {
            Log.e("Firebase", "Google sign in failed: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Sign Out
     */
    fun signOut() {
        auth.signOut()
        Log.d("Firebase", "User signed out")
    }
    
    // ==================== USER MANAGEMENT ====================
    
    /**
     * Save user to Firestore with complete metadata
     */
    private suspend fun saveUserToFirestore(user: FirebaseUser) {
        try {
            val userMap = hashMapOf(
                "uid" to user.uid,
                "email" to user.email,
                "displayName" to user.displayName,
                "photoUrl" to user.photoUrl?.toString(),
                "createdAt" to System.currentTimeMillis(),
                "lastLoginAt" to System.currentTimeMillis(),
                "isActive" to true,
                "dataVersion" to 1
            )
            
            firestore.collection("users")
                .document(user.uid)
                .set(userMap, SetOptions.merge())
                .await()
                
            Log.d("Firebase", "User saved to Firestore: ${user.uid}")
        } catch (e: Exception) {
            Log.e("Firebase", "Error saving user: ${e.message}")
        }
    }
    
    /**
     * Update user login time
     */
    private suspend fun updateUserLoginTime(uid: String) {
        try {
            firestore.collection("users")
                .document(uid)
                .update("lastLoginAt", System.currentTimeMillis())
                .await()
        } catch (e: Exception) {
            Log.e("Firebase", "Error updating login time: ${e.message}")
        }
    }
    
    // ==================== DATA OPERATIONS ====================
    
    /**
     * Save data to user's collection with merge option
     */
    suspend fun saveData(collection: String, documentId: String, data: Any, merge: Boolean = true): Result<Unit> {
        return try {
            val uid = currentUserId ?: throw Exception("User not logged in")
            
            val docRef = firestore.collection("users")
                .document(uid)
                .collection(collection)
                .document(documentId)
                
            if (merge) {
                docRef.set(data, SetOptions.merge()).await()
            } else {
                docRef.set(data).await()
            }
                
            Log.d("Firebase", "Data saved to $collection/$documentId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("Firebase", "Error saving data: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Get data from user's collection with real-time updates
     */
    suspend fun <T> getData(collection: String, clazz: Class<T>): Result<List<T>> {
        return try {
            val uid = currentUserId ?: throw Exception("User not logged in")
            
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection(collection)
                .get()
                .await()
                
            val data = snapshot.toObjects(clazz)
            Log.d("Firebase", "Data fetched from $collection: ${data.size} items")
            Result.success(data)
        } catch (e: Exception) {
            Log.e("Firebase", "Error fetching data: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Listen to real-time data changes
     */
    fun <T> listenToData(collection: String, clazz: Class<T>, onUpdate: (List<T>) -> Unit) {
        val uid = currentUserId ?: return
        
        firestore.collection("users")
            .document(uid)
            .collection(collection)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firebase", "Listen failed: ${error.message}")
                    return@addSnapshotListener
                }
                
                snapshot?.let {
                    val data = it.toObjects(clazz)
                    onUpdate(data)
                    Log.d("Firebase", "Real-time update: $collection (${data.size} items)")
                }
            }
    }
    
    /**
     * Delete data from user's collection
     */
    suspend fun deleteData(collection: String, documentId: String): Result<Unit> {
        return try {
            val uid = currentUserId ?: throw Exception("User not logged in")
            
            firestore.collection("users")
                .document(uid)
                .collection(collection)
                .document(documentId)
                .delete()
                .await()
                
            Log.d("Firebase", "Data deleted from $collection/$documentId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("Firebase", "Error deleting data: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Clear all user data
     */
    suspend fun clearAllUserData(): Result<Unit> {
        return try {
            val uid = currentUserId ?: throw Exception("User not logged in")
            val collections = listOf("members", "meals", "expenses", "payments", "shop_due", "fried_fine")
            
            for (collection in collections) {
                val snapshot = firestore.collection("users")
                    .document(uid)
                    .collection(collection)
                    .get()
                    .await()
                    
                val batch = firestore.batch()
                snapshot.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                batch.commit().await()
                
                Log.d("Firebase", "Cleared collection: $collection")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("Firebase", "Error clearing user data: ${e.message}")
            Result.failure(e)
        }
    }
    
    // ==================== BATCH OPERATIONS ====================
    
    /**
     * Save multiple data items in batch
     */
    suspend fun saveBatchData(collection: String, dataMap: Map<String, Any>): Result<Unit> {
        return try {
            val uid = currentUserId ?: throw Exception("User not logged in")
            
            val batch = firestore.batch()
            dataMap.forEach { (documentId, data) ->
                val ref = firestore.collection("users")
                    .document(uid)
                    .collection(collection)
                    .document(documentId)
                batch.set(ref, data)
            }
            
            batch.commit().await()
            Log.d("Firebase", "Batch data saved to $collection: ${dataMap.size} items")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("Firebase", "Error saving batch data: ${e.message}")
            Result.failure(e)
        }
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Check if user is authenticated
     */
    fun isUserAuthenticated(): Boolean = currentUser != null
    
    /**
     * Get user email
     */
    fun getUserEmail(): String? = currentUser?.email
    
    /**
     * Get user display name
     */
    fun getUserDisplayName(): String? = currentUser?.displayName
    
    /**
     * Get user photo URL
     */
    fun getUserPhotoUrl(): String? = currentUser?.photoUrl?.toString()
    
    /**
     * Convert timestamp to readable date
     */
    fun formatTimestamp(timestamp: Long): String {
        val formatter = java.text.SimpleDateFormat("MMMM d, yyyy, hh:mm:ss a", java.util.Locale.ENGLISH)
        return formatter.format(java.util.Date(timestamp))
    }
    
    /**
     * Enable network monitoring for sync status
     */
    fun enableNetworkMonitoring(onNetworkChange: (Boolean) -> Unit) {
        firestore.enableNetwork().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onNetworkChange(true)
                Log.d("Firebase", "Network enabled")
            }
        }
    }
    
    /**
     * Check if data is from cache or server
     */
    fun isDataFromCache(source: com.google.firebase.firestore.Source): Boolean {
        return source == com.google.firebase.firestore.Source.CACHE
    }
    
    // ==================== CONSTANTS ====================
    
    companion object {
        // Collection names
        const val COLLECTION_MEMBERS = "members"
        const val COLLECTION_MEALS = "meals"
        const val COLLECTION_EXPENSES = "expenses"
        const val COLLECTION_PAYMENTS = "payments"
        const val COLLECTION_SHOP_DUE = "shop_due"
        const val COLLECTION_FRIED_FINE = "fried_fine"
        
        // Error messages
        const val ERROR_USER_NOT_LOGGED_IN = "User not logged in"
        const val ERROR_INVALID_CREDENTIALS = "Invalid email or password"
        const val ERROR_NETWORK_FAILURE = "Network connection failed"
    }
}

/**
 * Firebase Extensions for easy usage
 */

// Extension functions for common operations
suspend inline fun <reified T> Firebase.getTypedData(collection: String): Result<List<T>> {
    return getData(collection, T::class.java)
}

// Real-time listener extension
inline fun <reified T> Firebase.listenToTypedData(collection: String, noinline onUpdate: (List<T>) -> Unit) {
    listenToData(collection, T::class.java, onUpdate)
}

// Usage examples:
/*
// Initialize Firebase
val firebase = Firebase(context)

// Authentication
val result = firebase.signInWithEmail("user@example.com", "password")
if (result.isSuccess) {
    // Login successful
}

// Save data
firebase.saveData(Firebase.COLLECTION_MEMBERS, "member1", memberObject)

// Get data
val members = firebase.getTypedData<Member>(Firebase.COLLECTION_MEMBERS)

// Clear all data
firebase.clearAllUserData()
*/