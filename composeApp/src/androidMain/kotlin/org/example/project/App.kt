package org.example.project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import android.graphics.BitmapFactory
import java.io.File

import testimagestorage.composeapp.generated.resources.Res
import testimagestorage.composeapp.generated.resources.compose_multiplatform

@Composable
@Preview
fun App() {
    val viewModel = remember { ImageViewModel() }
    val state by viewModel.state.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    
    val hardcodedImageUrl = "https://picsum.photos/300/200"
    val imageKey = "test_image"
    
    LaunchedEffect(Unit) {
        viewModel.loadImageFromCache(imageKey)
    }
    
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            state.imagePath?.let { path ->
                val bitmap = remember(path) {
                    BitmapFactory.decodeFile(path)?.asImageBitmap()
                }
                bitmap?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Loaded image",
                        modifier = Modifier.size(300.dp, 200.dp)
                    )
                }
            } ?: run {
                Image(
                    painterResource(Res.drawable.compose_multiplatform), 
                    contentDescription = "Default image"
                )
            }
            
            if (state.isLoading) {
                CircularProgressIndicator()
            }
            
            state.error?.let { error ->
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Button(
                onClick = {
                    coroutineScope.launch {
                        viewModel.loadImage(hardcodedImageUrl, imageKey)
                    }
                }
            ) {
                Text("Load")
            }
        }
    }
}