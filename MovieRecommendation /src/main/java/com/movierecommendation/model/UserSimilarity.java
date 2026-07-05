package com.movierecommendation.model;

/**
 * Represents a user along with their similarity score to a target user.
 * Used for heap ordering.
 */
public class UserSimilarity implements Comparable<UserSimilarity> {
    private User user;
    private double similarity;

    public UserSimilarity(User user, double similarity) {
        this.user = user;
        this.similarity = similarity;
    }

    public User getUser() { return user; }
    public double getSimilarity() { return similarity; }

    /**
     * Higher similarity = higher priority (max-heap ordering).
     */
    @Override
    public int compareTo(UserSimilarity other) {
        return Double.compare(this.similarity, other.similarity);
    }

    @Override
    public String toString() {
        return user.getUserId() + " (sim=" + String.format("%.4f", similarity) + ")";
    }
}
