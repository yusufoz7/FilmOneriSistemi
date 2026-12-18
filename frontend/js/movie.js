const urlParams = new URLSearchParams(window.location.search);
const movieId = urlParams.get("id");
let isFavorite = false;

document.addEventListener("DOMContentLoaded", async () => {
    renderNavbar();
    if (!movieId) {
        window.location.href = "index.html";
        return;
    }

    if (!AuthStorage.isLoggedIn()) {
        document.getElementById("rating-form-wrapper").innerHTML = `
            <p style="color: var(--text-muted);">
                Favoriye eklemek veya puan vermek için <a href="auth.html" style="color: var(--accent);">giriş yapın</a>.
            </p>
        `;
    } else {
        initScoreSelector();
    }

    await loadMovieDetails();
    if (AuthStorage.isLoggedIn()) {
        await checkFavoriteStatus();
    }
    await loadMovieRatings();
});

function initScoreSelector() {
    const container = document.getElementById("score-selector");
    const hiddenInput = document.getElementById("rating-score");
    if (!container || !hiddenInput) return;

    const renderButtons = (selected) => {
        container.innerHTML = Array.from({ length: 10 }, (_, i) => i + 1).map(num => {
            const isSelected = num === selected;
            return `
                <button type="button" onclick="selectScore(${num})" style="
                    width: 38px;
                    height: 38px;
                    border-radius: 8px;
                    border: 1px solid ${isSelected ? 'var(--accent)' : 'var(--border)'};
                    background-color: ${isSelected ? 'var(--accent)' : 'var(--bg-dark)'};
                    color: var(--text-main);
                    font-weight: 600;
                    cursor: pointer;
                    transition: all 0.15s ease;
                ">${num}</button>
            `;
        }).join("");
    };

    window.selectScore = (num) => {
        hiddenInput.value = num;
        renderButtons(num);
    };

    renderButtons(8);
}

async function loadMovieDetails() {
    const container = document.getElementById("movie-detail-container");
    try {
        const [movie, summary] = await Promise.all([
            apiRequest(`/movies/${movieId}`),
            apiRequest(`/movies/${movieId}/ratings/summary`).catch(() => null)
        ]);

        const posterPath = movie.poster_path || movie.posterPath;
        const voteAverage = movie.vote_average ?? movie.voteAverage;
        const releaseDate = movie.release_date || movie.releaseDate || "-";
        const avgRating = summary?.average_rating ?? summary?.averageRating;
        const ratingCount = summary?.rating_count ?? summary?.ratingCount ?? 0;

        const genresHtml = (movie.genres || []).map(g => `<span class="tag">${g}</span>`).join("");
        const actorsText = (movie.actors || []).join(", ") || "Bilgi yok";
        const appRatingText = ratingCount > 0 && avgRating != null
            ? ` • Üye Puanı: <span class="rating-badge">★ ${Number(avgRating).toFixed(1)} (${ratingCount} oy)</span>`
            : "";

        container.innerHTML = `
            <div class="detail-hero">
                <img src="${getPosterUrl(posterPath)}" alt="${movie.title}" class="detail-poster">
                <div class="detail-info">
                    <h1 style="font-size: 2rem; margin-bottom: 0.35rem;">${movie.title}</h1>
                    <p style="color: var(--text-muted); font-size: 0.95rem;">
                        ${releaseDate} • ${movie.runtime ? movie.runtime + " dk" : "-"} • 
                        TMDB: <span class="rating-badge">★ ${voteAverage != null ? Number(voteAverage).toFixed(1) : "-"}</span>
                        ${appRatingText}
                    </p>
                    <div class="tag-list">${genresHtml}</div>
                    <p style="margin-bottom: 1.25rem; color: #e2e8f0;">${movie.overview || "Özet bilgisi bulunmuyor."}</p>
                    <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 0.35rem;">
                        <strong style="color: var(--text-main);">Yönetmen:</strong> ${movie.director || "Bilgi yok"}
                    </p>
                    <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 1.5rem;">
                        <strong style="color: var(--text-main);">Oyuncular:</strong> ${actorsText}
                    </p>
                    ${AuthStorage.isLoggedIn() ? `
                        <button id="fav-btn" class="btn btn-outline" onclick="toggleFavorite()">Favorilere Ekle</button>
                    ` : ""}
                </div>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div class="alert alert-error">${err.message}</div>`;
    }
}

