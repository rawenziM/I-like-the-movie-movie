package com.example.movies.repo;

import com.example.movies.dto.MovieDto;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Repository
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseMovieRepository {
  private final Connection connection;
  private static final TableName TABLE = TableName.valueOf("mc:movies");
  private static final byte[] CF = Bytes.toBytes("d");

  public HBaseMovieRepository(Connection connection){
      this.connection = connection;
  }

  public MovieDto get(String rowKey) throws IOException {
    try (Table table = connection.getTable(TABLE)) {
      Result r = table.get(new Get(Bytes.toBytes(rowKey)));
      if (r == null || r.isEmpty()) return null;
      return toDto(rowKey, r);
    }
  }

  public List<MovieDto> scan(String start, String stop) throws IOException {
    try (Table table = connection.getTable(TABLE)) {
      Scan scan = new Scan().addFamily(CF);
      if (start != null && !start.isBlank()) scan.withStartRow(Bytes.toBytes(start));
      if (stop  != null && !stop.isBlank())  scan.withStopRow(Bytes.toBytes(stop));
      List<MovieDto> out = new ArrayList<>();
      try (ResultScanner rs = table.getScanner(scan)) {
        for (Result r : rs) {
          String rowKey = Bytes.toString(r.getRow());
          out.add(toDto(rowKey, r));
        }
      }
      return out;
    }
  }

  private static MovieDto toDto(String rowKey, Result r){
    MovieDto m = new MovieDto();
    m.setRowKey(rowKey);
    m.setTitle(get(r,"title"));     m.setYear(get(r,"year"));
    m.setRated(get(r,"rated"));     m.setReleased(get(r,"released"));
    m.setRuntime(get(r,"runtime")); m.setGenre(get(r,"genre"));
    m.setDirector(get(r,"director")); m.setWriter(get(r,"writer"));
    m.setActors(get(r,"actors"));   m.setPlot(get(r,"plot"));
    m.setLanguage(get(r,"language")); m.setCountry(get(r,"country"));
    m.setAwards(get(r,"awards"));   m.setPoster(get(r,"poster"));
    m.setMetascore(get(r,"metascore"));
    String imdbRatingStr = get(r,"imdbRating");
    // güvenli parse
    Double imdbVal = null;
    if (imdbRatingStr != null) {
      try { imdbVal = Double.valueOf(imdbRatingStr); } catch (NumberFormatException ex) { imdbVal = null; }
    }
    m.setImdbRating(imdbVal);
    m.setImdbVotes(get(r,"imdbVotes"));
    m.setImdbID(get(r,"imdbID"));   m.setType(get(r,"type"));
    return m;
  }

  private static String get(Result r, String q){
    byte[] v = r.getValue(CF, Bytes.toBytes(q));
    return v == null ? null : Bytes.toString(v);
  }
}