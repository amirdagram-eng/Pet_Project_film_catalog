package com.github.moyddodyr.filmcatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.moyddodyr.filmcatalog.ui.theme.FilmCatalogTheme
import androidx.lifecycle.lifecycleScope
import com.github.moyddodyr.filmcatalog.data.remote.RetrofitInstance
import kotlinx.coroutines.launch
import android.util.Log
import com.github.moyddodyr.filmcatalog.ui.movies.MovieScreen
import kotlinx.coroutines.CancellationException
import okio.IOException
import retrofit2.HttpException
import kotlinx.serialization.SerializationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.github.moyddodyr.filmcatalog.data.mapper.toDomainModel
import com.github.moyddodyr.filmcatalog.domain.model.Movie
import retrofit2.http.Query

class MainActivity : ComponentActivity() {
    private var movies by mutableStateOf<List<Movie>>(emptyList())
    private var isLoading by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)
    private var totalPages by mutableStateOf(0)
    private var activeQuery by mutableStateOf("")
    private var lastRequestPage = 1
    var currentPage = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        loadMovies()
        setContent {
            FilmCatalogTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MovieScreen(
                        movies = movies,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onRetry = {loadMovies(
                            pageNumber = lastRequestPage,
                            query = activeQuery
                        )},
                        //onNext = {loadMovies(pageNumber = currentPage + 1)},
                        onPageClick = {page -> loadMovies(pageNumber = page, query = activeQuery)},
                        currentPage = currentPage,
                        totalPages = totalPages,
                        onSearchClick = { query ->
                            activeQuery = query
                            loadMovies(pageNumber = 1, query = activeQuery) },
                        modifier = Modifier.padding(innerPadding)
                    )

                }
            }
        }

    }
    private fun loadMovies(
        pageNumber: Int  = 1,
        query: String = ""
    ) {
        lastRequestPage = pageNumber

        lifecycleScope.launch {
            isLoading = true
            errorMessage = null



            try {
                val result = if(query.isNotBlank()){
                    RetrofitInstance.api.searchMovies(
                        token = BuildConfig.TMDB_API_KEY,
                        page = pageNumber,
                        movieName = query)
                } else{
                    RetrofitInstance.api.getFilmsPage(
                        token = BuildConfig.TMDB_API_KEY,
                        page = pageNumber)
                }

                movies = result.docs.map { movieDto ->
                    movieDto.toDomainModel()
                }
                currentPage = pageNumber
                totalPages = result.pages

            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("Movies", "Не удалось получить данные: ошибка соединения", e)
                errorMessage = "Не удалось загрузить фильмы. Проверьте подключение к интернету."
            } catch (e: HttpException) {
                Log.e("Movies", "Ошибка сервера: HTTP ${e.code()}", e)
                errorMessage = "Не удалось загрузить фильмы. HTTP ${e.code()}."
            } catch (e: SerializationException) {
                Log.e("Movies", "Не удалось разобрать ответ сервера", e)
                errorMessage = "Не удалось обработать ответ сервера."
            } finally {
                isLoading = false
            }
        }
    }

}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FilmCatalogTheme {
        MovieScreen(
            movies = emptyList(),
            isLoading = false,
            errorMessage = null,
            currentPage = 1,
            totalPages = 0,
            onRetry = {}, onPageClick = {}, onSearchClick = {}
        )
    }
}