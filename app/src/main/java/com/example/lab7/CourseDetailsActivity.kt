package com.example.lab7

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.lab7.ui.theme.FirebaseprojectTheme
import com.example.lab7.ui.theme.greenColor
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    @SuppressLint("UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirebaseprojectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val courseList = remember { mutableStateListOf<Course?>() }
                    val db = FirebaseFirestore.getInstance()

                    // Load dữ liệu từ Firestore
                    db.collection("Courses").get()
                        .addOnSuccessListener { snapshot ->
                            val list = snapshot.toObjects(Course::class.java)
                            courseList.clear()
                            courseList.addAll(list)
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Lấy dữ liệu thất bại", Toast.LENGTH_SHORT).show()
                        }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Danh sách khóa học",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = greenColor
                                )
                            )
                        }
                    ) { innerPadding ->

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Hiển thị ảnh của khóa học đầu tiên (nếu có)
                           /* val imageUrl = courseList.firstOrNull()?.imageUrl
                            if (!imageUrl.isNullOrEmpty()) {
                                Image(
                                    painter = rememberAsyncImagePainter(imageUrl),
                                    contentDescription = "Ảnh khóa học",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .padding(10.dp),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    "Chưa có ảnh",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }*/

                            Spacer(modifier = Modifier.height(10.dp))

                            // Hiển thị danh sách khóa học
                            firebaseUI(context, courseList)
                        }
                    }
                }
            }
        }
    }
}

private fun deleteDataFromFirebase(courseID: String?, context: Context) {
    val db = FirebaseFirestore.getInstance()
    db.collection("Courses").document(courseID.toString()).delete()
        .addOnSuccessListener {
            Toast.makeText(context, "Xóa khóa học thành công!", Toast.LENGTH_SHORT).show()
            context.startActivity(Intent(context, CourseDetailsActivity::class.java))
        }
        .addOnFailureListener {
            Toast.makeText(context, "Xóa thất bại!", Toast.LENGTH_SHORT).show()
        }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun firebaseUI(context: Context, courseList: SnapshotStateList<Course?>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn {
            itemsIndexed(courseList) { index, item ->
                androidx.compose.material.Card(
                    onClick = {
                        val i = Intent(context, UpdateCourse::class.java)
                        i.putExtra("courseName", item?.courseName)
                        i.putExtra("courseDuration", item?.courseDuration)
                        i.putExtra("courseDescription", item?.courseDescription)
                        i.putExtra("courseID", item?.courseID)
                        context.startActivity(i)
                    },
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    elevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = item?.courseName ?: "(Không có tên)",
                            modifier = Modifier.padding(4.dp),
                            color = greenColor,
                            textAlign = TextAlign.Center,
                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        )

                        Text(
                            text = item?.courseDuration ?: "(Không có thời lượng)",
                            modifier = Modifier.padding(4.dp),
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            style = TextStyle(fontSize = 15.sp)
                        )

                        Text(
                            text = item?.courseDescription ?: "(Không có mô tả)",
                            modifier = Modifier.padding(4.dp),
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            style = TextStyle(fontSize = 15.sp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                deleteDataFromFirebase(courseList[index]?.courseID, context)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            Text(text = "Xóa khóa học")
                        }
                    }
                }
            }
        }
    }
}
