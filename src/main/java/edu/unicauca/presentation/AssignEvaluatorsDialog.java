package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class AssignEvaluatorsDialog extends JDialog {

    private JComboBox<Map.Entry<Long, String>> evaluador1ComboBox;
    private JComboBox<Map.Entry<Long, String>> evaluador2ComboBox;
    private JButton assignButton;
    private JLabel anteproyectoIdLabel;

    public AssignEvaluatorsDialog(JFrame parent, String anteproyectoId) {
        super(parent, "Asignar Evaluadores a Anteproyecto " + anteproyectoId, true);
        // Inicializar el JLabel con el ID
        this.anteproyectoIdLabel = new JLabel(anteproyectoId);
        initComponents();
        this.setLocationRelativeTo(parent);
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) // Se añade "rawtypes" para el ListCellRenderer
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // CORRECCIÓN: Declaramos 'renderer' como ListCellRenderer (raw type) para evitar el error de tipos incompatibles.
        ListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

                Object displayValue = value;

                if (value instanceof Map.Entry) {
                    // El cast es seguro porque el JComboBox es genérico para Map.Entry
                    Map.Entry<Long, String> entry = (Map.Entry<Long, String>) value;
                    displayValue = entry.getValue(); // Muestra solo el nombre
                }

                // Llamamos a super con el valor que queremos mostrar (el String del nombre)
                return super.getListCellRendererComponent(list, displayValue, index, isSelected, cellHasFocus);
            }
        };

        // 1. Anteproyecto ID
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("ID Anteproyecto:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(anteproyectoIdLabel, gbc);

        // 2. Evaluador 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Evaluador 1:"), gbc);
        evaluador1ComboBox = new JComboBox<>();
        evaluador1ComboBox.setRenderer(renderer); // Usa el renderer corregido
        evaluador1ComboBox.setPreferredSize(new Dimension(250, 25));
        gbc.gridx = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(evaluador1ComboBox, gbc);

        // 3. Evaluador 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Evaluador 2:"), gbc);
        evaluador2ComboBox = new JComboBox<>();
        evaluador2ComboBox.setRenderer(renderer); // Usa el renderer corregido
        evaluador2ComboBox.setPreferredSize(new Dimension(250, 25));
        gbc.gridx = 1; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        panel.add(evaluador2ComboBox, gbc);

        // 4. Botón Asignar
        assignButton = new JButton("Asignar");
        assignButton.setBackground(new Color(15, 71, 151));
        assignButton.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.CENTER;
        panel.add(assignButton, gbc);

        this.add(panel);
        this.pack();
    }

    // Getters para el controlador
    public JComboBox<Map.Entry<Long, String>> getEvaluador1ComboBox() { return evaluador1ComboBox; }
    public JComboBox<Map.Entry<Long, String>> getEvaluador2ComboBox() { return evaluador2ComboBox; }
    public JButton getAssignButton() { return assignButton; }
    public String getAnteproyectoId() { return anteproyectoIdLabel.getText(); }
}