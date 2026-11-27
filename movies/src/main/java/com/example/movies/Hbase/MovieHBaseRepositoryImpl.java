package com.example.movies.Hbase;

import com.example.movies.domain.Movie;
import com.example.movies.api.dto.MoviePatchDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * HBase implementation of MovieHBaseRepository.
 * Handles low-level HBase operations for movie data.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "hbase.enabled", havingValue = "true")
public class MovieHBaseRepositoryImpl implements MovieHBaseRepository {
    
    private final Connection connection;
    
    @Value("${movies.table:mc:movies}")
    private String tableName;
    
    private static final byte[] CF = Bytes.toBytes("d");
    private static final byte[] COL_TITLE = Bytes.toBytes("title");
    private static final byte[] COL_YEAR = Bytes.toBytes("year");
    private static final byte[] COL_RATED = Bytes.toBytes("rated");
    private static final byte[] COL_RELEASED = Bytes.toBytes("released");
    private static final byte[] COL_RUNTIME = Bytes.toBytes("runtime");
    private static final byte[] COL_GENRE = Bytes.toBytes("genre");
    private static final byte[] COL_DIRECTOR = Bytes.toBytes("director");
    private static final byte[] COL_WRITER = Bytes.toBytes("writer");
    private static final byte[] COL_ACTORS = Bytes.toBytes("actors");
    
    @Override
    public Optional<Movie> findByRowKey(String rowKey) throws IOException {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addFamily(CF);
            
            Result result = table.get(get);
            if (result.isEmpty()) {
                return Optional.empty();
            }
            
            Movie movie = Movie.builder()
                .rowKey(rowKey)
                .title(getStr(result, COL_TITLE))
                .year(getStr(result, COL_YEAR))
                .rated(getStr(result, COL_RATED))
                .released(getStr(result, COL_RELEASED))
                .runtime(getStr(result, COL_RUNTIME))
                .genre(getStr(result, COL_GENRE))
                .director(getStr(result, COL_DIRECTOR))
                .writer(getStr(result, COL_WRITER))
                .actors(getStr(result, COL_ACTORS))
                .build();
                
            return Optional.of(movie);
        }
    }
    
    @Override
    public void upsert(Movie movie) throws IOException {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Put put = new Put(Bytes.toBytes(movie.getRowKey()));
            
            putStr(put, COL_TITLE, movie.getTitle());
            putStr(put, COL_YEAR, movie.getYear());
            putStr(put, COL_RATED, movie.getRated());
            putStr(put, COL_RELEASED, movie.getReleased());
            putStr(put, COL_RUNTIME, movie.getRuntime());
            putStr(put, COL_GENRE, movie.getGenre());
            putStr(put, COL_DIRECTOR, movie.getDirector());
            putStr(put, COL_WRITER, movie.getWriter());
            putStr(put, COL_ACTORS, movie.getActors());
            
            table.put(put);
            log.debug("Upserted movie with rowKey: {}", movie.getRowKey());
        }
    }
    
    @Override
    public void patch(String rowKey, MoviePatchDto patch) throws IOException {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Put put = new Put(Bytes.toBytes(rowKey));
            
            if (patch.getTitle() != null) putStr(put, COL_TITLE, patch.getTitle());
            if (patch.getYear() != null) putStr(put, COL_YEAR, patch.getYear());
            if (patch.getRated() != null) putStr(put, COL_RATED, patch.getRated());
            if (patch.getReleased() != null) putStr(put, COL_RELEASED, patch.getReleased());
            if (patch.getRuntime() != null) putStr(put, COL_RUNTIME, patch.getRuntime());
            if (patch.getGenre() != null) putStr(put, COL_GENRE, patch.getGenre());
            if (patch.getDirector() != null) putStr(put, COL_DIRECTOR, patch.getDirector());
            if (patch.getWriter() != null) putStr(put, COL_WRITER, patch.getWriter());
            if (patch.getActors() != null) putStr(put, COL_ACTORS, patch.getActors());
            
            if (!put.isEmpty()) {
                table.put(put);
                log.debug("Patched movie with rowKey: {}", rowKey);
            }
        }
    }
    
    @Override
    public boolean delete(String rowKey) throws IOException {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            // Check if exists first
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addFamily(CF);
            Result result = table.get(get);
            
            if (result.isEmpty()) {
                return false;
            }
            
            Delete delete = new Delete(Bytes.toBytes(rowKey));
            table.delete(delete);
            log.debug("Deleted movie with rowKey: {}", rowKey);
            return true;
        }
    }
    
    @Override
    public List<Movie> scan(String startRow, int limit) throws IOException {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Scan scan = new Scan();
            scan.addFamily(CF);
            scan.setCaching(200);
            scan.setCacheBlocks(false);
            scan.setLimit(limit);
            
            if (startRow != null && !startRow.isEmpty()) {
                scan.withStartRow(Bytes.toBytes(startRow), false); // exclusive
            }
            
            List<Movie> movies = new ArrayList<>();
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (Result result : scanner) {
                    String rowKey = Bytes.toString(result.getRow());
                    Movie movie = Movie.builder()
                        .rowKey(rowKey)
                        .title(getStr(result, COL_TITLE))
                        .year(getStr(result, COL_YEAR))
                        .rated(getStr(result, COL_RATED))
                        .released(getStr(result, COL_RELEASED))
                        .runtime(getStr(result, COL_RUNTIME))
                        .genre(getStr(result, COL_GENRE))
                        .director(getStr(result, COL_DIRECTOR))
                        .writer(getStr(result, COL_WRITER))
                        .actors(getStr(result, COL_ACTORS))
                        .build();
                    movies.add(movie);
                }
            }
            
            log.debug("Scanned {} movies starting from: {}", movies.size(), startRow);
            return movies;
        }
    }
    
    private String getStr(Result result, byte[] column) {
        byte[] value = result.getValue(CF, column);
        return value != null ? Bytes.toString(value) : null;
    }
    
    private void putStr(Put put, byte[] column, String value) {
        if (value != null) {
            put.addColumn(CF, column, Bytes.toBytes(value));
        }
    }
}