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
- **HBase NoSQL Entegrasyonu**: Apache HBase ile film verisi depolama
- **Dual Database Architecture**: H2 (kullanıcı auth) + HBase (film verisi)
- **Film Yönetimi**: Film ekleme, güncelleme, silme ve listeleme (CRUD)
- **Rol Tabanlı Yetkilendirme**: USER ve ADMIN rolleri
- **HBase Debug Endpoint**: `/debug/hbase/ping` ile HBase bağlantı testi
- **Esnek Konfigürasyon**: HBase-only mode veya hybrid mode
- **Arama ve Filtreleme**: Film başlığı, türü ve yıla göre arama
- **Fun Facts Popup**: Film başlıklarına hover yapınca eğlenceli bilgiler
- **Responsive UI**: Modern ve kullanıcı dostu arayüz
- **Otomatik Veri Yükleme**: Uygulama başlatıldığında örnek veriler
- **HBase Client Example**: Standalone HBase bağlantı test client'ı

## 🛠 Teknoloji Stack

### Backend
- **Spring Boot 3.3.2**
- **Java 17**
- **Apache HBase 2.6.0** (NoSQL Database for Movies)
- **Apache Hadoop 3.4.0** (HBase Dependency)
- **Spring Security** (JWT Authentication)
- **Spring Data JPA** (Hibernate for User Management)
- **H2 Database** (In-Memory for Authentication)
- **Jackson** (JSON Processing)
- **BCrypt** (Password Hashing)
- **Maven** (Dependency Management)
- **Lombok** (Code Generation)

### Frontend
- **HTML5/CSS3**
- **Vanilla JavaScript**
- **Fetch API**
- **Responsive Design**

## 📁 Proje Yapısı

```
src/main/java/com/example/movies/
├── MoviesApplication.java          # Ana uygulama sınıfı
├── HbaseClient/                    # HBase test client'ları
│   └── HBaseClientExample.java    # Standalone HBase bağlantı testi
├── config/                         # Konfigürasyon sınıfları
│   ├── DataLoader.java            # H2 başlangıç veri yükleme (users/roles)
│   ├── HBaseConfig.java           # HBase connection konfigürasyonu
│   ├── HBaseUserSeeder.java       # HBase kullanıcı verisi seed'i
│   ├── DevAuthConfig.java         # Development auth konfigürasyonu
│   ├── JwtAuthenticationFilter.java # JWT filtresi
│   ├── JwtAuthEntryPoint.java     # JWT hata yönetimi
│   ├── JwtService.java            # JWT işlemleri
│   └── SecurityConfig.java        # Güvenlik konfigürasyonu
├── domain/                        # Entity sınıfları (JPA - H2)
│   ├── MovieType.java             # Film türü enum'u
│   ├── Role.java                  # Rol entity'si (H2)
│   └── User.java                  # Kullanıcı entity'si (H2)
├── dto/                          # Data Transfer Objects
│   └── MovieDto.java             # HBase film DTO'su
├── repo/                         # Repository interfaces
│   ├── HBaseMovieRepository.java  # HBase film repository
│   ├── HBaseUserRepository.java   # HBase kullanıcı repository
│   ├── RoleRepository.java        # H2 rol repository
│   └── UserRepo.java             # H2 kullanıcı repository
├── service/                      # İş mantığı katmanı
│   ├── AuthService.java          # JWT kimlik doğrulama servisi
│   ├── DbUserDetailsService.java # H2 Spring Security entegrasyonu
│   ├── HBaseUserDetailsService.java # HBase Spring Security entegrasyonu
│   ├── HBaseUserService.java     # HBase kullanıcı servisi
│   ├── HBaseLogService.java      # HBase log servisi
│   └── MovieHBaseService.java    # HBase film servisi
└── web/                         # REST Controller'lar
    ├── AuthController.java      # JWT kimlik doğrulama endpoints
    ├── DevAuthController.java   # Development auth endpoints
    ├── HBaseDebugController.java # HBase debug endpoints
    └── MoviesController.java    # Film CRUD endpoints (disabled)

src/main/resources/
├── application.properties       # Ana konfigürasyon (H2 + HBase)
├── hbase-site.xml              # HBase cluster konfigürasyonu
└── static/                     # Static web dosyaları
    ├── index.html              # Ana sayfa (JWT entegre)
    ├── login.html              # Giriş sayfası (JWT entegre)
    └── funfacts.json           # Eğlenceli film bilgileri
```

## 🚀 Kurulum ve Çalıştırma

### Gereksinimler
- Java 17
- Maven 3.8+
- **Apache HBase 2.6.0+** (Movies verisi için)
- **Apache Zookeeper** (HBase dependency)
- Docker (Opsiyonel, HBase cluster için)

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

4. **HBase Kurulumu** (Movies verisi için):
   ```bash
   # HBase cluster başlatın (ZooKeeper dahil)
   # application.properties'de HBase ZooKeeper adresini güncelleyin:
   # hbase.zk.quorum=192.168.213.3
   # hbase.zk.port=2181
   ```

5. **Tarayıcıda Aç**:
   - Uygulama: http://localhost:9090 (index ve login sayfaları)
   - H2 Konsolu: http://localhost:9090/h2-console
   - HBase Debug: http://localhost:9090/debug/hbase/ping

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

