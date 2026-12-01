package org.example;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DishwasherGuiApp app = new DishwasherGuiApp();
            app.setVisible(true);
        });
    }
}
