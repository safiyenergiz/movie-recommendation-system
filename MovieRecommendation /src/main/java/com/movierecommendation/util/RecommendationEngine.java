package com.movierecommendation.util;

import com.movierecommendation.heap.MaxHeap;
import com.movierecommendation.model.Movie;
import com.movierecommendation.model.User;
import com.movierecommendation.model.UserSimilarity;

import java.util.*;

/**
 * Core recommendation logic.
 * Builds a MaxHeap of similar users and extracts top-K movie recommendations.
 */
public class RecommendationEngine {

    private LinkedList<User> allUsers;
    private HashMap<Integer, Movie> movieMap;

    public RecommendationEngine(LinkedList<User> allUsers, HashMap<Integer, Movie> movieMap) {
        this.allUsers = allUsers;
        this.movieMap = movieMap;
    }

    // ------------------------------------------------------------------ //
    //  Mode A: Recommend based on a target User object
    // ------------------------------------------------------------------ //

    /**
     * @param targetUser  the target user
     * @param X           number of most similar users to consider
     * @param K           number of top-rated movies per similar user
     * @return list of recommended movie names (X * K entries)
     */
    public List<String> recommend(User targetUser, int X, int K) {
        MaxHeap<UserSimilarity> heap = buildHeap(targetUser);
        return extractRecommendations(heap, targetUser, X, K);
    }

    // ------------------------------------------------------------------ //
    //  Mode B: Recommend based on a raw rating vector
    // ------------------------------------------------------------------ //

    /**
     * @param movieIds    movie IDs corresponding to positions in ratingVector
     * @param ratingVector user's ratings for those movies
     * @param X           number of most similar users to consider
     * @param K           number of top-rated movies per similar user
     * @return list of recommended movie names (X * K entries)
     */
    public List<String> recommend(int[] movieIds, double[] ratingVector, int X, int K) {
        MaxHeap<UserSimilarity> heap = buildHeap(movieIds, ratingVector);

        // Build a synthetic target user so we can filter already-rated movies
        User syntheticTarget = new User("__target__");
        for (int i = 0; i < movieIds.length; i++) {
            syntheticTarget.addRating(movieIds[i], ratingVector[i]);
        }
        return extractRecommendations(heap, syntheticTarget, X, K);
    }

    // ------------------------------------------------------------------ //
    //  Heap construction helpers
    // ------------------------------------------------------------------ //

    private MaxHeap<UserSimilarity> buildHeap(User targetUser) {
        MaxHeap<UserSimilarity> heap = new MaxHeap<>(allUsers.size());
        for (User u : allUsers) {
            if (u.getUserId().equals(targetUser.getUserId())) continue;
            double sim = SimilarityCalculator.cosineSimilarity(targetUser, u);
            heap.insert(new UserSimilarity(u, sim));
        }
        return heap;
    }

    private MaxHeap<UserSimilarity> buildHeap(int[] movieIds, double[] ratingVector) {
        MaxHeap<UserSimilarity> heap = new MaxHeap<>(allUsers.size());
        for (User u : allUsers) {
            double sim = SimilarityCalculator.cosineSimilarity(u, ratingVector, movieIds);
            heap.insert(new UserSimilarity(u, sim));
        }
        return heap;
    }

    // ------------------------------------------------------------------ //
    //  Movie extraction
    // ------------------------------------------------------------------ //

    /**
     * Extracts X most similar users from the heap, picks their K highest-rated
     * movies (excluding movies already rated by the target user).
     */
    private List<String> extractRecommendations(MaxHeap<UserSimilarity> heap,
                                                 User targetUser,
                                                 int X, int K) {
        List<String> recommendations = new ArrayList<>();
        Set<Integer> ratedByTarget   = getRatedMovieIds(targetUser);

        int usersProcessed = 0;
        while (!heap.isEmpty() && usersProcessed < X) {
            UserSimilarity us   = heap.extractMax();
            User similarUser    = us.getUser();

            // Get K highest-rated movies from this user
            List<Map.Entry<Integer, Double>> sorted = getSortedRatings(similarUser, ratedByTarget);

            int added = 0;
            for (Map.Entry<Integer, Double> entry : sorted) {
                if (added >= K) break;
                int movieId = entry.getKey();
                Movie movie = movieMap.get(movieId);
                if (movie != null) {
                    recommendations.add(movie.getName()
                            + "  [rated " + String.format("%.0f", entry.getValue())
                            + " by " + similarUser.getUserId() + "]");
                    added++;
                }
            }
            usersProcessed++;
        }
        return recommendations;
    }

    /**
     * Returns the set of movie IDs that the target user has already rated (rating > 0).
     */
    private Set<Integer> getRatedMovieIds(User user) {
        Set<Integer> ids = new HashSet<>();
        for (User.RatingEntry entry : user.getRatings()) {
            if (entry.getRating() > 0) ids.add(entry.getMovieId());
        }
        return ids;
    }

    /**
     * Returns a list of (movieId, rating) entries sorted descending by rating,
     * excluding movies in the exclusion set.
     */
    private List<Map.Entry<Integer, Double>> getSortedRatings(User user, Set<Integer> exclude) {
        Map<Integer, Double> map = new LinkedHashMap<>();
        for (User.RatingEntry entry : user.getRatings()) {
            if (entry.getRating() > 0 && !exclude.contains(entry.getMovieId())) {
                map.put(entry.getMovieId(), entry.getRating());
            }
        }
        List<Map.Entry<Integer, Double>> list = new ArrayList<>(map.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue())); // descending
        return list;
    }
}
