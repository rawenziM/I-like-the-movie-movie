# Movies Case Study (Spring Boot)

## Run
- Requires Java 17 and Maven.
```bash
mvn spring-boot:run
```

H2 Console: http://localhost:9090/h2  
JDBC URL: `jdbc:h2:mem:movies`

## Endpoints
- GET `/api/movies`
- POST `/api/movies`
- PUT `/api/movies/{id}`
- DELETE `/api/movies/{id}`
- GET `/api/movies/filter?imdbMin=8.5&type=MOVIE&director=Christopher%20Nolan`
- GET `/api/movies/search?q=break`

## Example create
```bash
curl -X POST http://localhost:8080/api/movies  -H "Content-Type: application/json"  -d '{"title":"The Dark Knight","director":"Christopher Nolan","writer":"Jonathan Nolan","imdbRating":9.0,"type":"MOVIE"}'
```