async function checkFavoriteStatus() {
    try {
        const res = await apiRequest(`/favorites/check/${movieId}`);
        isFavorite = !!res?.isFavorite;
        updateFavButton();
    } catch (err) {
        console.warn("Favori durumu kontrol edilemedi:", err);
    }
}

function updateFavButton() {
    const btn = document.getElementById("fav-btn");
    if (!btn) return;
    if (isFavorite) {
        btn.textContent = "♥ Favorilerde (Çıkar)";
        btn.className = "btn btn-primary";
    } else {
        btn.textContent = "♡ Favorilere Ekle";
        btn.className = "btn btn-outline";
    }
}

async function toggleFavorite() {
    try {
        await apiRequest(`/favorites/${movieId}`, { method: "POST" });
        isFavorite = !isFavorite;
        updateFavButton();
    } catch (err) {
        alert(err.message);
    }
}

async function submitRating(e) {
    e.preventDefault();
    const scoreInput = document.getElementById("rating-score");
    const rating = parseInt(scoreInput?.value || "8", 10);
    const comment = document.getElementById("rating-comment").value.trim();

    try {
        await apiRequest(`/movies/${movieId}/ratings`, {
            method: "POST",
            body: JSON.stringify({ rating, comment: comment || null })
        });
        document.getElementById("rating-comment").value = "";
        await loadMovieDetails();
        if (AuthStorage.isLoggedIn()) {
            await checkFavoriteStatus();
        }
        await loadMovieRatings();
    } catch (err) {
        console.error("Puanlama hatası:", err);
        alert("Puan kaydedilemedi: " + err.message);
    }
}

async function loadMovieRatings() {
    const list = document.getElementById("reviews-list");
    try {
        const ratings = await apiRequest(`/movies/${movieId}/ratings`);
        if (!ratings || ratings.length === 0) {
            list.innerHTML = `<p style="color: var(--text-muted);">Henüz değerlendirme yapılmamış. İlk puanı sen ver!</p>`;
            return;
        }

        // Önce yorumu olanları, sonra sadece puan verilenleri kendi içinde yeniden eskiye sırala
        const sortedRatings = [...ratings].sort((a, b) => {
            const aHasComment = a.comment && a.comment.trim().length > 0 ? 1 : 0;
            const bHasComment = b.comment && b.comment.trim().length > 0 ? 1 : 0;

            if (aHasComment !== bHasComment) {
                return bHasComment - aHasComment; // Yorumlu olan (1) üstte kalsın
            }

            // İkisi de yorumluysa veya ikisi de yorumsuzsa tarihe göre (yeniden eskiye) sırala
            const dateA = a.createdAt ? new Date(a.createdAt).getTime() : 0;
            const dateB = b.createdAt ? new Date(b.createdAt).getTime() : 0;
            return dateB - dateA;
        });

        list.innerHTML = sortedRatings.map(r => {
            const hasComment = r.comment && r.comment.trim().length > 0;
            const dateStr = r.createdAt
                ? new Date(r.createdAt).toLocaleDateString("tr-TR", { day: "numeric", month: "short", year: "numeric" })
                : "";

            return `
                <div class="review-card">
                    <div style="display: flex; justify-content: space-between; align-items: center; ${hasComment ? 'margin-bottom: 0.6rem;' : ''}">
                        <div style="display: flex; align-items: center; gap: 0.6rem;">
                            <span style="width: 30px; height: 30px; border-radius: 50%; background: var(--bg-dark); border: 1px solid var(--border); display: inline-flex; align-items: center; justify-content: center; font-size: 0.8rem; font-weight: 700; color: var(--accent);">
                                ${(r.username || "K").charAt(0).toUpperCase()}
                            </span>
                            <strong>${r.username || "Kullanıcı"}</strong>
                            ${dateStr ? `<span style="font-size: 0.78rem; color: var(--text-muted);">• ${dateStr}</span>` : ""}
                        </div>
                        <span class="rating-badge" style="background: rgba(251, 191, 36, 0.12); padding: 0.25rem 0.65rem; border-radius: 6px; font-size: 0.9rem;">
                            ★ ${r.rating}/10
                        </span>
                    </div>
                    ${hasComment ? `<p style="color: #e2e8f0; font-size: 0.94rem; line-height: 1.55; padding-left: 2.35rem;">${r.comment}</p>` : ""}
                </div>
            `;
        }).join("");
    } catch (err) {
        list.innerHTML = `<p style="color: var(--text-muted);">Değerlendirmeler yüklenemedi.</p>`;
    }
}