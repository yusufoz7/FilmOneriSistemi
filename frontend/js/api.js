const API_BASE_URL = "http://localhost:8080/api/v1";
const TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p/w500";
const FALLBACK_POSTER = "https://via.placeholder.com/500x750/1e293b/94a3b8?text=Poster+Yok";

const AuthStorage = {
    saveUser(authData) {
        localStorage.setItem("jwt_token", authData.token);
        localStorage.setItem("user_info", JSON.stringify({
            username: authData.username,
            email: authData.email
        }));
    },
    getToken() {
        return localStorage.getItem("jwt_token");
    },
    getUser() {
        const raw = localStorage.getItem("user_info");
        return raw ? JSON.parse(raw) : null;
    },
    logout() {
        localStorage.removeItem("jwt_token");
        localStorage.removeItem("user_info");
        window.location.href = "index.html";
        sessionStorage.removeItem("cineai_ai_recs_cache");
        window.location.href = "index.html";
    },
    isLoggedIn() {
        return !!this.getToken();
    }
};

async function apiRequest(endpoint, options = {}) {
    const token = AuthStorage.getToken();
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers
    });

    if (response.status === 401 || response.status === 403) {
        if (token) {
            AuthStorage.logout();
        }
        throw new Error("Bu işlem için giriş yapmanız gerekiyor.");
    }

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        throw new Error(data?.message || "Sunucu ile iletişimde bir hata oluştu.");
    }

    return data;
}

function getPosterUrl(posterPath) {
    return posterPath ? `${TMDB_IMAGE_BASE}${posterPath}` : FALLBACK_POSTER;
}

function renderNavbar() {
    const navActions = document.getElementById("nav-actions");
    if (!navActions) return;

    const user = AuthStorage.getUser();
    if (user) {
        navActions.innerHTML = `
            <a href="profile.html" class="nav-link">Profilim</a>
            <button onclick="AuthStorage.logout()" class="btn btn-outline">Çıkış Yap</button>
        `;
    } else {
        navActions.innerHTML = `
            <a href="auth.html" class="btn btn-primary">Giriş Yap / Kayıt Ol</a>
        `;
    }
}