### HBase Debug
- **HBase Bağlantı Testi**: `GET /debug/hbase/ping`
  - HBase cluster durumunu kontrol eder
  - `mc:movies` tablosu varlığını test eder
  - Örnek film verilerini gösterir

### Filmler (HBase)
- **Not**: Film CRUD endpoints şu anda MoviesController'da disabled durumda
- HBase film verileri `MovieHBaseService` ve `HBaseMovieRepository` ile yönetilir
- Film verileri HBase'de `mc:movies` tablosunda saklanır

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

### Dual Database Architecture

#### H2 In-Memory Database (Authentication)
- **JDBC URL:** `jdbc:h2:mem:authdb`
- **Username:** `sa`
- **Password:** _(boş)_
- **Kullanım:** User management, roles, JWT authentication
- **Tables:** users, roles

#### Apache HBase (Movies Data)
- **Cluster:** Zookeeper @ 192.168.213.3:2181
- **Namespace:** `mc`
- **Table:** `mc:movies`
- **Column Family:** `d` (data)
- **Kullanım:** Film verileri, metadata
- **Row Key:** Film ID'si

### Entity İlişkileri
```
H2 Database:
User ---------> Role (Many-to-One)

HBase:
Movies (NoSQL - Column Family: 'd')
├── title
├── director  
├── year
├── genre
└── imdbRating
```

### Örnek Veri
Uygulama başlatıldığında otomatik olarak yüklenir:
- **H2:** Admin user (admin/admin123), USER ve ADMIN rolleri
- **HBase:** Film verileri (HBase cluster aktifse)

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

# H2 Database (Authentication)
spring.datasource.url=jdbc:h2:mem:authdb;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true

# HBase Configuration (Movies)
hbase.zk.quorum=192.168.213.3
hbase.zk.port=2181
hbase.zk.parent=/hbase
movies.table=mc:movies

# Mode Configuration
hbase.only=true                    # Film verilerini sadece HBase'den oku
hbase.users.enabled=false          # HBase kullanıcı sistemi kapalı

# JWT Configuration
jwt.secret=your-super-secret-key-for-local-development-which-is-long-enough-and-secure

# Cookie Security (Development)
app.cookies.secure=false           # HTTP localhost için güvenli cookie'ler kapalı

# Debug
spring.security.debug=true
logging.level.com.example.movies=DEBUG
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

4. **HBase Bağlantı Testi:**
   - http://localhost:9090/debug/hbase/ping adresine git
   - HBase cluster bağlantısını ve `mc:movies` tablosunu kontrol et
   - Örnek film verilerini görüntüle

5. **API Testi:**
   - Postman veya curl ile API endpoints'leri test et
   - JWT token ile authorized requests

6. **HBase Client Test:**
   ```bash
   # Standalone HBase client çalıştır
   mvn exec:java -Dexec.mainClass="com.example.movies.HbaseClient.HBaseClientExample"
   ```

## 🚨 Bilinen Problemler ve Çözümler

### Problem: Fun Facts Çalışmıyor
**Çözüm:** SecurityConfig'de static resources permitAll yapıldığından emin ol

### Problem: 401 Unauthorized
**Çözüm:** JWT token'ın doğru header'da gönderildiğini kontrol et

### Problem: H2 Console Erişim
**Çözüm:** `spring.h2.console.enabled=true` olmalı

### Problem: HBase Bağlantı Hatası
**Çözüm:** 
- HBase cluster'ın çalıştığından emin olun
- `application.properties`'de HBase ZooKeeper adresini kontrol edin
- `/debug/hbase/ping` endpoint'i ile bağlantıyı test edin

### Problem: Movies Controller Disabled
**Çözüm:** `MoviesController.java`'da `@RestController` annotation'ının comment'ini kaldırın

## 🔮 Gelecek Geliştirmeler

- [ ] Unit ve Integration testler
- [x] **HBase NoSQL entegrasyonu** ✅
- [x] **Dual database architecture** ✅  
- [x] **HBase debug endpoints** ✅
- [ ] HBase movie CRUD endpoints aktifleştirme
- [ ] HBase cluster Docker containerization
- [ ] Redis cache implementasyonu (HBase için)
- [ ] HBase Phoenix SQL layer entegrasyonu
- [ ] File upload (film posterleri HBase'de)
- [ ] HBase bulk import/export tools
- [ ] Advanced HBase filters ve coprocessors
- [ ] User profile management (HBase'de)
- [ ] Movie rating ve review sistemi (HBase'de)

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

# Login Sayfası  
http://localhost:9090/login.html

# H2 Console (Authentication DB)
http://localhost:9090/h2-console

# HBase Debug Endpoint
http://localhost:9090/debug/hbase/ping
```

### HBase Test Komutları:
```bash
# HBase Client Example çalıştır
mvn exec:java -Dexec.mainClass="com.example.movies.HbaseClient.HBaseClientExample"

# HBase shell bağlantısı (HBase cluster'da)
hbase shell
> list
> describe 'mc:movies'
> scan 'mc:movies', {LIMIT => 5}
```

**🎬 Happy Coding! Enjoy your movie management experience!**
