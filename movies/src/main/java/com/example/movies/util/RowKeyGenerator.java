package com.example.movies.util;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Utility for generating HBase row keys for movies.
 * Implements the strategy: imdbID or m#<year>#<slug(title)>
 */
@Component
public class RowKeyGenerator {
    
    private static final Pattern NON_ASCII = Pattern.compile("[^\\p{ASCII}]");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-zA-Z0-9]");
    
    /**
     * Generate row key for a movie
     * @param title Movie title
     * @param year Release year
     * @return Generated row key in format m#<year>#<slug(title)>
     */
    public String generate(String title, String year) {
        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("Title is required for row key generation");
        }
        
        String slug = createSlug(title);
        String safeYear = StringUtils.hasText(year) ? year : "0000";
        
        return String.format("m#%s#%s", safeYear, slug);
    }
    
    /**
     * Create URL-safe slug from title
     * Example: "Fight Club" -> "fight_club"
     */
    private String createSlug(String title) {
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD);
        String ascii = NON_ASCII.matcher(normalized).replaceAll("");
        String alphanumeric = NON_ALPHANUMERIC.matcher(ascii).replaceAll("_");
        
        return alphanumeric.toLowerCase()
            .replaceAll("_{2,}", "_")  // Multiple underscores to single
            .replaceAll("^_+|_+$", "") // Trim underscores
            .substring(0, Math.min(alphanumeric.length(), 50)); // Max 50 chars
    }
    
    /**
     * Extract year from row key
     * @param rowKey Row key in format m#<year>#<slug>
     * @return Year or null if not found
     */
    public String extractYear(String rowKey) {
        if (rowKey != null && rowKey.startsWith("m#")) {
            String[] parts = rowKey.split("#");
            if (parts.length >= 2) {
                return parts[1];
            }
        }
        return null;
    }
    
    /**
     * Extract slug from row key
     * @param rowKey Row key in format m#<year>#<slug>
     * @return Slug or null if not found
     */
    public String extractSlug(String rowKey) {
        if (rowKey != null && rowKey.startsWith("m#")) {
            String[] parts = rowKey.split("#");
            if (parts.length >= 3) {
                return parts[2];
            }
        }
        return null;
    }
}