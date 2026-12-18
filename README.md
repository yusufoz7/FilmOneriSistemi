# CineAI — Yapay Zeka Destekli Film Öneri Sistemi

**CineAI**, kullanıcıların filmleri keşfedebildiği, puanlayıp yorum yapabildiği, favori listelerini yönetebildiği ve **Google Gemini API** desteğiyle kişiselleştirilmiş film önerileri alabildiği tam yığın (full-stack) bir web uygulamasıdır.

## Öne Çıkan Özellikler

* **Kimlik Doğrulama & Güvenlik:** JWT tabanlı kayıt/giriş sistemi, BCrypt şifreleme ve `@gmail.com` e-posta doğrulaması.
* **Kişiselleştirilmiş AI Önerileri:** Kullanıcının **favori filmleri**, **yüksek puan verdiği filmler (7–10)** ve **düşük puan verdiği filmler (1–4)** analiz edilerek TMDB aday havuzundan Gemini API aracılığıyla gerekçeli 3 film önerisi üretilir. Önceki öneriler oturum içi hafızada tutulur, böylece her yenilemede farklı filmler sunulur.
* **Ana Sayfa & Hızlı Arama:** Trend filmler, en çok favorilenenler ve kullanıcı puanı yüksek filmler vitrini. `sessionStorage` tabanlı SWR önbellekleme sayesinde film detayından geri dönüşte anında yükleme.
* **Film Detay & Değerlendirme Sistemi:** TMDB verileri (poster, özet, türler, yönetmen, oyuncular, yayın tarihi, puan), etkileşimli 1–10 puan seçici ve yorum alanı. Yorumlu değerlendirmeler her zaman üstte, yalnızca puan verilenler altta sıralanır.
* **Kullanıcı Profili:** Toplam favori sayısı, verilen puan sayısı, kişisel puan ortalaması, favori filmler ve son değerlendirmelerin tek ekranda görüntülenmesi.
* **Olay Tabanlı Mimari:** Kullanıcı etkileşimleri (favori, puanlama vb.) için **Apache Kafka** producer/consumer entegrasyonu.

## Kullanılan Teknolojiler

| Katman | Teknolojiler |
| :--- | :--- |
| **Backend** | Kotlin, Spring Boot, Spring Security, JWT, Spring Data JPA, Gradle |
| **Veritabanı & Mesajlaşma** | PostgreSQL, Apache Kafka |
| **Harici Servisler** | TMDB API, Google Gemini API |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (`fetch` API, `sessionStorage`) |

## Proje Yapısı

```text
FilmOneriSistemi/
├── src/                        # Spring Boot (Kotlin) Backend kaynak kodları
│   └── main/
│       ├── kotlin/.../
│       │   ├── auth/           # Kimlik doğrulama servisleri
│       │   ├── config/         # Security, CORS ve Kafka yapılandırmaları
│       │   ├── controller/     # REST API uç noktaları
│       │   ├── dto/            # İstek/Yanıt veri transfer nesneleri
│       │   ├── event/          # Etkileşim olay tipleri
│       │   ├── kafka/          # Kafka Producer & Consumer
│       │   ├── repository/     # JPA veritabanı arayüzleri
│       │   ├── service/        # İş mantığı (Recommendation, Gemini, Profile vb.)
│       │   └── tmdb/           # TMDB API istemci servisi
│       └── resources/
│           └── application-example.yml
├── frontend/                   # Vanilla JS / HTML / CSS Arayüz
│   ├── index.html              # Ana sayfa ve AI öneri vitrini
│   ├── auth.html               # Giriş / Kayıt sayfası
│   ├── movie.html              # Film detay, favori ve puan/yorum sayfası
│   ├── profile.html            # Kullanıcı profili ve istatistikler
│   ├── css/style.css
│   └── js/                     # api.js, home.js, movie.js
├── build.gradle.kts
└── README.md
```
## Kurulum ve Çalıştırma

### 1. Gereksinimler
* JDK 17+
* PostgreSQL
* Apache Kafka
* TMDB API Anahtarı ve Google Gemini API Anahtarı
- `jwt.secret`, `jwt.expiration-ms` *(opsiyonel; tanımlanmazsa varsayılan değerler kullanılır)*
### 2. Backend Yapılandırması
Güvenlik nedeniyle gerçek API anahtarlarını ve veritabanı şifrelerini içeren `application.yml` dosyası repoya eklenmemiştir.

1. `src/main/resources/application-example.yml` dosyasının bir kopyasını aynı klasörde **`application.yml`** adıyla oluşturun.
2. Dosya içindeki yer tutucuları kendi bilgilerinizle doldurun:
   * `spring.datasource.url`, `username`, `password`
   * `spring.kafka.bootstrap-servers`
   * `tmdb.api.key`
   * `gemini.api.key`
   

3. Proje ana dizininde uygulamayı başlatın:
* **Linux / macOS:**
```bash
./gradlew bootRun
```

* **Windows (PowerShell):**
```powershell
  .\gradlew.bat bootRun
```

### 3. Frontend Çalıştırma

1. Visual Studio Code ile `frontend/` klasörünü açın.
2. **Live Server** eklentisini kullanarak `index.html` dosyasını başlatın (varsayılan adres: `http://127.0.0.1:5500`).

Alternatif olarak terminalden Python ile yerel sunucu başlatabilirsiniz:

```powershell
cd frontend
python -m http.server 5500
```

> **Not:** Backend CORS ayarları `127.0.0.1:5500` ve `localhost` adreslerine izin verecek şekilde yapılandırılmıştır.


## Temel API Uç Noktaları

| Metot | Uç Nokta | Açıklama | Yetki |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Yeni kullanıcı kaydı (`@gmail.com` doğrulamalı) | Herkese açık |
| `POST` | `/api/v1/auth/login` | Kullanıcı girişi ve JWT üretimi | Herkese açık |
| `GET` | `/api/v1/home` | Ana sayfa film vitrinleri | Herkese açık |
| `GET` | `/api/v1/movies/search?name=...` | Film arama | Herkese açık |
| `GET` | `/api/v1/movies/{id}` | Film detayları | Herkese açık |
| `GET` | `/api/v1/movies/{id}/ratings` | Filme ait puan ve yorumlar | Herkese açık |
| `POST` | `/api/v1/movies/{id}/ratings` | Filme puan ve yorum ekleme | Korumalı (JWT) |
| `GET` | `/api/v1/favorites` | Kullanıcının favori filmleri | Korumalı (JWT) |
| `POST` | `/api/v1/favorites/{movieId}` | Favori ekle / çıkar | Korumalı (JWT) |
| `GET` | `/api/v1/recommendations` | Kişiselleştirilmiş AI film önerileri | Korumalı (JWT) |
| `GET` | `/api/v1/users/profile` | Kullanıcı profil bilgileri ve istatistikler | Korumalı (JWT) |