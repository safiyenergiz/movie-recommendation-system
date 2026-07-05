package com.movierecommendation.util;

import com.movierecommendation.model.Movie;
import com.movierecommendation.model.User;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Utility class for reading CSV data files.
 */
public class CSVReader {

    /**
     * Reads main_data.csv or target_user.csv.
     * Expected format:
     *   user_id, movieId1, movieId2, ...
     *   1, 5, 3, 0, ...
     */
    public static LinkedList<User> readUsers(String filePath) throws IOException {
        LinkedList<User> users = new LinkedList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String headerLine = br.readLine();
            if (headerLine == null) return users;

            String[] headers = parseCsvLine(removeBom(headerLine));
            if (headers.length < 2) return users;

            int[] movieIds = new int[headers.length - 1];
            for (int i = 1; i < headers.length; i++) {
                movieIds[i - 1] = Integer.parseInt(headers[i].trim());
            }

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length == 0 || parts[0].trim().isEmpty()) continue;

                User user = new User(parts[0].trim());

                for (int i = 1; i < parts.length && (i - 1) < movieIds.length; i++) {
                    String value = parts[i].trim();
                    double rating = value.isEmpty() ? 0.0 : Double.parseDouble(value);
                    if (rating > 0.0) {
                        user.addRating(movieIds[i - 1], rating);
                    }
                }
                users.add(user);
            }
        }
        return users;
    }

    /**
     * Reads movies.csv.
     * Expected format:
     *   movieId,title,genres
     * Only movieId and title are required; genres are ignored.
     */
    public static HashMap<Integer, Movie> readMovies(String filePath) throws IOException {
        HashMap<Integer, Movie> movies = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String headerLine = br.readLine();
            if (headerLine == null) return movies;

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length < 2) continue;

                int id = Integer.parseInt(parts[0].trim());
                String title = parts[1].trim();
                movies.put(id, new Movie(id, title));
            }
        }
        return movies;
    }

    private static String removeBom(String text) {
        if (text != null && text.startsWith("\uFEFF")) {
            return text.substring(1);
        }
        return text;
    }

    /**
     * Small CSV parser that supports quoted fields and commas inside quotes.
     */
    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }
}
