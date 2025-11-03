package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;
import edu.unicauca.components.RoundPanel;

/**
 *
 * @author laura
 */
public class StudentView extends JFrame {

    private JButton btnCerrarSesion;
    private JComboBox<String> comboMenu;
    private JLabel lblEstadoProyecto;
    private RoundPanel panelCard;

    public StudentView() {
        // Configuracion general
        setTitle("Universidad del Cauca - Panel Estudiante");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel de fondo
        JPanel panelFondo = new JPanel();
        panelFondo.setBackground(new Color(240, 240, 240));
        panelFondo.setLayout(null);
        add(panelFondo);

        // Cabecera superior
        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(new Color(15, 71, 151));
        panelHeader.setBounds(0, 0, 1200, 120);
        panelHeader.setLayout(null);
        panelFondo.add(panelHeader);

        // Logo
        JLabel lblLogo = new JLabel();
        lblLogo.setBounds(20, 10, 100, 100);
        ImageIcon logo = new ImageIcon("C:\\Universidad\\Semestre 6\\Ing software II\\Teoría\\Ing-Software-2\\Img\\100.png");
        Image img = logo.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblLogo.setIcon(new ImageIcon(img));
        panelHeader.add(lblLogo);

        // Titulos
        JLabel lblUni = new JLabel("Universidad");
        lblUni.setForeground(Color.WHITE);
        lblUni.setFont(new Font("Sylfaen", Font.PLAIN, 24));
        lblUni.setBounds(140, 20, 200, 30);
        panelHeader.add(lblUni);

        JLabel lblCauca = new JLabel("del Cauca");
        lblCauca.setForeground(Color.WHITE);
        lblCauca.setFont(new Font("Sylfaen", Font.PLAIN, 24));
        lblCauca.setBounds(140, 50, 200, 30);
        panelHeader.add(lblCauca);

        JLabel lblModulo = new JLabel("Gestión del Proceso de Trabajo de Grado");
        lblModulo.setForeground(Color.WHITE);
        lblModulo.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblModulo.setBounds(350, 35, 500, 30);
        panelHeader.add(lblModulo);

        JLabel lblPanel = new JLabel("Panel estudiante");
        lblPanel.setForeground(Color.WHITE);
        lblPanel.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblPanel.setBounds(850, 35, 250, 30);
        panelHeader.add(lblPanel);

        // Boton cerrar sesion
        btnCerrarSesion = new JButton("Cerrar sesión");
        btnCerrarSesion.setForeground(new Color(15, 78, 151));
        btnCerrarSesion.setBounds(1000, 70, 150, 35);
        panelHeader.add(btnCerrarSesion);

        // Panel principal redondeado
        panelCard = new RoundPanel(30, new Color(209, 223, 229), new Color(180, 180, 180), 2);
        panelCard.setBounds(250, 150, 900, 600);
        panelFondo.add(panelCard);
        panelCard.setLayout(null);

        // Etiqueta Estado del proyecto
        lblEstadoProyecto = new JLabel("ESTADO DEL PROYECTO", SwingConstants.CENTER);
        lblEstadoProyecto.setFont(new Font("Baskerville Old Face", Font.BOLD, 28));
        lblEstadoProyecto.setForeground(new Color(12, 62, 119));
        lblEstadoProyecto.setBounds(150, 20, 600, 40);
        panelCard.add(lblEstadoProyecto);

        // Combo menu
        JLabel lblMenu = new JLabel("Menú de usuario");
        lblMenu.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblMenu.setForeground(new Color(15, 71, 151));
        lblMenu.setBounds(50, 150, 200, 25);
        panelFondo.add(lblMenu);

        comboMenu = new JComboBox<>();
        comboMenu.setBounds(50, 180, 150, 30);
        panelFondo.add(comboMenu);
    }

    // Getters
    public JButton getBtnCerrarSesion() {
        return btnCerrarSesion;
    }

    public JComboBox<String> getComboMenu() {
        return comboMenu;
    }

    public JLabel getLblEstadoProyecto() {
        return lblEstadoProyecto;
    }

    public RoundPanel getPanelCard() {
        return panelCard;
    }

    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Módulo de estudiante", messageType);
        }
}
