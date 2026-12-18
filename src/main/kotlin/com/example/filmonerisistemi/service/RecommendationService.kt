package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.RecommendedMovieDto
import com.example.filmonerisistemi.repository.FavoriteMovieRepository
import com.example.filmonerisistemi.repository.MovieRatingRepository
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.tmdb.TmdbService
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

@Service
class RecommendationService(
    private val userRepository: UserRepository,
    private val favoriteMovieRepository: FavoriteMovieRepository,
    private val movieRatingRepository: MovieRatingRepository,
    private val tmdbService: TmdbService,
    private val geminiService: GeminiService
) {
    private val recentlyRecommendedIds = ConcurrentHashMap<String, MutableSet<Long>>()
    private val userDiscoveryPage = ConcurrentHashMap<String, Int>()

    fun getPersonalizedRecommendations(
        username: String,
        page: Int? = null,
        excludeMovieIds: Set<Long> = emptySet()
    ): List<RecommendedMovieDto> {
        val user = userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        // 1. Kullanıcının favorilerini ve puanlarını çek
        val favorites = favoriteMovieRepository.findByUserOrderByCreatedAtDesc(user)
        val ratings = movieRatingRepository.findByUserOrderByUpdatedAtDesc(user)

        val shownHistory = recentlyRecommendedIds.computeIfAbsent(username) { ConcurrentHashMap.newKeySet() }

        val blockedMovieIds = (
                favorites.map { it.movieId } +
                        ratings.map { it.movieId } +
                        excludeMovieIds +
                        shownHistory
                ).toSet()

        // 2. Tür skorlarını hem favoriler hem de yüksek/düşük puanlar üzerinden dengeli hesapla
        val genreScoreMap = mutableMapOf<Long, Int>()
        val movieTitleCache = mutableMapOf<Long, String>()

        // Favoriler (+2 puan)
        favorites.take(6).forEach { fav ->
            val detail = tmdbService.getRawMovieDetail(fav.movieId)
            detail?.title?.let { movieTitleCache[fav.movieId] = it }
            detail?.genres?.forEach { genre ->
                genre.id?.let { id ->
                    genreScoreMap[id] = (genreScoreMap[id] ?: 0) + 2
                }
            }
        }

        // Yüksek puan verilenler (9-10 puan -> +3, 7-8 puan -> +2) ve düşük puan verilenler (1-4 puan -> -2)
        val prioritizedRatings = ratings
            .filter { it.rating in 1..10 }
            .sortedWith(compareByDescending<com.example.filmonerisistemi.entity.MovieRating> { it.rating >= 7 }
                .thenByDescending { it.rating })
            .take(12)

        prioritizedRatings.forEach { rating ->
            val detail = tmdbService.getRawMovieDetail(rating.movieId)
            detail?.title?.let { movieTitleCache[rating.movieId] = it }

            val weight = when {
                rating.rating >= 9 -> 3
                rating.rating >= 7 -> 2
                rating.rating <= 4 -> -2
                else -> 0
            }

            if (weight != 0) {
                detail?.genres?.forEach { genre ->
                    genre.id?.let { id ->
                        genreScoreMap[id] = (genreScoreMap[id] ?: 0) + weight
                    }
                }
            }
        }

        val topGenreIds = genreScoreMap.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }

        // 3. Aday havuzunu çek (hem tür bazlı keşif hem de yüksek puanlı bir filmin benzerleri harmanlanır)
        val targetPage = page ?: userDiscoveryPage.compute(username) { _, current ->
            if (current == null || current >= 5) 1 else current + 1
        } ?: 1

        val discoveredMovies = if (topGenreIds.isNotEmpty()) {
            tmdbService.discoverMoviesByGenres(topGenreIds, targetPage)?.results ?: emptyList()
        } else {
            tmdbService.getPopularMovies(targetPage)?.results ?: emptyList()
        }

        var candidateMovies = discoveredMovies
            .distinctBy { it.id }
            .filter { it.id !in blockedMovieIds && !it.title.isNullOrBlank() && !it.overview.isNullOrBlank() }
            .shuffled()
            .take(15)

        if (candidateMovies.size < 3) {
            shownHistory.clear()
            val resetBlockedIds = (favorites.map { it.movieId } + ratings.map { it.movieId }).toSet()
            candidateMovies = (if (topGenreIds.isNotEmpty()) {
                tmdbService.discoverMoviesByGenres(topGenreIds, 1)?.results
            } else {
                tmdbService.getPopularMovies(1)?.results
            })
                ?.filter { it.id !in resetBlockedIds && !it.title.isNullOrBlank() && !it.overview.isNullOrBlank() }
                ?.shuffled()
                ?.take(15)
                ?: emptyList()
        }

        if (candidateMovies.isEmpty()) {
            return emptyList()
        }

        // 4. Gemini'ye beğenilenleri (yüksek puan + favori) ve beğenilmeyenleri (düşük puan) net ayırarak ver
        val highRatedMovies = ratings
            .filter { it.rating >= 7 }
            .sortedByDescending { it.rating }
            .take(8)
            .mapNotNull { r -> movieTitleCache[r.movieId]?.let { "$it (${r.rating}/10)" } }

        val lowRatedMovies = ratings
            .filter { it.rating in 1..4 }
            .take(5)
            .mapNotNull { r -> movieTitleCache[r.movieId]?.let { "$it (${r.rating}/10)" } }

        val favoriteTitles = favorites.take(8).map { it.title }

        val candidatesText = candidateMovies.joinToString("\n") { movie ->
            "- ID: ${movie.id} | Başlık: ${movie.title} | Özet: ${movie.overview}"
        }

        val prompt = """
            [KULLANICI ZEVK PROFİLİ]
            - Çok Beğendiği / Yüksek Puan Verdiği Filmler (7-10 Puan): ${highRatedMovies.joinToString(", ").ifEmpty { "Yok" }}
            - Favori Listesindeki Filmler: ${favoriteTitles.joinToString(", ").ifEmpty { "Yok" }}
            - Beğenmediği / Düşük Puan Verdiği Filmler (1-4 Puan - Bu tarzlardan kaçın): ${lowRatedMovies.joinToString(", ").ifEmpty { "Yok" }}

            [ADAY FİLM LİSTESİ]
            $candidatesText

            [GÖREV]
            Kullanıcının HEM yüksek puan verdiği filmleri HEM DE favori listesini eşit derecede dikkate al. Sadece favorilerine odaklanma; özellikle yüksek puan verdiği filmlerin atmosferine, temasına ve anlatım tarzına uyan, düşük puan verdiği tarzlardan uzak duran 3 farklı film seç.
            Gerekçe (reason) kısmında öneriyi kullanıcının hangi yüksek puanlı filmine veya favorisine dayandırdığını somut olarak belirt.
        """.trimIndent()

        // 5. Gemini API'den gerekçeli önerileri al
        val aiRecommendations = geminiService.generateMovieRecommendations(prompt)

        val finalResults = if (aiRecommendations.isEmpty()) {
            candidateMovies.take(3).map { movie ->
                RecommendedMovieDto(
                    movieId = movie.id ?: 0,
                    title = movie.title ?: "Bilinmeyen Film",
                    posterPath = movie.posterPath,
                    reason = "Yüksek puan verdiğiniz ve favorilediğiniz film türlerine göre seçildi."
                )
            }
        } else {
            val candidateMap = candidateMovies.associateBy { it.id }
            aiRecommendations.map { aiItem ->
                val matchedMovie = candidateMap[aiItem.movieId]
                RecommendedMovieDto(
                    movieId = aiItem.movieId,
                    title = matchedMovie?.title ?: aiItem.title,
                    posterPath = matchedMovie?.posterPath,
                    reason = aiItem.reason
                )
            }
        }

        finalResults.forEach { rec ->
            if (rec.movieId > 0) {
                shownHistory.add(rec.movieId)
            }
        }

        return finalResults
    }
}