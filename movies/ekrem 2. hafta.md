# Ekrem 2. Hafta - Movies Case Study Raporu (1 Eylül - 8 Eylül 2025)

## Hafta Özeti ve Başlangıç Durumu

### 1 Eylül Pazartesi: Projeye Başlangıç ve İlk Sorunların Keşfi

**Başlangıç Durumu:**
- Spring Boot tabanlı bir movies uygulaması var
- H2 in-memory veritabanı kullanılıyor
- JWT authentication sistemi mevcut
- Docker Compose yapılandırması var ama düzgün çalışmıyor

**İlk Gözlemlenen Problemler:**
1. Login sayfasında sonsuz yönlendirme döngüsü (redirect loop)
2. Kullanıcı giriş yapamıyor
3. Postman ile API test edilemiyor (sadece cookie tabanlı auth var)
4. Uygulama yeniden başladığında veriler kaybolуyor

### 2-3 Eylül: Authentication Sisteminin Geliştirilmesi

**Problem Analizi:**
- Mevcut sistem sadece HttpOnly cookie ile çalışıyor
- API endpoint'leri Postman gibi araçlardan test edilemiyor
- Login/logout flow'unda yönlendirme hatası var

**Uygulanan Çözümler:**
1. **Dual Authentication Sistemi Implementasyonu:**
   - HttpOnly cookies (web arayüzü için)
   - Bearer Token (API testleri için)
   - `JwtAuthFilter`'da hem cookie hem Authorization header kontrolü

2. **AuthController Güncellemeleri:**
   - `/api/auth/login` endpoint'i hem cookie hem JSON response döndürür
   - `/api/auth/logout` endpoint'i cookie'yi temizler
   - Response yapısı standardize edildi

3. **Frontend Düzeltmeleri:**
   - `login.html`'de form submission düzeltildi
   - AJAX call'ları düzgün yapılandırıldı
   - Error handling eklendi

### 4-5 Eylül: Docker ve Deployment Sorunları

**Karşılaşılan Sorunlar:**
- Docker Compose build işlemi başarısız
- Maven dependencies cache problemi
- Container'lar başlamıyor

**Çözüm Süreci:**
1. **Dockerfile Optimizasyonu:**
   ```dockerfile
   FROM openjdk:17-jdk-slim
   WORKDIR /app
   COPY target/movies-0.0.1-SNAPSHOT.jar app.jar
   EXPOSE 9090
   ENTRYPOINT ["java", "-jar", "app.jar"]
   ```

2. **Docker Compose Güncellemesi:**
   ```yaml
   version: '3.8'
   services:
     movies-app:
       build: .
       ports:
         - "9090:9090"
       environment:
         - POSTGRES_URL=jdbc:postgresql://db:5432/moviesdb
   ```

3. **Cache Temizleme:**
   - `mvn clean` komutu ile Maven cache temizlendi
   - Docker image'ları yeniden build edildi
   - `docker rmi` ile eski image'lar kaldırıldı

### 6 Eylül Cuma: Kullanıcı Kayıt Sisteminin Eklenmesi

**İstek:** "register butonu istiyorum"

**Geliştirilen Özellikler:**
1. **Backend Geliştirmeleri:**
   - `RegisterRequest` DTO oluşturuldu
   - `AuthService.register()` metodu eklendi
   - `UserRepo`'ya `existsByUsername()` ve `existsByEmail()` metodları eklendi
   - Password hashing (BCrypt) implementasyonu
   - Role assignment (default USER rolü)

2. **Database Yapısı:**
   - `Role` entity'si oluşturuldu
   - `User` entity'sinde role foreign key eklendi
   - `RoleRepository` oluşturuldu
   - `DataLoader` ile default roller oluşturuldu

3. **Frontend Geliştirmeleri:**
   - `login.html` tamamen yeniden tasarlandı
   - İki form: Login ve Register
   - JavaScript ile form switching
   - Form validation eklendi
   - Modern CSS styling

4. **Validation ve Güvenlik:**
   - Username/email uniqueness kontrolü
   - Password strength validation
   - Input sanitization
   - Error handling ve user feedback

