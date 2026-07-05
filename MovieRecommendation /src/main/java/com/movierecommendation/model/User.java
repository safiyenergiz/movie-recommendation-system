package com.movierecommendation.model;

/**
 * Represents a user with an ID and their movie ratings.
 * Ratings are stored as a LinkedList of RatingEntry (movieId -> rating).
 * A HashMap is also kept for fast rating lookup during similarity calculation.
 */
public class User {
    private String userId;
    private java.util.LinkedList<RatingEntry> ratings;
    private java.util.HashMap<Integer, Double> ratingMap;

    public User(String userId) {
        this.userId = userId;
        this.ratings = new java.util.LinkedList<>();
        this.ratingMap = new java.util.HashMap<>();
    }

    public void addRating(int movieId, double rating) {
        if (ratingMap.containsKey(movieId)) {
            ratingMap.put(movieId, rating);
            for (RatingEntry entry : ratings) {
                if (entry.getMovieId() == movieId) {
                    entry.setRating(rating);
                    return;
                }
            }
        }
        ratings.add(new RatingEntry(movieId, rating));
        ratingMap.put(movieId, rating);
    }

    public double getRating(int movieId) {
        Double rating = ratingMap.get(movieId);
        return rating == null ? 0.0 : rating;
    }

    public java.util.LinkedList<RatingEntry> getRatings() {
        return ratings;
    }

    public String getUserId() { return userId; }

    @Override
    public String toString() { return userId; }

    /**
     * Inner class representing a single movie rating entry.
     */
    public static class RatingEntry {
        private int movieId;
        private double rating;

        public RatingEntry(int movieId, double rating) {
            this.movieId = movieId;
            this.rating = rating;
        }

        public int getMovieId() { return movieId; }
        public double getRating() { return rating; }
        public void setRating(double rating) { this.rating = rating; }
    }
}
