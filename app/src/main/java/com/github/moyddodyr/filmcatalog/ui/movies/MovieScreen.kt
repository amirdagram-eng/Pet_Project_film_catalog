package com.github.moyddodyr.filmcatalog.ui.movies

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.moyddodyr.filmcatalog.domain.model.Movie


@Composable
fun MovieScreen(
    movies: List<Movie>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onPageClick: (Int) -> Unit,
    //onNext: () -> Unit,
    currentPage: Int,
    totalPages: Int,
    onSearchClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {


        var text by rememberSaveable { mutableStateOf("") }

        MovieSearchBar(
            text = text,
            onTextChange = { text = it },
            onSearchClick = { onSearchClick(text) }
        )


        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        )
        {
            if (isLoading) {
                LoadingIndicator()
            } else if (errorMessage != null) {
                ErrorMessage(
                    errorMessage = errorMessage,
                    onRetry = onRetry
                )
            } else if (movies.isEmpty()) {
                EmptyResult()
            } else {
                MovieList(
                    movies = movies,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Pagination(
            currentPage = currentPage,
            totalPages = totalPages,
            onPageClick = onPageClick
        )
    }
}


@Composable
fun MovieItem(movie: Movie) {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val posterModifier = Modifier
            .size(width = 80.dp, height = 120.dp)
            .clip(RoundedCornerShape(8.dp))
        if (!movie.posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                error = painterResource(android.R.drawable.ic_menu_report_image),
                placeholder = painterResource(android.R.drawable.ic_menu_gallery),
                modifier = posterModifier


            )
        } else {
            Box(
                modifier = posterModifier
                    .background(color = MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Нет постера",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }


        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        )
        {
            Text(
                text = if (!movie.title.isNullOrBlank()) movie.title else "Название отсутствует",
                fontWeight = FontWeight.Bold,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            Text(text = if (movie.ratingKp != null) "Рейтинг: ${movie.ratingKp}" else "Рейтинг отсутствует")
            Text(text = if (movie.year != null) "Год: ${movie.year}" else "Год отсутствует")
        }
    }
}

@Composable
fun MovieSearchBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSearchClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(top = 16.dp, bottom = 16.dp)
            .fillMaxWidth()

    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            label = { Text("Поиск по названию") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Blue,
                focusedLabelColor = Color.Blue,
                cursorColor = Color.Blue
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearchClick()
                    focusManager.clearFocus()
                }
            )
        )
        Button(
            onClick = {
                onSearchClick()
                focusManager.clearFocus()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Blue,
                contentColor = Color.White,
            ),
            modifier = Modifier.size(width = 100.dp, height = 40.dp),

            ) { Text("Поиск") }
    }
}

@Composable
fun Pagination(
    currentPage: Int,
    totalPages: Int,
    onPageClick: (Int) -> Unit
) {
    if (totalPages > 0) {
        val visibleCount = minOf(totalPages, 5)
        val firstPage = (currentPage - 2).coerceIn(1, totalPages - visibleCount + 1)
        val lastPage = firstPage + visibleCount - 1

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(
                8.dp,
                Alignment.CenterHorizontally
            ),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            val pages = (firstPage..lastPage).toList()
            items(pages, key = { it }) { page ->
                val isSelected = page == currentPage
                val backgroundColor = if (isSelected) Color.Blue else Color.White
                val textColor = if (isSelected) Color.White else Color.Blue

                val targetWidth = if (isSelected) 50.dp else 40.dp
                val animatedWidth = animateDpAsState(
                    targetValue = targetWidth,
                    label = "Page button width"
                )
                OutlinedButton(
                    onClick = { onPageClick(page) },
                    modifier = Modifier.size(
                        width = animatedWidth.value,
                        height = 40.dp
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = backgroundColor,
                        contentColor = textColor,
                    ),
                    border = BorderStroke(1.dp, Color.Blue)
                )
                {
                    Text(text = page.toString())
                }
            }
        }
    }
}

@Composable
fun MovieList(
    movies: List<Movie>,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(
            items = movies,
            key = { it.id }
        ) { currentMovie ->
            MovieItem(movie = currentMovie)
        }
    }
}

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize(),
    ) {
        CircularProgressIndicator(
            color = Color.Blue
        )
    }
}

@Composable
fun ErrorMessage(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(text = errorMessage)
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Blue,
                contentColor = Color.White
            )
        ) {
            Text("Повторить")
        }
    }
}


@Composable
fun EmptyResult(
    modifier: Modifier = Modifier
) {
    Text(
        text = "Фильмы не найдены",
        modifier = modifier
    )
}


