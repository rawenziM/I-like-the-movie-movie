
package com.example.movies;

//import com.example.movies.config.SecurityConfig;
import com.example.movies.domain.Movie;
import com.example.movies.repo.MovieRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;
import org.springframework.transaction.annotation.Transactional;
import java.io.InputStream;
import java.util.List;
@SpringBootApplication
public class MoviesApplication {
  public static void main(String[] args) {
    SpringApplication.run(MoviesApplication.class, args);
  }
    @Bean
    @Transactional
    CommandLineRunner loadData(MovieRepository repo, ObjectMapper mapper, ResourceLoader loader) {
        return args -> {
            if (repo.count() > 0) {
                System.out.println("Veritabanında " + repo.count() + " film zaten mevcut.");
                return; // tabloda veri varsa tekrar yükleme
            }
            var res = loader.getResource("classpath:data.json");
            try (InputStream in = res.getInputStream()) {
                List<Movie> movies = mapper.readValue(in, new TypeReference<List<Movie>>() {});
                int loadedCount = 0;
                for (Movie m : movies) {
                    if (repo.findByTitle(m.getTitle()).isEmpty()) {
                        repo.save(m);  // JpaRepository.save(): INSERT operation
                        loadedCount++;
                    }
                }
                System.out.println("JSON dosyasından " + loadedCount + " film yüklendi.");
            }
        };
    }
}

