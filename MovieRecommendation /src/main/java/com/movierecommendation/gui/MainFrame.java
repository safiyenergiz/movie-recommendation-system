package com.movierecommendation.gui;

import com.movierecommendation.model.Movie;
import com.movierecommendation.model.User;
import com.movierecommendation.util.CSVReader;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * Main application window with two tabs:
 *   Tab A – Recommend by target user
 *   Tab B – Recommend by movie ratings
 */
public class MainFrame extends JFrame {

    // Adjust these paths to match your environment
    private static final String MAIN_DATA_PATH   = "data/main_data.csv";
    private static final String TARGET_USER_PATH = "data/target_user.csv";
    private static final String MOVIES_PATH      = "data/movies.csv";

    public MainFrame() {
        super("Movie Recommendation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 560);
        setMinimumSize(new Dimension(650, 480));
        setLocationRelativeTo(null);
        setIconImage(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        initUI();
    }

    private void initUI() {
        LinkedList<User>        allUsers;
        LinkedList<User>        targetUsers;
        HashMap<Integer, Movie> movieMap;

        // ── Load data ─────────────────────────────────────────────────
        try {
            allUsers    = CSVReader.readUsers(resolveDataPath(MAIN_DATA_PATH));
            targetUsers = CSVReader.readUsers(resolveDataPath(TARGET_USER_PATH));
            movieMap    = CSVReader.readMovies(resolveDataPath(MOVIES_PATH));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Failed to load data files:\n" + ex.getMessage()
                    + "\n\nMake sure the data/ folder is in the working directory.",
                    "Data Load Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        header.setBackground(new Color(245, 190, 210));
        JLabel title = new JLabel("Movie Recommendation System");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(80, 50, 60));
        header.add(title);

        JLabel sub = new JLabel("Recommendation Program");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(120, 80, 95));
        header.add(sub);

        add(header, BorderLayout.NORTH);

        // ── Tabs ──────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabs.setBorder(new EmptyBorder(5, 5, 5, 5));

        tabs.addTab("  Target User  ",
                new ImageIcon(),
                new TargetUserPanel(allUsers, targetUsers, movieMap),
                "Recommend movies for a target user");

        tabs.addTab("  Movie Ratings  ",
                new ImageIcon(),
                new MovieRatingPanel(allUsers, movieMap),
                "Recommend movies using movie ratings");

        add(tabs, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────
        JLabel footer = new JLabel(
                "  Data: " + allUsers.size() + " users · "
                + movieMap.size() + " movies · "
                + targetUsers.size() + " target user(s) loaded");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(new EmptyBorder(4, 10, 4, 10));
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Tries to locate a data file relative to the JAR or working directory.
     */
    private String resolveDataPath(String relativePath) {
        // 1. Try working directory
        File f = new File(relativePath);
        if (f.exists()) return f.getAbsolutePath();

        // 2. Try next to the JAR
        File jarDir = new File(MainFrame.class.getProtectionDomain()
                .getCodeSource().getLocation().getPath()).getParentFile();
        File f2 = new File(jarDir, relativePath);
        if (f2.exists()) return f2.getAbsolutePath();

        // Return as-is and let the reader throw a meaningful error
        return relativePath;
    }

    // ------------------------------------------------------------------ //
    //  Entry point
    // ------------------------------------------------------------------ //

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
