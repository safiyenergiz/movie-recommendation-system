package com.movierecommendation.gui;

import com.movierecommendation.model.Movie;
import com.movierecommendation.model.User;
import com.movierecommendation.util.CSVReader;
import com.movierecommendation.util.RecommendationEngine;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Panel A – Get recommendations based on a selected target user.
 */
public class TargetUserPanel extends JPanel {

    private JComboBox<User>     cmbTargetUser;
    private JTextField          txtX;
    private JTextField          txtK;
    private JButton             btnGetRecommendations;
    private JList<String>       lstRecommendations;
    private DefaultListModel<String> listModel;
    private JLabel              lblStatus;

    private LinkedList<User>         allUsers;
    private LinkedList<User>         targetUsers;
    private HashMap<Integer, Movie>  movieMap;

    public TargetUserPanel(LinkedList<User> allUsers,
                           LinkedList<User> targetUsers,
                           HashMap<Integer, Movie> movieMap) {
        this.allUsers    = allUsers;
        this.targetUsers = targetUsers;
        this.movieMap    = movieMap;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(255, 245, 249));

        // ── Top control panel ─────────────────────────────────────────
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(new Color(255, 245, 249));
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 170, 195)),
                "Select Target User & Parameters",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 12)));

        topPanel.add(new JLabel("Target User:"));
        cmbTargetUser = new JComboBox<>();
        for (User u : targetUsers) cmbTargetUser.addItem(u);
        cmbTargetUser.setPreferredSize(new Dimension(160, 28));
        topPanel.add(cmbTargetUser);

        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(new JLabel("X (similar users):"));
        txtX = new JTextField("3", 4);
        topPanel.add(txtX);

        topPanel.add(new JLabel("K (movies per user):"));
        txtK = new JTextField("5", 4);
        topPanel.add(txtK);

        btnGetRecommendations = new JButton("Get Recommendations");
        btnGetRecommendations.setBackground(new Color(235, 150, 185));
        btnGetRecommendations.setForeground(Color.BLACK);
        btnGetRecommendations.setOpaque(true);
        btnGetRecommendations.setBorderPainted(true);
        btnGetRecommendations.setFocusPainted(false);
        btnGetRecommendations.setFont(new Font("SansSerif", Font.PLAIN, 12));
        topPanel.add(btnGetRecommendations);

        add(topPanel, BorderLayout.NORTH);

        // ── Results panel ─────────────────────────────────────────────
        listModel = new DefaultListModel<>();
        lstRecommendations = new JList<>(listModel);
        lstRecommendations.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lstRecommendations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstRecommendations.setCellRenderer(new RecommendationCellRenderer());

        JScrollPane scrollPane = new JScrollPane(lstRecommendations);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 170, 195)),
                "Top X × K Recommendations",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 12)));
        add(scrollPane, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────
        lblStatus = new JLabel("Select a target user and click 'Get Recommendations'.");
        lblStatus.setForeground(Color.GRAY);
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        add(lblStatus, BorderLayout.SOUTH);

        // ── Action ────────────────────────────────────────────────────
        btnGetRecommendations.addActionListener(e -> computeRecommendations());
    }

    private void computeRecommendations() {
        User targetUser = (User) cmbTargetUser.getSelectedItem();
        if (targetUser == null) {
            JOptionPane.showMessageDialog(this, "Please select a target user.");
            return;
        }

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

        listModel.clear();
        lblStatus.setText("Calculating recommendations...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                RecommendationEngine engine =
                        new RecommendationEngine(allUsers, movieMap);
                return engine.recommend(targetUser, X, K);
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
                    lblStatus.setText("Showing top " + X + " × " + K
                            + " = " + recs.size() + " recommendations for " + targetUser.getUserId());
                } catch (Exception ex) {
                    lblStatus.setText("Error: " + ex.getMessage());
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }
}
