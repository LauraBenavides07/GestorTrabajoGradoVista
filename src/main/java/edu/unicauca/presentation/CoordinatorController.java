package edu.unicauca.presentation;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import presentation.interfaces.iGUICoordinatorController;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.JComboBox;

/**
 * Implementación del controlador para la vista del Jefe de Departamento/Coordinador.
 */
public class CoordinatorController implements iGUICoordinatorController {

    private final CoordinatorView view;
    private final Gson gson = new Gson();
    private Map<Long, String> evaluadoresMap;

    public CoordinatorController(CoordinatorView view) {
        this.view = view;
        this.evaluadoresMap = new HashMap<>();
    }

    @Override
    public void run() {
        view.setVisible(true);
        view.getButtonBackLogin().addActionListener(e -> logout(view));
        view.getAssignEvaluatorsButton().addActionListener(this::handleAssignEvaluatorsAction);

        loadInitialData();
    }

    @Override
    public void logout(CoordinatorView prmGUICoordinator) {
        prmGUICoordinator.dispose();
        // new LoginFrame().setVisible(true); // Descomentar si tienes la clase LoginFrame
        JOptionPane.showMessageDialog(null, "Sesión cerrada exitosamente");
    }

    private void loadInitialData() {
        try {
            // 1. Cargar Anteproyectos (Puede fallar si no hay datos)
            String anteproyectosJson = ApiClient.listarAnteproyectos();
            populateAnteproyectosTable(anteproyectosJson);

            // 2. Cargar Docentes/Evaluadores (Usando el MOCK en ApiClient)
            String docentesJson = ApiClient.listarDocentes();
            populateEvaluadoresMap(docentesJson);

        } catch (IOException e) {
            view.showMessage("Error al cargar datos iniciales: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // =========================================================================
    // HELPER PARA EXTRACCIÓN SEGURA DE JSON (Soluciona el NullPointerException)
    // =========================================================================

    /**
     * Extrae de forma segura un String de un JsonObject, devolviendo "N/A" si es nulo o no existe.
     */
    private String safeGetString(JsonObject json, String key) {
        if (json.has(key) && !json.get(key).isJsonNull()) {
            JsonElement element = json.get(key);
            // Manejar casos donde el valor puede ser un número (ID) y se espera String
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
                return element.getAsString();
            }
            return element.getAsString();
        }
        return "N/A";
    }

    // =========================================================================
    // MÉTODOS DE POBLACIÓN DE DATOS
    // =========================================================================

    private void populateAnteproyectosTable(String jsonResponse) {
        try {
            JsonObject response = gson.fromJson(jsonResponse, JsonObject.class);
            JsonArray content = response.getAsJsonArray("content");

            String[] columnNames = {"ID", "Título", "Modalidad", "Estado"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable table = view.getAnteproyectoTable();

            for (JsonElement element : content) {
                JsonObject anteproyecto = element.getAsJsonObject();

                // USO DEL MÉTODO SEGURO: Previene NullPointerException
                String idStr = safeGetString(anteproyecto, "id");
                String titulo = safeGetString(anteproyecto, "titulo");
                String modalidad = safeGetString(anteproyecto, "modalidad");
                String estado = safeGetString(anteproyecto, "estado");

                // El ID debe ser Long para la asignación, si es "N/A" algo anda mal con el JSON
                Object idValue = "N/A".equals(idStr) ? null : Long.parseLong(idStr);

                model.addRow(new Object[]{
                        idValue,
                        titulo,
                        modalidad,
                        estado
                });
            }

            table.setModel(model);
        } catch (Exception e) {
            view.showMessage("Error al parsear lista de anteproyectos: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void populateEvaluadoresMap(String jsonResponse) {
        try {
            JsonObject response = gson.fromJson(jsonResponse, JsonObject.class);
            JsonArray data = response.getAsJsonArray("content");

            evaluadoresMap.clear();
            for (JsonElement element : data) {
                JsonObject user = element.getAsJsonObject();
                evaluadoresMap.put(user.get("id").getAsLong(), user.get("nombre").getAsString());
            }

        } catch (Exception e) {
            view.showMessage("Advertencia: Error al cargar la lista de docentes para asignación.", JOptionPane.WARNING_MESSAGE);
            e.printStackTrace();
        }
    }

    // =========================================================================
    // MÉTODOS DE MANEJO DE EVENTOS (ASIGNACIÓN)
    // =========================================================================

    private void handleAssignEvaluatorsAction(ActionEvent event) {
        JTable table = view.getAnteproyectoTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            view.showMessage("Debe seleccionar un anteproyecto para asignar evaluadores.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object idObject = table.getModel().getValueAt(selectedRow, 0);
        if (!(idObject instanceof Long)) {
            view.showMessage("Error: El ID del anteproyecto no es válido. Asegúrese de que la carga de datos haya funcionado.", JOptionPane.ERROR_MESSAGE);
            return;
        }

        long anteproyectoId = (Long) idObject;
        String anteproyectoIdStr = String.valueOf(anteproyectoId);

        if (evaluadoresMap.isEmpty()) {
            view.showMessage("No hay docentes disponibles para asignar como evaluadores. Verifique el MOCK en ApiClient.listarDocentes().", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AssignEvaluatorsDialog dialog = new AssignEvaluatorsDialog(view, anteproyectoIdStr);

        populateEvaluatorsComboBox(dialog.getEvaluador1ComboBox());
        populateEvaluatorsComboBox(dialog.getEvaluador2ComboBox());

        dialog.getAssignButton().addActionListener(e -> handleAssignment(dialog));

        dialog.setVisible(true);
    }

    private void populateEvaluatorsComboBox(JComboBox<Map.Entry<Long, String>> comboBox) {
        comboBox.removeAllItems();
        for (Map.Entry<Long, String> entry : evaluadoresMap.entrySet()) {
            comboBox.addItem(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
        }
    }

    private void handleAssignment(AssignEvaluatorsDialog dialog) {
        try {
            long anteproyectoId = Long.parseLong(dialog.getAnteproyectoId());

            @SuppressWarnings("unchecked")
            Map.Entry<Long, String> eval1Entry = (Map.Entry<Long, String>) dialog.getEvaluador1ComboBox().getSelectedItem();
            @SuppressWarnings("unchecked")
            Map.Entry<Long, String> eval2Entry = (Map.Entry<Long, String>) dialog.getEvaluador2ComboBox().getSelectedItem();

            if (eval1Entry == null || eval2Entry == null) {
                view.showMessage("Debe seleccionar dos evaluadores.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            long evaluador1Id = eval1Entry.getKey();
            long evaluador2Id = eval2Entry.getKey();

            if (evaluador1Id == evaluador2Id) {
                view.showMessage("Los evaluadores 1 y 2 no pueden ser la misma persona.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String response = ApiClient.asignarEvaluadores(anteproyectoId, evaluador1Id, evaluador2Id);

            System.out.println("LOG: Notificación enviada a los evaluadores " + eval1Entry.getValue() +
                    " y " + eval2Entry.getValue() + " para el Anteproyecto " + anteproyectoId);

            view.showMessage("✅ Evaluadores asignados correctamente al Anteproyecto " + anteproyectoId, JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            loadInitialData();

        } catch (IOException e) {
            view.showMessage("Error en la asignación. Revise que el servicio REVIEW (puerto 8084) esté corriendo. Detalle: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (NumberFormatException e) {
            view.showMessage("Error interno: el ID del anteproyecto no es un número válido.", JOptionPane.ERROR_MESSAGE);
        }
    }
}