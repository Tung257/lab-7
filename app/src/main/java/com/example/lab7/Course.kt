package com.example.lab7
import com.google.firebase.firestore.Exclude

data class Course(
    var courseID: String? = "",
    var courseName: String? = "",
    var courseDuration: String? = "",
    var courseDescription: String? = "",
    var imageUrl: String? = ""  // thêm trường này
)
