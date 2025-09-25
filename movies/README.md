# 🎬 Movies Case Study - Spring Boot Application

Bu proje, Spring Boot kullanarak geliştirilmiş kapsamlı bir film yönetim uygulamasıdır. JWT tabanlı kimlik doğrulama, film CRUD işlemleri ve eğlenceli film bilgileri popup özelliği içermektedir.

## 📋 İçindekiler

- [Özellikler](#özellikler)
- [Teknoloji Stack](#teknoloji-stack)
- [Proje Yapısı](#proje-yapısı)
- [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
- [API Endpoints](#api-endpoints)
- [Güvenlik](#güvenlik)
- [Veritabanı](#veritabanı)
- [Frontend Özellikler](#frontend-özellikler)
- [Konfigürasyon](#konfigürasyon)

## ✨ Özellikler

- **JWT Kimlik Doğrulama**: Güvenli giriş/çıkış sistemi
- **Film Yönetimi**: Film ekleme, güncelleme, silme ve listeleme (CRUD)
- **Rol Tabanlı Yetkilendirme**: USER ve ADMIN rolleri
- **Arama ve Filtreleme**: Film başlığı, türü ve yıla göre arama
- **Fun Facts Popup**: Film başlıklarına hover yapınca eğlenceli bilgiler
- **Responsive UI**: Modern ve kullanıcı dostu arayüz
- **Otomatik Veri Yükleme**: Uygulama başlatıldığında örnek veriler

## 🛠 Teknoloji Stack

### Backend
- **Spring Boot 3.3.2**
- **Java 17**
- **Spring Security** (JWT Authentication)
- **Spring Data JPA** (Hibernate)
- **H2 Database** (In-Memory)
- **Jackson** (JSON Processing)
- **BCrypt** (Password Hashing)
- **Maven** (Dependency Management)

### Frontend
- **HTML5/CSS3**
- **Vanilla JavaScript**
- **Fetch API**
- **Responsive Design**

## 📁 Proje Yapısı

```
src/main/java/com/example/movies/
├── MoviesApplication.java          # Ana uygulama sınıfı
├── config/                         # Konfigürasyon sınıfları
│   ├── DataLoader.java            # Başlangıç veri yükleme
│   ├── JwtAuthenticationFilter.java # JWT filtresi
│   ├── JwtAuthEntryPoint.java     # JWT hata yönetimi
│   ├── JwtService.java            # JWT işlemleri
│   └── SecurityConfig.java        # Güvenlik konfigürasyonu
├── domain/                        # Entity sınıfları
│   ├── Movie.java                 # Film entity'si
│   ├── MovieType.java             # Film türü enum'u
│   ├── Role.java                  # Rol entity'si
│   └── User.java                  # Kullanıcı entity'si
├── dto/                          # Data Transfer Objects
│   ├── MovieCreateUpdateRequest.java
│   └── MovieResponse.java
├── repo/                         # Repository interfaces
│   ├── MovieRepository.java
│   ├── MovieSpecifications.java   # JPA Criteria API
│   ├── RoleRepository.java
│   └── UserRepo.java
├── service/                      # İş mantığı katmanı
│   ├── AuthService.java          # Kimlik doğrulama servisi
│   ├── DbUserDetailsService.java # Spring Security entegrasyonu
│   └── MovieService.java         # Film işlemleri servisi
└── web/                         # REST Controller'lar
    ├── AuthController.java      # Kimlik doğrulama endpoints
    └── MovieController.java     # Film CRUD endpoints

src/main/resources/
├── application.properties       # Uygulama konfigürasyonu
├── data.json                   # Başlangıç film verileri
└── static/                     # Static web dosyaları
    ├── index.html              # Ana sayfa
    ├── login.html              # Giriş sayfası
    ├── funfacts.json           # Eğlenceli film bilgileri
    └── db/migration/           # SQL migration dosyaları
```

## 🚀 Kurulum ve Çalıştırma

### Gereksinimler
- Java 17
- Maven 3.8+
- Docker (Opsiyonel, PostgreSQL için)

### Adımlar
1. **Projeyi Klonla**:
   ```bash
   git clone <repository-url>
   cd movies-case-study/movies
   ```

2. **Bağımlılıkları Yükle**:
   ```bash
   mvn clean install
   ```

3. **Uygulamayı Çalıştır**:
   - H2 Veritabanı ile:
     ```bash
     mvn spring-boot:run
     ```
   - PostgreSQL ile (Docker kullanarak):
     ```bash
     docker-compose up
     mvn spring-boot:run
     ```

4. **Tarayıcıda Aç**:
  - Uygulama: http://localhost:9090 (index ve login sayfaları)
  - H2 Konsolu: http://localhost:9090/h2-console

---

## 🌐 API Endpoints

### Kimlik Doğrulama
- **Giriş Yap**: `POST /api/auth/login`
  ```json
  {
    "username": "admin",
    "password": "password"
  }
  ```
- **Kayıt Ol**: `POST /api/auth/register`
  ```json
  {
    "username": "newuser",
    "password": "password",
    "role": "USER"
  }
  ```

### Filmler
- **Tüm Filmleri Listele**: `GET /movies`
- **Film Ekle**: `POST /movies`
  ```json
  {
    "title": "Inception",
    "year": "2010",
    "genre": "Sci-Fi"
  }
  ```
- **Film Güncelle**: `PUT /movies/{id}`
- **Film Sil**: `DELETE /movies/{id}`

Daha fazla detay için API dökümantasyonuna göz atın veya Postman koleksiyonunu kullanın.

## 🔐 Güvenlik

### JWT Authentication
- Stateless authentication
- Token süresi: 24 saat
- Bearer token kullanımı
- Role-based access control

### Endpoint Güvenliği
- **Herkese Açık:** `/api/auth/login`, static resources
- **USER Rolü:** Film görüntüleme
- **ADMIN Rolü:** Film CRUD işlemleri

### Password Güvenliği
- BCrypt hashing algoritması
- Salt kullanımı

## 🗄️ Veritabanı

### H2 In-Memory Database
- **JDBC URL:** `jdbc:h2:mem:moviesdb`
- **Username:** `sa`
- **Password:** _(boş)_

### Entity İlişkileri
```
User ---------> Role (Many-to-One)
Movie (Bağımsız entity)
```

### Örnek Veri
Uygulama başlatıldığında otomatik olarak yüklenir:
- 1 ADMIN kullanıcı
- 17 örnek film
- USER ve ADMIN rolleri

## 🎨 Frontend Özellikler

### Ana Sayfa (index.html)
- **Responsive tasarım**
- **Film kartları** ile görsel liste
- **Arama ve filtreleme**
- **Sayfalama**
- **Fun Facts popup** (hover efekti)

### Giriş Sayfası (login.html)
- **Modern UI**
- **Form validasyonu**
- **JWT token yönetimi**
- **Otomatik yönlendirme**

### JavaScript Özellikleri
- **Fetch API** ile REST çağrıları
- **JWT token management**
- **Dynamic DOM manipulation**
- **Event listeners**
- **Error handling**

### Fun Facts Özelliği
Film başlıklarına mouse ile geldiğinizde:
- Eğlenceli film bilgileri popup olarak görünür
- JSON dosyasından dinamik olarak yüklenir
- Smooth animation efektleri

## ⚙️ Konfigürasyon

### application.properties
```properties
# Server Configuration
server.port=9090

# Database Configuration
spring.datasource.url=jdbc:h2:mem:moviesdb
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true

# JPA Configuration
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# JWT Configuration
jwt.secret=mySecretKey
jwt.expiration=86400000

# Data Seeding
app.seed.enabled=true
```

## 🧪 Test Etme

### Manuel Test Senaryoları

1. **Giriş Testi:**
  - http://localhost:9090 adresine git
  - `login.html` üzerinden giriş yap
  - Varsayılan kullanıcılar:
    - Admin: `admin / admin123`
    - Kullanıcı: `user / user123`

2. **Film Listesi:**
   - Ana sayfada filmlerin yüklendiğini kontrol et
   - Arama kutusuna "batman" yaz ve filtrele
   - Sayfa numaralarını test et

3. **Fun Facts:**
   - Film başlıklarına mouse ile gel
   - Popup çıkması gerekiyor
   - Farklı filmler için farklı bilgiler

4. **API Testi:**
   - Postman veya curl ile API endpoints'leri test et
   - JWT token ile authorized requests

## 🚨 Bilinen Problemler ve Çözümler

### Problem: Fun Facts Çalışmıyor
**Çözüm:** SecurityConfig'de static resources permitAll yapıldığından emin ol

### Problem: 401 Unauthorized
**Çözüm:** JWT token'ın doğru header'da gönderildiğini kontrol et

### Problem: H2 Console Erişim
**Çözüm:** `spring.h2.console.enabled=true` olmalı

## 🔮 Gelecek Geliştirmeler

- [ ] Unit ve Integration testler
- [x] Docker containerization
- [ ] PostgreSQL prodüksiyon desteği
- [ ] Redis cache implementasyonu
- [ ] File upload (film posterleri)
- [ ] Email notification sistemi
- [ ] Advanced search filters
- [ ] User profile management
- [ ] Movie rating ve review sistemi

## 👨‍💻 Geliştirici

**Muhammed** - [GitHub](https://github.com/rawenziM)

## 📝 Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

---

## 🎯 Hızlı Başlangıç Komutları

### Maven ile Çalıştırma:
```bash
# Projeyi çalıştır
mvn spring-boot:run

# Build al
mvn clean package

# Testleri çalıştır
mvn test
```

### Docker ile Çalıştırma:
```bash
# JAR dosyasını oluştur
mvn clean package -DskipTests

# Docker image build et
docker build -t movies-app:latest .

# Container çalıştır
docker run -d --name movies-container -p 9090:9090 movies-app:latest

# Container durumunu kontrol et
docker ps

# Logları kontrol et
docker logs movies-container
```

### Erişim URL'leri:
```bash
# Ana Uygulama
http://localhost:9090

# H2 Console
http://localhost:9090/h2-console
```

**🎬 Happy Coding! Enjoy your movie management experience!**
