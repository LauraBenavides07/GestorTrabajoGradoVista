package edu.unicauca.GestorTrabajoGrado;

import edu.unicauca.presentation.LoginFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author laura
 */
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true); // Reemplaza LoginFrame por tu clase del login
        });
    }
}
