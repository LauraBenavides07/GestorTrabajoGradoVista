package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;

public class EvaluationDialog extends JDialog {

    private final String asignacionId;

    private JComboBox<String> resultadoComboBox;
    private JTextArea observacionesTextArea;
    private JButton submitButton;

    public EvaluationDialog(JFrame parent, String asignacionId, String anteproyectoTitulo) {
        super(parent, "Evaluar Anteproyecto: " + anteproyectoTitulo, true);
        this.asignacionId = asignacionId;
        initComponents();
        setSize(500, 400);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Asignación ID (Solo informativo)
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("ID Asignación:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(asignacionId), gbc);

        // 2. Resultado (ComboBox)
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Resultado:"), gbc);
        resultadoComboBox = new JComboBox<>(new String[]{"APROBADO", "MODIFICACIONES", "RECHAZADO"});
        gbc.gridx = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(resultadoComboBox, gbc);

        // 3. Observaciones (TextArea)
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Observaciones:"), gbc);
        observacionesTextArea = new JTextArea(8, 30);
        observacionesTextArea.setLineWrap(true);
        observacionesTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(observacionesTextArea);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panel.add(scrollPane, gbc);

        // 4. Botón Enviar
        submitButton = new JButton("Enviar Evaluación");
        submitButton.setBackground(new Color(15, 71, 151));
        submitButton.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weighty = 0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        panel.add(submitButton, gbc);

        this.add(panel);
        this.pack();
    }

    // Getters
    public JComboBox<String> getResultadoComboBox() { return resultadoComboBox; }
    public JTextArea getObservacionesTextArea() { return observacionesTextArea; }
    public JButton getSubmitButton() { return submitButton; }
    public String getAsignacionId() { return asignacionId; }
}