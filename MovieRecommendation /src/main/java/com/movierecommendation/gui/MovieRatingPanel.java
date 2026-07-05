package com.movierecommendation.gui;

import com.movierecommendation.model.Movie;
import com.movierecommendation.model.User;
import com.movierecommendation.util.RecommendationEngine;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Panel B – Get recommendations based on manually rated movies.
 * Shows a 5-row grid where the user selects a movie from a combo box
 * and enters a rating [1-5] for each row.
 */
public class MovieRatingPanel extends JPanel {

    private static final int GRID_ROWS = 5;

    private JComboBox<Movie>[] movieCombos;
    private JTextField[]       ratingFields;
    private JTextField         txtX;
    private JTextField         txtK;
    private JButton            btnGetRecommendations;
    private JList<String>      lstRecommendations;
    private DefaultListModel<String> listModel;
    private JLabel             lblStatus;

    private LinkedList<User>        allUsers;
    private HashMap<Integer, Movie> movieMap;
    private List<Movie>             randomMovies;

    @SuppressWarnings("unchecked")
    public MovieRatingPanel(LinkedList<User> allUsers,
                            HashMap<Integer, Movie> movieMap) {
        this.allUsers = allUsers;
        this.movieMap = movieMap;
        this.randomMovies = pickRandomMovies(10);

        movieCombos  = new JComboBox[GRID_ROWS];
        ratingFields = new JTextField[GRID_ROWS];

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(255, 245, 249));

        // ── Rating grid ───────────────────────────────────────────────
        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 170, 195)),
                "Rate 5 Movies  (rating 1–5)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Header row
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.8;
        JLabel hMovie = new JLabel("Movie");
        hMovie.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gridPanel.add(hMovie, gbc);

        gbc.gridx = 1; gbc.weightx = 0.2;
        JLabel hRating = new JLabel("Rating");
        hRating.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gridPanel.add(hRating, gbc);

        // Data rows
        for (int i = 0; i < GRID_ROWS; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1; gbc.weightx = 0.8;
            movieCombos[i] = new JComboBox<>();
            for (Movie m : randomMovies) movieCombos[i].addItem(m);
            movieCombos[i].setPreferredSize(new Dimension(280, 28));
            // Pre-select distinct movies
            if (i < randomMovies.size()) movieCombos[i].setSelectedIndex(i);
            gridPanel.add(movieCombos[i], gbc);

            gbc.gridx = 1; gbc.weightx = 0.2;
            ratingFields[i] = new JTextField("", 4);
            ratingFields[i].setHorizontalAlignment(JTextField.CENTER);
            gridPanel.add(ratingFields[i], gbc);
        }

        // ── Parameter row ─────────────────────────────────────────────
        JPanel paramPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        paramPanel.setBackground(Color.WHITE);

        paramPanel.add(new JLabel("X (similar users):"));
        txtX = new JTextField("3", 4);
        paramPanel.add(txtX);

        paramPanel.add(new JLabel("K (movies per user):"));
        txtK = new JTextField("5", 4);
        paramPanel.add(txtK);

        btnGetRecommendations = new JButton("Get Recommendations");
        btnGetRecommendations.setBackground(new Color(235, 150, 185));
        btnGetRecommendations.setForeground(Color.BLACK);
        btnGetRecommendations.setOpaque(true);
        btnGetRecommendations.setBorderPainted(true);
        btnGetRecommendations.setFocusPainted(false);
        btnGetRecommendations.setFont(new Font("SansSerif", Font.PLAIN, 12));
        paramPanel.add(btnGetRecommendations);

        gbc.gridx = 0; gbc.gridy = GRID_ROWS + 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        gridPanel.add(paramPanel, gbc);

        add(gridPanel, BorderLayout.NORTH);

        // ── Results ───────────────────────────────────────────────────
        listModel = new DefaultListModel<>();
        lstRecommendations = new JList<>(listModel);
        lstRecommendations.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lstRecommendations.setCellRenderer(new RecommendationCellRenderer());

        JScrollPane scrollPane = new JScrollPane(lstRecommendations);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 170, 195)),
                "Recommendations",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 12)));
        add(scrollPane, BorderLayout.CENTER);

        // ── Status ────────────────────────────────────────────────────
        lblStatus = new JLabel("Select movies, enter ratings, then click 'Get Recommendations'.");
        lblStatus.setForeground(Color.GRAY);
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        add(lblStatus, BorderLayout.SOUTH);

        // ── Action ────────────────────────────────────────────────────
        btnGetRecommendations.addActionListener(e -> computeRecommendations());
    }

    private void computeRecommendations() {
        int X, K;
        try {
            X = Integer.parseInt(txtX.getText().trim());
            K = Integer.parseInt(txtK.getText().trim());
            if (X <= 0 || K <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "X and K must be positive integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate unique selections and ratings
        Set<Integer> selectedIds = new HashSet<>();
        int[]    movieIds    = new int[GRID_ROWS];
        double[] ratingVector = new double[GRID_ROWS];

        for (int i = 0; i < GRID_ROWS; i++) {
            Movie selected = (Movie) movieCombos[i].getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a movie in row " + (i + 1));
                return;
            }
            if (!selectedIds.add(selected.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Each movie must be selected only once. Duplicate: " + selected.getName(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            movieIds[i] = selected.getId();

            String ratingStr = ratingFields[i].getText().trim();
            if (ratingStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a rating (1–5) for '" + selected.getName() + "'",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                int r = Integer.parseInt(ratingStr);
                if (r < 1 || r > 5) throw new NumberFormatException();
                ratingVector[i] = r;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Rating must be an integer between 1 and 5 for row " + (i + 1),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        listModel.clear();
        lblStatus.setText("Calculating recommendations...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        final int[] finalMovieIds     = movieIds;
        final double[] finalRatingVec = ratingVector;
        final int finalX = X, finalK = K;

        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                RecommendationEngine engine =
                        new RecommendationEngine(allUsers, movieMap);
                return engine.recommend(finalMovieIds, finalRatingVec, finalX, finalK);
            }

            @Override
            protected void done() {
                try {
                    List<String> recs = get();
                    listModel.clear();
                    if (recs.isEmpty()) {
                        listModel.addElement("No recommendations found.");
                    } else {
                        for (int i = 0; i < recs.size(); i++) {
                            listModel.addElement((i + 1) + ".  " + recs.get(i));
                        }
                    }
                    lblStatus.setText("Showing top " + finalX + " × " + finalK
                            + " = " + recs.size() + " recommendations.");
                } catch (Exception ex) {
                    lblStatus.setText("Error: " + ex.getMessage());
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    /** Picks up to 10 random movies from the movie map. */
    private List<Movie> pickRandomMovies(int count) {
        List<Movie> all = new ArrayList<>(movieMap.values());
        Collections.shuffle(all, new Random());
        return all.subList(0, Math.min(count, all.size()));
    }
}
