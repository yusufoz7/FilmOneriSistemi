const HOME_CACHE_KEY = "cineai_home_cache";
const AI_CACHE_KEY = "cineai_ai_recs_cache";

document.addEventListener("DOMContentLoaded", () => {
    renderNavbar();
    setupAiSectionVisibility();
    restoreCachedAiRecommendations();
    loadHomeData();
});

function setupAiSectionVisibility() {
    const aiContent = document.getElementById("ai-content");
    const aiBtn = document.getElementById("btn-fetch-ai");

    if (!AuthStorage.isLoggedIn()) {
        aiBtn.classList.add("hidden");
        sessionStorage.removeItem(AI_CACHE_KEY);
        aiContent.innerHTML = `
            <p style="color: var(--text-muted);">
                Kişiselleştirilmiş yapay zeka önerileri almak için lütfen 
                <a href="auth.html" style="color: #818cf8; font-weight: 600;">giriş yapın</a>.
            </p>
        `;
    }
}

async function loadHomeData() {
    // 1. Önbellekte veri varsa BEKLEMEDEN anında ekrana bas (0ms)
    const cachedRaw = sessionStorage.getItem(HOME_CACHE_KEY);
    if (cachedRaw) {
        try {
            const cachedData = JSON.parse(cachedRaw);
            renderAllHomeGrids(cachedData);
        } catch (e) {
            sessionStorage.removeItem(HOME_CACHE_KEY);
        }
    }

    // 2. Arka planda güncel veriyi çekip hem önbelleği hem ekranı sessizce tazele
    try {
        const freshData = await apiRequest("/home");
        sessionStorage.setItem(HOME_CACHE_KEY, JSON.stringify(freshData));
        renderAllHomeGrids(freshData);
    } catch (err) {
        if (!cachedRaw) {
            console.error("Ana sayfa verileri yüklenemedi:", err);
        }
    }
}

function renderAllHomeGrids(data) {
    renderMovieGrid("trending-grid", data.trendingMovies || []);
    renderMovieGrid("favorited-grid", data.mostFavorited || []);
    renderMovieGrid("toprated-grid", data.topRatedByUsers || []);
}

function restoreCachedAiRecommendations() {
    if (!AuthStorage.isLoggedIn()) return;
    const cachedAi = sessionStorage.getItem(AI_CACHE_KEY);
    if (!cachedAi) return;

    try {
        const recommendations = JSON.parse(cachedAi);
        if (recommendations && recommendations.length > 0) {
            renderAiCards(recommendations);
            const btn = document.getElementById("btn-fetch-ai");
            if (btn) btn.textContent = "✨ Farklı Öneriler Getir";
        }
    } catch (e) {
        sessionStorage.removeItem(AI_CACHE_KEY);
    }
}

async function loadAiRecommendations() {
    const btn = document.getElementById("btn-fetch-ai");
    const container = document.getElementById("ai-content");

    btn.disabled = true;
    btn.textContent = "Yapay Zeka Analiz Ediyor...";
    container.innerHTML = `<p style="color: #a5b4fc;">Favorileriniz ve puanlarınız analiz ediliyor, lütfen bekleyin...</p>`;

    try {
        const recommendations = await apiRequest("/recommendations");

        if (!recommendations || recommendations.length === 0) {
            container.innerHTML = `<p style="color: var(--text-muted);">Şu an yeni öneri bulunamadı. Birkaç film favorileyip tekrar deneyin.</p>`;
            return;
        }

        // AI önerilerini önbelleğe al ki detay sayfasından geri dönünce kaybolmasın
        sessionStorage.setItem(AI_CACHE_KEY, JSON.stringify(recommendations));
        renderAiCards(recommendations);
    } catch (err) {
        container.innerHTML = `<div class="alert alert-error">${err.message}</div>`;
    } finally {
        btn.disabled = false;
        btn.textContent = "✨ Farklı Öneriler Getir";
    }
}

function renderAiCards(recommendations) {
    const container = document.getElementById("ai-content");
    container.innerHTML = `
        <div class="ai-grid">
            ${recommendations.map(rec => `
                <div class="ai-card">
                    <div class="ai-card-top">
                        <a href="movie.html?id=${rec.movieId}">
                            <img src="${getPosterUrl(rec.posterPath)}" alt="${rec.title}">
                        </a>
                        <div>
                            <a href="movie.html?id=${rec.movieId}" style="color: inherit; text-decoration: none;">
                                <h3 style="font-size: 1.1rem; margin-bottom: 0.5rem;">${rec.title}</h3>
                            </a>
                            <a href="movie.html?id=${rec.movieId}" class="btn btn-outline" style="padding: 0.35rem 0.75rem; font-size: 0.8rem;">
                                Detay & Puanla
                            </a>
                        </div>
                    </div>
                    <div class="ai-reason">
                        <strong>AI Gerekçesi:</strong> ${rec.reason}
                    </div>
                </div>
            `).join("")}
        </div>
    `;
}

async function handleSearch(e) {
    e.preventDefault();
    const query = document.getElementById("search-input").value.trim();
    if (!query) return;

    try {
        const data = await apiRequest(`/movies/search?name=${encodeURIComponent(query)}`);
        const results = data?.results || [];

        document.getElementById("search-title").textContent = `"${query}" için Arama Sonuçları (${results.length})`;
        renderMovieGrid("search-grid", results);

        document.getElementById("search-section").classList.remove("hidden");
        document.getElementById("home-sections").classList.add("hidden");
    } catch (err) {
        alert(err.message);
    }
}

function handleSearchInput(val) {
    if (val.trim() === "") {
        clearSearch();
    }
}

function clearSearch() {
    document.getElementById("search-input").value = "";
    document.getElementById("search-section").classList.add("hidden");
    document.getElementById("home-sections").classList.remove("hidden");
}

function renderMovieGrid(containerId, movies) {
    const grid = document.getElementById(containerId);
    if (!grid) return;

    if (!movies.length) {
        grid.innerHTML = `<p style="color: var(--text-muted);">Gösterilecek film bulunamadı.</p>`;
        return;
    }

    grid.innerHTML = movies.map(movie => {
        const year = movie.release_date ? movie.release_date.substring(0, 4) : "-";
        const rating = movie.vote_average ? movie.vote_average.toFixed(1) : "-";
        return `
            <a href="movie.html?id=${movie.id}" class="movie-card">
                <img src="${getPosterUrl(movie.poster_path)}" alt="${movie.title}">
                <div class="movie-card-body">
                    <div class="movie-title">${movie.title}</div>
                    <div class="movie-meta">
                        <span>${year}</span>
                        <span class="rating-badge">★ ${rating}</span>
                    </div>
                </div>
            </a>
        `;
    }).join("");
}