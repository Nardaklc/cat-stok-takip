package catstok;

import catstok.ui.AnaPencere;

import javax.swing.*;
import java.awt.Color;

public class Main {

    public static void main(String[] args) {
        Color kart = new Color(30, 41, 59);
        UIManager.put("OptionPane.background", kart);
        UIManager.put("Panel.background", kart);
        UIManager.put("OptionPane.messageForeground", new Color(226, 232, 240));
        UIManager.put("Button.background", new Color(51, 65, 85));
        UIManager.put("Button.foreground", Color.WHITE);

        SwingUtilities.invokeLater(() -> new AnaPencere().setVisible(true));
    }
}
