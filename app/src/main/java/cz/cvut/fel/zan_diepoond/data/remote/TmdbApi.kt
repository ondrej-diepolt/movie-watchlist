package cz.cvut.fel.zan_diepoond.data.remote

import cz.cvut.fel.zan_diepoond.data.remote.dto.GenreListDto
import cz.cvut.fel.zan_diepoond.data.remote.dto.MovieDto
import cz.cvut.fel.zan_diepoond.data.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface pro TMDB API.
 *
 */
interface TmdbApi {

    /**
     * Vyhledání filmů podle textového dotazu.
     *
     * @param query hledaný text
     * @param language kód jazyka
     */
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "en-US"
    ): SearchResponseDto

    /**
     * Detail konkrétního filmu podle jeho TMDB ID.
     *
     * @param movieId TMDB ID filmu
     * @param language kód jazyka
     */
    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): MovieDto

    /**
     * Kompletní seznam filmových žánrů.
     */
    @GET("genre/movie/list")
    suspend fun getGenres(
        @Query("language") language: String = "en-US"
    ): GenreListDto
}