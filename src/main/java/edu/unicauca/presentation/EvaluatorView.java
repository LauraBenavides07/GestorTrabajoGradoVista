package edu.unicauca.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import edu.unicauca.components.RoundPanel;

/**
 * Vista dedicada al rol de Evaluador/Docente que debe revisar anteproyectos.
 * Muestra la lista de asignaciones pendientes.
 */
public class EvaluatorView extends JFrame {

    private JTable reviewsTable;
    private JButton evaluateButton;
    private JButton btnBackLogin;

    public EvaluatorView() {
        setTitle("Universidad del Cauca - Panel Evaluador");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel panelFondo = new JPanel();
        panelFondo.setBackground(new Color(240, 240, 240));
        panelFondo.setLayout(null);
        add(panelFondo);

        // Cabecera (similar a TeacherView)
        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(new Color(15, 71, 151));
        panelHeader.setBounds(0, 0, 1000, 100);
        panelHeader.setLayout(null);
        panelFondo.add(panelHeader);

        JLabel lblModulo = new JLabel("Gestión de Evaluaciones de Trabajo de Grado");
        lblModulo.setForeground(Color.WHITE);
        lblModulo.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblModulo.setBounds(50, 35, 600, 30);
        panelHeader.add(lblModulo);

        JLabel lblPanel = new JLabel("Panel Evaluador");
        lblPanel.setForeground(Color.WHITE);
        lblPanel.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblPanel.setBounds(700, 35, 250, 30);
        panelHeader.add(lblPanel);

        btnBackLogin = new JButton("Cerrar sesión");
        btnBackLogin.setForeground(new Color(15, 78, 151));
        btnBackLogin.setBounds(820, 55, 150, 35);
        panelHeader.add(btnBackLogin);

        // Panel principal redondeado para las asignaciones
        RoundPanel panelCard = new RoundPanel(30, new Color(209, 223, 229), new Color(180, 180, 180), 2);
        panelCard.setBounds(50, 120, 900, 480);
        panelFondo.add(panelCard);
        panelCard.setLayout(new BorderLayout(10, 10));

        JLabel lblTitleCard = new JLabel("Anteproyectos Asignados para Evaluación", SwingConstants.CENTER);
        lblTitleCard.setForeground(new Color(15, 78, 151));
        lblTitleCard.setFont(new Font("Baskerville Old Face", Font.BOLD, 24));
        panelCard.add(lblTitleCard, BorderLayout.NORTH);

        // Tabla
        reviewsTable = new JTable(new DefaultTableModel(new Object[]{"ID Asignación", "Título Anteproyecto", "Fecha Asignación", "Estado"}, 0));
        reviewsTable.setFillsViewportHeight(true);
        reviewsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(reviewsTable);
        panelCard.add(scrollPane, BorderLayout.CENTER);

        // Panel para el botón
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        evaluateButton = new JButton("Evaluar Anteproyecto Seleccionado");
        evaluateButton.setBackground(new Color(15, 78, 151));
        evaluateButton.setForeground(Color.WHITE);
        buttonPanel.add(evaluateButton);
        panelCard.add(buttonPanel, BorderLayout.SOUTH);
    }

    // Getters para el controlador
    public JTable getReviewsTable() { return reviewsTable; }
    public JButton getEvaluateButton() { return evaluateButton; }
    public JButton getBtnBackLogin() { return btnBackLogin; }

    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Módulo de Evaluador", messageType);
    }

    // Método para poblar la tabla (útil para el controlador)
    public void setTableModel(DefaultTableModel model) {
        this.reviewsTable.setModel(model);
    }
}