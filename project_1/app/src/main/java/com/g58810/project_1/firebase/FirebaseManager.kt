package com.g58810.project_1.firebase

import android.net.Uri
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import com.g58810.project_1.model.dataBaseModel.Repository
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * A class for managing Firebase authentication and storage operations.
 */
object FirebaseManager {

    private lateinit var auth: FirebaseAuth
    private val storageRef = Firebase.storage.reference
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    var lastName: String = ""
    var firstName: String = ""
    var mail: String = ""
    val directoryToUrls = mutableMapOf<String, MutableMap<String, FilenameAndUrl>>()


    /**
     * Creates a new user account with email and password, and adds user information to Firestore.
     *
     * @param email User's email.
     * @param password User's password.
     * @param lastName User's last name.
     * @param firstName User's first name.
     * @param onSuccess Callback function on successful account creation.
     * @param onError Callback function on error with error message.
     */
    fun createAccount(
        email: String,
        password: String,
        lastName: String,
        firstName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnFailureListener { onError("Error to create an account: ${it.message}") }
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                        val directoryRef = storageRef.child("directory")
                        val allDownloads = mutableListOf<Task<Uri>>()

                        directoryRef.listAll().addOnSuccessListener { listResult ->
                            listResult.items.forEach { fileRef ->
                                allDownloads.add(fileRef.downloadUrl)
                            }

                            Tasks.whenAllSuccess<Uri>(allDownloads).addOnSuccessListener { uris ->
                                uris.mapIndexed { index, uri ->
                                    listResult.items[index].name to uri.toString()
                                }.toMap()

                                val userMap = hashMapOf(
                                    "lastName" to lastName,
                                    "firstName" to firstName,
                                    "mail" to email // important for getting the lastName & firstName
                                )
                                this.lastName = lastName
                                this.firstName = firstName
                                this.mail = email

                                val db = FirebaseFirestore.getInstance()
                                db.collection("users").add(userMap).addOnSuccessListener {
                                    onSuccess()
                                }.addOnFailureListener {
                                    onError("Error to create an account")
                                }
                            }.addOnFailureListener {
                                onError("Error to create an account")
                            }
                        }
                    } ?: run {
                        onError("Failed to get the current user after creating account.")
                    }
                } else {
                    onError("Account creation failed: ${task.exception?.message ?: "Unknown error"}")
                }
            }
    }

    /**
     * Initializes the Firebase authentication instance.
     */
    fun initFireBase() {
        auth = FirebaseAuth.getInstance()
    }


    /**
     * Fetches all lessons from Firebase Storage and maps them to URLs.
     *
     * @param callback Callback function with Boolean parameter indicating success or failure.
     */
    fun getAllLesson(callback: (Boolean) -> Unit) {
        val directoryRef: StorageReference = storageRef.child("directory")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val listResult = directoryRef.listAll().await()
                val newDirectoryToUrls =
                    mutableMapOf<String, MutableMap<String, FilenameAndUrl>>()

                listResult.prefixes.forEach { prefix ->
                    val directoryName = prefix.name
                    val filesMap = mutableMapOf<String, FilenameAndUrl>()

                    val filesList = prefix.listAll().await()
                    filesList.items.forEach { fileRef ->
                        try {
                            val fileName = fileRef.name
                            if (fileName != "METADATA.txt") {
                                val fileUrl = fileRef.downloadUrl.await()
                                filesMap[fileName] = FilenameAndUrl(fileUrl.toString())
                            }
                        } catch (e: Exception) {
                            callback(false)
                        }
                    }
                    newDirectoryToUrls[directoryName] = filesMap
                }
                directoryToUrls.clear()
                directoryToUrls.putAll(newDirectoryToUrls)
                callback(true)
            } catch (e: Exception) {
                callback(false)
            }
        }
    }


    /**
     * Signs in an existing user with email and password.
     *
     * @param email User's email.
     * @param password User's password.
     * @param onSuccess Callback function on successful sign-in.
     * @param onError Callback function on error with error message.
     */
    fun signIn(
        email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            val exception = task.exception
            if (task.isSuccessful) {
                val db = FirebaseFirestore.getInstance()
                val usersCollection = db.collection("users")
                val query = usersCollection.whereEqualTo("mail", email)
                query.get().addOnSuccessListener { documents ->
                    val document = documents.firstOrNull()
                    val userData = document?.data
                    if (userData != null) {
                        if (userData.containsKey("lastName") && userData.containsKey("firstName") && userData.containsKey(
                                "mail"
                            )
                        ) {
                            this.lastName = userData["lastName"].toString()
                            this.firstName = userData["firstName"].toString()
                            this.mail = userData["mail"].toString()
                            onSuccess()
                        } else {
                            onError("error")
                        }
                    }
                }.addOnFailureListener { exception ->
                    onError("$exception")
                }
            } else {
                val errorMessage = exception?.message ?: "Unknown error"
                onError(errorMessage)
            }
        }.addOnFailureListener {
            onError("An unexpected error occurred")
        }
    }

    /**
     * Signs out the current user.
     *
     * @param onSuccess Callback function on successful sign-out.
     */
    suspend fun signOut(onSuccess: () -> Unit) {
        Repository.deleteAllLessons()
        FirebaseAuth.getInstance().signOut()
        onSuccess()
    }


    /**
     * Creates a lesson in Firebase Storage with metadata.
     *
     * @param directoryName Name of the directory.
     * @param id User ID.
     * @param mail User's email.
     * @param callback Callback function with Boolean parameter indicating success or failure.
     */
    fun createLessonInFirestorage(
        directoryName: String, id: String, mail: String, callback: (Boolean) -> Unit
    ) {
        val directoryRef = storageRef.child("directory/$directoryName/METADATA.txt")
        val readmeContent =
            "This is the README file for the $directoryName lesson.\n\n Created by: $id\n Mail: $mail".toByteArray()
        directoryRef.putBytes(readmeContent).addOnSuccessListener {
            callback(true)
        }.addOnFailureListener {
            callback(false)
        }
    }


    /**
     * Uploads a file to Firebase Storage.
     *
     * @param fileUri URI of the file to upload.
     * @param directoryName Name of the directory.
     * @param fileName Name of the file.
     * @param result Callback function with Boolean parameter indicating success or failure, and an optional error message.
     */
    fun uploadFileToFirebaseStorage(
        fileUri: Uri, directoryName: String, fileName: String, result: (Boolean, String?) -> Unit
    ) {

        println("ok")
        println(fileName)
        val storageRef =
            FirebaseStorage.getInstance().reference.child("directory/$directoryName/$fileName")
        val uploadTask = storageRef.putFile(fileUri)
        uploadTask.addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener {
                result(true, null)
            }
        }.addOnFailureListener { exception ->
            result(false, exception.message)
        }
    }

    /**
     * Checks if a user is currently logged in.
     *
     * @return Boolean indicating if a user is logged in.
     */
    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    fun fetchUserData() {
        val user = firebaseAuth.currentUser
        if (user != null) {
            val email = user.email ?: ""
            val usersCollection = FirebaseFirestore.getInstance().collection("users")
            usersCollection.whereEqualTo("mail", email).get()
                .addOnSuccessListener { documents ->
                    val document = documents.firstOrNull()
                    val userData = document?.data
                    if (userData != null) {
                        if (userData.containsKey("lastName") && userData.containsKey("firstName") && userData.containsKey(
                                "mail"
                            )
                        ) {
                            lastName = userData["lastName"].toString()
                            firstName = userData["firstName"].toString()
                            mail = userData["mail"].toString()
                        }
                    }
                }
        }
    }

    /**
     * Sends a password reset email to the user.
     *
     * @param email User's email.
     * @param onSuccess Callback function on successful password reset email sending.
     * @param onError Callback function on error with error message.
     */
    fun resetPassword(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                onError("Failed to reset password")
            }
        }
    }

    /**
     * Removes a file for all users if the requestor is the owner.
     *
     * @param mail User's email.
     * @param directory Directory containing the file.
     * @param file Name of the file to delete.
     * @param onSuccess Callback function on successful file deletion.
     * @param onError Callback function on error with error message.
     */
    fun removeFileForAllUser(
        mail: String,
        directory: String,
        file: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val storageRef = FirebaseStorage.getInstance().reference
        val metadataRef = storageRef.child("directory/$directory/METADATA.txt")

        metadataRef.getBytes(Long.MAX_VALUE).addOnSuccessListener { bytes ->
            val metadataContent = String(bytes)
            val emailRegex = "Mail:\\s*([\\w\\-.]+@[\\w\\-.]+)".toRegex()
            val matchResult = emailRegex.find(metadataContent)
            val metadataEmail = matchResult?.groupValues?.get(1)

            if (metadataEmail != null && metadataEmail == mail) {
                val fileRef = storageRef.child("directory/$directory").child(file)
                fileRef.delete().addOnSuccessListener {
                    onSuccess()
                }.addOnFailureListener {
                    onError("Failed to delete file, you are not the owner of the file")
                }
            } else {
                onError("File not deleted")
            }
        }.addOnFailureListener {
            onError("Failed to read metadata file")
        }
    }
}

