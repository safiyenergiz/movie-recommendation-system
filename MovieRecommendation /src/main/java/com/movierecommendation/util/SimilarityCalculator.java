package com.movierecommendation.util;

import com.movierecommendation.model.User;

/**
 * Computes cosine similarity between two users based on their movie ratings.
 *
 * cosine_similarity(A, B) = (A · B) / (||A|| * ||B||)
 */
public class SimilarityCalculator {

    /**
     * Compute cosine similarity between two User objects.
     * Only considers movies rated by both users (for dot product),
     * but uses all rated movies for the magnitude computation.
     */
    public static double cosineSimilarity(User userA, User userB) {
        double dotProduct   = 0.0;
        double magnitudeA   = 0.0;
        double magnitudeB   = 0.0;

        // Calculate dot product using userA's ratings as reference
        for (User.RatingEntry entryA : userA.getRatings()) {
            double ratingB = userB.getRating(entryA.getMovieId());
            dotProduct  += entryA.getRating() * ratingB;
            magnitudeA  += entryA.getRating() * entryA.getRating();
        }

        // Calculate userB's magnitude separately
        for (User.RatingEntry entryB : userB.getRatings()) {
            magnitudeB += entryB.getRating() * entryB.getRating();
        }

        magnitudeA = Math.sqrt(magnitudeA);
        magnitudeB = Math.sqrt(magnitudeB);

        if (magnitudeA == 0.0 || magnitudeB == 0.0) return 0.0;
        return dotProduct / (magnitudeA * magnitudeB);
    }

    /**
     * Compute cosine similarity between a User and a raw ratings array.
     * The array index corresponds to (movieId - 1).
     */
    public static double cosineSimilarity(User user, double[] ratingVector, int[] movieIds) {
        double dotProduct = 0.0;
        double magnitudeU = 0.0;
        double magnitudeV = 0.0;

        for (int i = 0; i < movieIds.length; i++) {
            double ratingU = user.getRating(movieIds[i]);
            double ratingV = ratingVector[i];
            dotProduct  += ratingU * ratingV;
            magnitudeU  += ratingU * ratingU;
            magnitudeV  += ratingV * ratingV;
        }

        magnitudeU = Math.sqrt(magnitudeU);
        magnitudeV = Math.sqrt(magnitudeV);

        if (magnitudeU == 0.0 || magnitudeV == 0.0) return 0.0;
        return dotProduct / (magnitudeU * magnitudeV);
    }
}
