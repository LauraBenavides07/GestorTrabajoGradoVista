package edu.unicauca.presentation;

import edu.unicauca.components.RoundPanel;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagLayout;
import javax.swing.JScrollPane; // Importación necesaria
import javax.swing.JTable; // Importación necesaria
import presentation.interfaces.iGUICoordinator;

/**
 *
 * @author laura
 */
public class CoordinatorView extends JFrame implements iGUICoordinator {

    private JButton backLoginButton;
    private JComboBox<String> menuComboBox;
    private JComboBox<String> statusComboBox;
    private JComboBox<String> modalityComboBox;

    // NUEVOS COMPONENTES: Tabla y botón de asignación
    private JTable anteproyectoTable;
    private JButton assignEvaluatorsButton;
    private JScrollPane tableScrollPane;

    public CoordinatorView() {
        initComponents();
    }

    public JFrame getView() {
        return this;
    }

    public JButton getButtonBackLogin() {
        return backLoginButton;
    }

    // NUEVOS GETTERS PARA EL CONTROLADOR
    public JTable getAnteproyectoTable() {
        return anteproyectoTable;
    }

    public JButton getAssignEvaluatorsButton() {
        return assignEvaluatorsButton;
    }

    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Módulo de coordinador", messageType);
    }

    private void initComponents() {
        // --- Header Panel (sin cambios) ---
        javax.swing.JPanel headerPanel = new javax.swing.JPanel();
        headerPanel.setBackground(new Color(15, 71, 151));
        headerPanel.setPreferredSize(new Dimension(1234, 150));
        headerPanel.setLayout(null);

        JLabel logoLabel = new JLabel("LOGO");
        logoLabel.setBounds(20, 20, 100, 100);

        JLabel universityLabel1 = new JLabel("Universidad");
        universityLabel1.setForeground(Color.WHITE);
        universityLabel1.setBounds(140, 30, 200, 30);

        JLabel universityLabel2 = new JLabel("del Cauca");
        universityLabel2.setForeground(Color.WHITE);
        universityLabel2.setBounds(140, 70, 200, 30);

        JLabel titleLabel = new JLabel("Gestión del Proceso de Trabajo de Grado");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(400, 30, 500, 30);

        JLabel moduleLabel = new JLabel("Panel coordinador");
        moduleLabel.setForeground(Color.WHITE);
        moduleLabel.setBounds(400, 70, 500, 30);

        backLoginButton = new JButton("Cerrar sesión");
        backLoginButton.setBounds(1050, 50, 150, 35);

        headerPanel.add(logoLabel);
        headerPanel.add(universityLabel1);
        headerPanel.add(universityLabel2);
        headerPanel.add(titleLabel);
        headerPanel.add(moduleLabel);
        headerPanel.add(backLoginButton);

        // --- Menu Panel (sin cambios) ---
        javax.swing.JPanel menuPanel = new javax.swing.JPanel();
        menuPanel.setBackground(new Color(240, 240, 240));
        menuPanel.setLayout(null);
        menuPanel.setPreferredSize(new Dimension(300, 600));

        JLabel menuLabel = new JLabel("Menú de usuario");
        menuLabel.setBounds(20, 20, 200, 30);

        menuComboBox = new JComboBox<>();
        menuComboBox.setBounds(20, 60, 260, 30);

        menuPanel.add(menuLabel);
        menuPanel.add(menuComboBox);

        // --- Main Content Panel (RoundPanel) ---
        RoundPanel mainPanel = new RoundPanel(20, Color.WHITE);
        mainPanel.setBounds(340, 170, 800, 600);
        mainPanel.setLayout(null);

        JLabel titleFormatsLabel = new JLabel("Formatos A para evaluación");
        titleFormatsLabel.setBounds(200, 30, 400, 30);
        titleFormatsLabel.setForeground(new Color(12, 62, 119));

        JLabel statusLabel = new JLabel("Estado:");
        statusLabel.setBounds(50, 100, 100, 25);
        statusLabel.setForeground(new Color(12, 62, 119));

        statusComboBox = new JComboBox<>();
        statusComboBox.setBounds(150, 100, 150, 25);

        JLabel modalityLabel = new JLabel("Modalidad:");
        modalityLabel.setBounds(350, 100, 100, 25);
        modalityLabel.setForeground(new Color(12, 62, 119));

        modalityComboBox = new JComboBox<>();
        modalityComboBox.setBounds(450, 100, 150, 25);

        mainPanel.add(titleFormatsLabel);
        mainPanel.add(statusLabel);
        mainPanel.add(statusComboBox);
        mainPanel.add(modalityLabel);
        mainPanel.add(modalityComboBox);

        // --- AÑADIENDO LA TABLA Y EL BOTÓN ---
        String[] columnNames = {"ID", "Título", "Modalidad", "Estado"};
        Object[][] data = {};
        anteproyectoTable = new JTable(data, columnNames);
        tableScrollPane = new JScrollPane(anteproyectoTable);
        tableScrollPane.setBounds(50, 150, 700, 300);
        mainPanel.add(tableScrollPane);

        assignEvaluatorsButton = new JButton("Asignar Evaluadores");
        assignEvaluatorsButton.setBounds(580, 480, 170, 35);
        assignEvaluatorsButton.setBackground(new Color(15, 71, 151));
        assignEvaluatorsButton.setForeground(Color.WHITE);
        mainPanel.add(assignEvaluatorsButton);
        // --- FIN DE AÑADIDO ---


        // --- Contenedor principal (sin cambios) ---
        javax.swing.JPanel container = new javax.swing.JPanel();
        container.setLayout(null);

        headerPanel.setBounds(0, 0, 1234, 150);
        menuPanel.setBounds(20, 170, 300, 600);

        container.add(headerPanel);
        container.add(menuPanel);
        container.add(mainPanel);

        this.add(container);
        this.setSize(1234, 818);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
    }
}