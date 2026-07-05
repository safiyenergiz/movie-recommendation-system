package com.movierecommendation.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Alternating-row cell renderer for the recommendation JList.
 */
public class RecommendationCellRenderer extends DefaultListCellRenderer {

    private static final Color ROW_ODD  = new Color(255, 255, 255);
    private static final Color ROW_EVEN = new Color(255, 245, 249);
    private static final Color SEL_COLOR = new Color(235, 150, 185);

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value,
            int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);
        label.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        if (isSelected) {
            label.setBackground(SEL_COLOR);
            label.setForeground(Color.BLACK);
        } else {
            label.setBackground(index % 2 == 0 ? ROW_EVEN : ROW_ODD);
            label.setForeground(Color.DARK_GRAY);
        }
        return label;
    }
}