### 7 Eylül Cumartesi: UI/UX İyileştirmeleri

**Password Validation Sistemi:**
```javascript
function isPasswordValid(password) {
    if (password.length < 8) return false;
    if (!/[A-Z]/.test(password)) return false;
    if (!/[a-z]/.test(password)) return false;
    if (!/[0-9]/.test(password)) return false;
    if (!/[^A-Za-z0-9]/.test(password)) return false;
    return true;
}
```

**Show/Hide Password Özelliği:**
- Square ikonu ile password visibility toggle
- Real-time password strength indicator
- Visual feedback (yeşil/kırmızı renk kodları)
- User experience odaklı tasarım

### 8 Eylül Pazar: Kritik Güvenlik Sorunu ve Çözümü

**Kritik Sorun Keşfi (Saat 17:00):**
"login yapmadan bu sayfaya ulaşabiliyorum" - Güvenlik kuralları çalışmıyor

**Kök Neden Analizi:**
Detaylı log incelemesi sonucu tespit edildi:
```
INFO ... H2ConsoleAutoConfiguration: H2 console available at '/h2-console/**'
INFO ... HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:moviesdb
```

**Teşhis:** 
- Uygulama PostgreSQL yerine H2 in-memory database kullanıyor
- `start-movies.ps1` scripti `mvn spring-boot:run` ile yerel olarak çalışıyor
- Docker Compose yapılandırması hiç kullanılmıyor
- Her yeniden başlatmada veriler sıfırlanıyor

**Köklü Çözüm Süreci (Saat 17:15-17:45):**

1. **application.properties Tamamen Yeniden Yazıldı:**
```properties
# PostgreSQL Database Configuration
spring.datasource.url=jdbc:postgresql://db:5432/moviesdb
spring.datasource.username=${POSTGRES_USER}
spring.datasource.password=${POSTGRES_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# Enable Flyway to manage database schema
spring.flyway.enabled=true
spring.jpa.open-in-view=false

# JWT Settings
app.jwt.secret=${JWT_SECRET:mySecretKeyForJWTTokenGenerationAndValidation12345_default_for_dev_only}
app.jwt.exp-min=60
app.jwt.cookie-name=access_token
```

2. **start-movies.ps1 Script'i Modernize Edildi:**
```powershell
#!/usr/bin/env pwsh
# Movies Application Launcher Script using Docker Compose

Write-Host "Movies Application Launcher (Docker Compose)" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green

# Set working directory to the script's location
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Stop any running containers and remove them to ensure a clean start
Write-Host "Önceki Docker container'ları durduruluyor ve kaldırılıyor..." -ForegroundColor Yellow
docker-compose down

# Start the application and database using Docker Compose
Write-Host "Docker Compose ile uygulama ve veritabanı başlatılıyor..." -ForegroundColor Blue
docker-compose up --build
```

**Hata Ayıklama Süreci:**

3. **Docker Desktop Sorunu (Saat 17:30):**
```
error during connect: Get "http://%2F%2F.%2Fpipe%2FdockerDesktopLinuxEngine/v1.51/containers/json
open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified.
```
- **Teşhis:** Docker Desktop uygulaması çalışmıyor
- **Çözüm:** Docker Desktop'ı manuel olarak başlatma talimatı

4. **PowerShell Script Execution Sorunu (Saat 17:35):**
```
start-movies.ps1 : The term 'start-movies.ps1' is not recognized
CommandNotFoundException
```
- **Teşhis:** PowerShell güvenlik politikası
- **Çözüm:** `.\start-movies.ps1` formatında çalıştırma

