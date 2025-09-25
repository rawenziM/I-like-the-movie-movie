
package com.example.movies.service;

import com.example.movies.dto.MovieDto;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.Delete;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.ResultScanner;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class MovieHBaseService {

    private final Connection connection;
    private static final TableName TN = TableName.valueOf("mc:movies");
    private static final byte[] CF = Bytes.toBytes("d");

    public MovieHBaseService(Connection connection) {
        this.connection = connection;
    }

    /** LIST (client-side filtre) */
    public List<MovieDto> fetchFromHBase(String q, Double imdbMin, String type, String director, int size) {
        List<MovieDto> out = new ArrayList<>();
        try (Table t = connection.getTable(TN)) {
            Scan scan = new Scan().addFamily(CF);
            try (ResultScanner rs = t.getScanner(scan)) {
                for (Result r : rs) {
                    MovieDto m = map(r);
                    if (m == null) continue;

                    if (q != null && !q.isBlank()) {
                        String qq = q.toLowerCase(Locale.ROOT);
                        if (m.getTitle() == null || !m.getTitle().toLowerCase(Locale.ROOT).contains(qq)) continue;
                    }
                    if (imdbMin != null) {
                        Double v = m.getImdbRating();
                        if (v == null || v < imdbMin) continue;
                    }
                    if (type != null && !type.isBlank()) {
                        if (m.getType() == null || !m.getType().equalsIgnoreCase(type)) continue;
                    }
                    if (director != null && !director.isBlank()) {
                        String dd = director.toLowerCase(Locale.ROOT);
                        if (m.getDirector() == null || !m.getDirector().toLowerCase(Locale.ROOT).contains(dd)) continue;
                    }

                    out.add(m);
                    if (out.size() >= size) break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("HBase read failed", e);
        }
        return out;
    }

    /** CREATE */
    public MovieDto create(MovieDto d) {
        String rowKey = (d.getRowKey() == null || d.getRowKey().isBlank())
                ? "m#" + UUID.randomUUID().toString().replace("-", "").substring(0, 8)
                : d.getRowKey();

        Put p = new Put(Bytes.toBytes(rowKey));
        putStr(p, "title", d.getTitle());
        putStr(p, "year", d.getYear());
        putStr(p, "rated", d.getRated());
        putStr(p, "released", d.getReleased());
        putStr(p, "runtime", d.getRuntime());
        putStr(p, "genre", d.getGenre());
        putStr(p, "director", d.getDirector());
        putStr(p, "writer", d.getWriter());
        putStr(p, "actors", d.getActors());
        putStr(p, "plot", d.getPlot());
        putStr(p, "language", d.getLanguage());
        putStr(p, "country", d.getCountry());
        putStr(p, "awards", d.getAwards());
        putStr(p, "poster", d.getPoster());
        putStr(p, "metascore", d.getMetascore());
        putStr(p, "imdbVotes", d.getImdbVotes());
        putStr(p, "imdbID", d.getImdbID());
        putStr(p, "type", d.getType()); // "movie" | "series"
        if (d.getImdbRating() != null) {
            p.addColumn(CF, Bytes.toBytes("imdbRating"), Bytes.toBytes(d.getImdbRating()));
        }

        try (Table t = connection.getTable(TN)) {
            t.put(p);
            
        } catch (IOException e) {
            throw new RuntimeException("HBase put failed", e);
        }

        d.setRowKey(rowKey);
        return d;
    }

    /** UPDATE (partial: sadece non-null / non-blank alanlar yazılır) */
    public MovieDto update(MovieDto d) {
        if (d.getRowKey() == null || d.getRowKey().isBlank()) {
            throw new IllegalArgumentException("rowKey gerekli");
        }
        Put p = new Put(Bytes.toBytes(d.getRowKey()));
        putStr(p, "title", d.getTitle());
        putStr(p, "year", d.getYear());
        putStr(p, "rated", d.getRated());
        putStr(p, "released", d.getReleased());
        putStr(p, "runtime", d.getRuntime());
        putStr(p, "genre", d.getGenre());
        putStr(p, "director", d.getDirector());
        putStr(p, "writer", d.getWriter());
        putStr(p, "actors", d.getActors());
        putStr(p, "plot", d.getPlot());
        putStr(p, "language", d.getLanguage());
        putStr(p, "country", d.getCountry());
        putStr(p, "awards", d.getAwards());
        putStr(p, "poster", d.getPoster());
        putStr(p, "metascore", d.getMetascore());
        putStr(p, "imdbVotes", d.getImdbVotes());
        putStr(p, "imdbID", d.getImdbID());
        putStr(p, "type", d.getType());
        if (d.getImdbRating() != null) {
            p.addColumn(CF, Bytes.toBytes("imdbRating"), Bytes.toBytes(d.getImdbRating()));
        }

        try (Table t = connection.getTable(TN)) {
            t.put(p);
        } catch (IOException e) {
            throw new RuntimeException("HBase update failed", e);
        }
        return d;
    }

    /** DELETE */
    public void deleteByRowKey(String rowKey) {
        if (rowKey == null || rowKey.isBlank()) {
            throw new IllegalArgumentException("rowKey gerekli");
        }
        Delete del = new Delete(Bytes.toBytes(rowKey));
        try (Table t = connection.getTable(TN)) {
            t.delete(del);
        } catch (IOException e) {
            throw new RuntimeException("HBase delete failed", e);
        }
    }

    /* helpers */
    private static void putStr(Put p, String q, String v) {
        if (v != null && !v.isBlank()) {
            p.addColumn(CF, Bytes.toBytes(q), Bytes.toBytes(v));
        }
    }

    private static MovieDto map(Result r) {
        if (r == null || r.isEmpty()) return null;
        MovieDto m = new MovieDto();
        m.setRowKey(Bytes.toString(r.getRow()));
        m.setTitle(str(r, "title"));
        m.setYear(str(r, "year"));
        m.setRated(str(r, "rated"));
        m.setReleased(str(r, "released"));
        m.setRuntime(str(r, "runtime"));
        m.setGenre(str(r, "genre"));
        m.setDirector(str(r, "director"));
        m.setWriter(str(r, "writer"));
        m.setActors(str(r, "actors"));
        m.setPlot(str(r, "plot"));
        m.setLanguage(str(r, "language"));
        m.setCountry(str(r, "country"));
        m.setAwards(str(r, "awards"));
        m.setPoster(str(r, "poster"));
        m.setMetascore(str(r, "metascore"));
        m.setImdbRating(parseDouble(str(r, "imdbRating")));
        m.setImdbVotes(str(r, "imdbVotes"));
        m.setImdbID(str(r, "imdbID"));
        m.setType(str(r, "type"));
        return m;
    }

    private static String str(Result r, String qual) {
        byte[] v = r.getValue(CF, Bytes.toBytes(qual));
        return v == null ? null : Bytes.toString(v);
    }

    private static Double parseDouble(String s) {
        try { return s == null ? null : Double.valueOf(s); }
        catch (Exception e) { return null; }
    }
}