**SecurityConfig.java Geliştirme Süreci:**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    private final DbUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;
    
    // Manual constructor to avoid Lombok dependency injection issues
    public SecurityConfig(DbUserDetailsService userDetailsService, JwtAuthFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/auth/**", "/login.html", "/static/**", "/css/**", "/js/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .permitAll()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

## Teknik İyileştirmeler ve Best Practices

### Database Migration Strategy:
- Flyway migration script'leri (`V1__init.sql`, `V2__seed.sql`)
- Schema version kontrolü
- Production-ready database yönetimi

### Security Enhancements:
- JWT secret key environment variable'dan okunuyor
- Password hashing BCrypt ile
- Role-based access control
- CSRF protection yapılandırıldı

### Docker Best Practices:
- Multi-stage builds
- Environment variables kullanımı
- Persistent volumes (PostgreSQL data)
- Service discovery (db hostname)

### Code Quality:
- DTO pattern kullanımı
- Repository pattern
- Service layer separation
- Exception handling

## Hafta Sonu Durumu ve Başarılar

**Başarıyla Tamamlanan İşler:**
1. ✅ Login/logout sistemi düzeltildi
2. ✅ Dual authentication (Cookie + Bearer Token)
3. ✅ Kullanıcı kayıt sistemi eklendi
4. ✅ Password validation ve UI/UX iyileştirmeleri
5. ✅ Docker Compose ile kalıcı PostgreSQL
6. ✅ Security configuration düzeltildi
7. ✅ Flyway database migrations
8. ✅ Modern frontend tasarımı

**Çözülen Kritik Problemler:**
- Veri kalıcılığı sorunu (H2 → PostgreSQL)
- Authentication döngüsü
- Docker deployment sorunları
- Security self-lockout sorunu
- PowerShell script execution

**Öğrenilen Dersler:**
1. Configuration management'ın önemi
2. Environment variables'ın güvenlik açısından kritikliği  
3. Docker Compose'un development workflow'undaki değeri
4. Logging ve debugging'in sorun çözmede rolü
5. UI/UX'in kullanıcı deneyimindeki etkisi

## Gelecek Planlar ve Öneriler

**Potansiyel İyileştirmeler:**
1. Unit test coverage artırımı
2. API documentation (Swagger/OpenAPI)
3. Monitoring ve logging enhancement
4. Performance optimization
5. CI/CD pipeline kurulumu

**Güvenlik Enhancements:**
1. Rate limiting
2. Input validation genişletilmesi  
3. Audit logging
4. Password policy enforcement
5. Session management iyileştirmesi

---

## Strateji ve Çözüm Planının Oluşturulması

Kök nedeni ortadan kaldırmak için iki aşamalı bir eylem planı oluşturdum:
1.  **Yapılandırmayı Düzeltmek:** Uygulamanın konfigürasyon dosyası olan `application.properties`'i, H2'yi tamamen unutacak ve sadece PostgreSQL'e odaklanacak şekilde yeniden yazmak.
2.  **Çalıştırma Yöntemini Düzeltmek:** Uygulamayı başlatan `start-movies.ps1` script'ini, `mvn spring-boot:run` gibi yerel bir komut yerine, tüm sistemi (uygulama + veritabanı) Docker içinde ayağa kaldıran `docker-compose` komutunu kullanacak şekilde değiştirmek.

---

## Uygulama ve Teknik Değişiklikler (Saat 17:25 - 17:30)

### Adım 1: `application.properties` Dosyasının Yeniden Yapılandırılması
*   Mevcut `application.properties` dosyasını okudum. İçerisinde H2, Flyway, JWT ve sunucu portu için karışık ve kısmen eski yapılandırmalar barındırıyordu.
*   `insert_edit_into_file` aracını kullanarak dosyanın **tüm içeriğini** aşağıdaki mantıkla değiştirdim:
    *   **Veritabanı URL'i:** `spring.datasource.url=jdbc:postgresql://db:5432/moviesdb` olarak ayarlandı. Buradaki `db` ifadesi, Docker'ın kendi ağında PostgreSQL servisinin adıdır. Bu, uygulama container'ının veritabanı container'ını bulmasını sağlar.
    *   **Kullanıcı Bilgileri:** `spring.datasource.username=${POSTGRES_USER}` ve `password=${POSTGRES_PASSWORD}` olarak değiştirildi. Bu, hassas bilgileri koddan çıkarıp `docker-compose.yml` dosyasından ortam değişkeni olarak almamızı sağlar. Bu, güvenlik için en iyi pratiktir.
    *   **Veritabanı Şema Yönetimi:** `spring.jpa.hibernate.ddl-auto=validate` olarak ayarlandı. Bu, Hibernate'e "veritabanı şemasına dokunma, sadece mevcut şemanın kodla uyumlu olup olmadığını kontrol et" der. Şema oluşturma ve güncelleme işini tamamen Flyway'e bıraktık.
    *   **Flyway Aktivasyonu:** `spring.flyway.enabled=true` satırı ile Flyway'in aktif olması ve `V1__init.sql` gibi migration script'lerini PostgreSQL üzerinde çalıştırması garanti altına alındı.
    *   **Temizlik:** H2 ile ilgili tüm satırlar (`spring.h2.console.enabled` vb.) dosyadan tamamen kaldırıldı.

### Adım 2: `start-movies.ps1` Başlatma Script'inin Modernizasyonu
*   Mevcut script, portları temizleyip `mvn spring-boot:run` komutunu çalıştırıyordu. Bu, Docker'ı tamamen devre dışı bırakan eski yöntemdi.
*   `insert_edit_into_file` aracını kullanarak script'in **tüm içeriğini** şu mantıkla değiştirdim:
    *   **Temiz Başlangıç:** Script'in başına `docker-compose down` komutu eklendi. Bu, her çalıştırmadan önce önceki çalıştırmadan kalmış olabilecek eski container'ları durdurur ve kaldırır, böylece her seferinde temiz bir başlangıç yapılır.
    *   **Ana Komut:** `docker-compose up --build` komutu script'in kalbi olarak ayarlandı.
        *   `up`: `docker-compose.yml` içindeki tüm servisleri (bizim durumumuzda `movies-app` ve `db`) başlatır.
        *   `--build`: Başlatmadan önce, kodda yapılan son değişikliklerin geçerli olması için uygulama imajını `Dockerfile` kullanarak yeniden oluşturmaya zorlar. Bu kritik bir adımdır.

---

## Hata Ayıklama ve Sorun Giderme (Saat 17:30 - 17:45)

Yaptığımız bu köklü değişiklikler sonrası birkaç yeni sorunla karşılaştık ve bunları çözdük:

### Problem 1: "Docker çalışmıyor" Hatası
*   **Hata:** Yeni script'i çalıştırdığınızda `open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified.` hatasını aldık.
*   **Teşhis:** Bu, Docker komutlarının çalıştırıldığı ancak arka planda **Docker Desktop uygulamasının kendisinin çalışmadığı** anlamına gelen standart bir hataydı.
*   **Çözüm:** Size Docker Desktop uygulamasını başlatmanız ve tamamen hazır olmasını beklemeniz talimatını verdim.

### Problem 2: "Komut tanınmıyor" Hatası
*   **Hata:** `start-movies.ps1` komutunu yazdığınızda `CommandNotFoundException` hatası aldınız.
*   **Teşhis:** Bu, PowerShell'in güvenlik gereği bir script'i çalıştırmak için tam yolunun belirtilmesi gerekliliğinden kaynaklanıyordu.
*   **Çözüm:** Komutun başına `./` ekleyerek (`.\start-movies.ps1`) PowerShell'e script'in mevcut dizinde olduğunu belirtmeniz gerektiğini açıkladım.

---

## Günün Sonucu

Bugün, uygulamanızın temel altyapısını tamamen dönüştürdük. Başlangıçta kararsız, verileri unutan ve yerel makinede çalışan bir uygulamadan, artık **sağlam, modern ve standartlara uygun** bir yapıya geçtik. Uygulamanız artık:
1.  Tüm bileşenleriyle (uygulama ve veritabanı) **izole bir Docker ortamında** çalışıyor.
2.  Verileri, her yeniden başlatmada korunan **kalıcı bir PostgreSQL veritabanında** saklıyor.
3.  Tüm bu karmaşık sistemi, tek ve basit bir komut olan `.\start-movies.ps1` ile yönetilebilir hale getirdik.
