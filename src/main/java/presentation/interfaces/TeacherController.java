package presentation.interfaces;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.unicauca.presentation.EvaluationDialog;
import edu.unicauca.presentation.TeacherView;
import edu.unicauca.presentation.EvaluatorView;
import edu.unicauca.presentation.ApiClient;
import com.google.gson.Gson;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementación del controlador para el módulo de Docente/Evaluador
 */
public class TeacherController implements iGUITeacherController {

    private TeacherView teacherView;
    private EvaluatorView evaluatorView;
    private File selectedPdfFile = null;
    private File selectedCartaFile = null;

    private final Gson gson = new Gson();

    @Override
    public void run() {
        teacherView = new TeacherView();
        teacherView.setVisible(true);

        // Configurar listeners de Submission (TeacherView)
        teacherView.getFormatButton().addActionListener(e -> seleccionarArchivoFormato());
        teacherView.getLetterButton().addActionListener(e -> seleccionarArchivoCarta());
        teacherView.getSendButton().addActionListener(e -> enviarFormatoA());

        teacherView.getBtnBackLogin().addActionListener(e -> performLogout(teacherView));

        // Listener para el menú de conmutación de vistas
        teacherView.getMenu().addActionListener(e -> handleMenuSelection());

        evaluatorView = null;
    }

    // ===================================================================
    // MANEJO DE VISTAS (SWITCHING)
    // ===================================================================

    private void handleMenuSelection() {
        String selectedItem = (String) teacherView.getMenu().getSelectedItem();

        if ("Ver Evaluaciones Asignadas".equals(selectedItem)) {
            teacherView.setVisible(false);

            if (evaluatorView == null) {
                evaluatorView = new EvaluatorView();
                evaluatorView.getBtnBackLogin().addActionListener(e -> performLogout(evaluatorView));
                evaluatorView.getEvaluateButton().addActionListener(this::handleEvaluateAction);
            }

            loadAssignedReviews();
            evaluatorView.setVisible(true);

        } else if ("Subir Formato A".equals(selectedItem)) {
            if (evaluatorView != null && evaluatorView.isVisible()) {
                evaluatorView.setVisible(false);
            }
            teacherView.setVisible(true);
        }
    }

    // ===================================================================
    // MÉTODOS DE SUBMISSION (Solución a "Cannot resolve method...")
    // ===================================================================

    private void seleccionarArchivoFormato() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar Formato A en PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos PDF", "pdf"));

        int result = fileChooser.showOpenDialog(teacherView);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedPdfFile = fileChooser.getSelectedFile();
            teacherView.showMessage("Archivo seleccionado: " + selectedPdfFile.getName(),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void seleccionarArchivoCarta() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar Carta de Aceptación (PDF)");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos PDF", "pdf"));

        int result = fileChooser.showOpenDialog(teacherView);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedCartaFile = fileChooser.getSelectedFile();
            teacherView.showMessage("Carta seleccionada: " + selectedCartaFile.getName(),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void enviarFormatoA() {
        saveProject(teacherView);
    }

    // ===================================================================
    // IMPLEMENTACIÓN OBLIGATORIA DE LA INTERFAZ (Solución a "must implement abstract method...")
    // ===================================================================

    @Override
    public void saveProject(TeacherView prmGUITeacher) {
        // Validaciones...
        if (prmGUITeacher.getProjectTitle().getText().trim().isEmpty() ||
                prmGUITeacher.getGeneralObjective().getText().trim().isEmpty()) {
            teacherView.showMessage("El título y el objetivo general son obligatorios", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedPdfFile == null) {
            teacherView.showMessage("Debe seleccionar el archivo PDF del Formato A", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String modalidad = (String) prmGUITeacher.getModality().getSelectedItem();
        if ("PRACTICA_PROFESIONAL".equalsIgnoreCase(modalidad) && selectedCartaFile == null) {
            teacherView.showMessage("Para modalidad Práctica Profesional se requiere carta de aceptación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String response = ApiClient.crearFormatoA(
                    prmGUITeacher.getProjectTitle().getText(),
                    modalidad,
                    prmGUITeacher.getGeneralObjective().getText(),
                    selectedPdfFile,
                    selectedCartaFile
            );

            JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

            if (jsonResponse.has("id")) {
                Long proyectoId = jsonResponse.get("id").getAsLong();
                teacherView.showMessage("✅ Formato A creado exitosamente\nID del proyecto: " + proyectoId, JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                // Nota: El método 'mostrarPermisosProyecto' no está en la interfaz, pero es una buena práctica dejarlo si existe.
                // Si no existe, debes descomentarlo y poner su implementación completa.
                // mostrarPermisosProyecto(proyectoId.toString());

            } else {
                teacherView.showMessage("Error al crear Formato A: " + response, JOptionPane.ERROR_MESSAGE);
            }

        } catch (IOException e) {
            teacherView.showMessage("Error de conexión: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    @Override
    public void logout(TeacherView prmGUITeacher) {
        performLogout(prmGUITeacher);
    }

    // ===================================================================
    // MÉTODOS DE EVALUACIÓN (Se mantienen)
    // ===================================================================

    private void loadAssignedReviews() {
        // ... (Implementación de loadAssignedReviews) ...
        try {
            String reviewsJson = ApiClient.listarAsignacionesEvaluador();
            populateReviewsTable(reviewsJson);

        } catch (IOException e) {
            if (evaluatorView != null) {
                evaluatorView.showMessage("Error al cargar evaluaciones asignadas: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }

    private void populateReviewsTable(String jsonResponse) {
        // ... (Implementación de populateReviewsTable) ...
        try {
            JsonObject response = gson.fromJson(jsonResponse, JsonObject.class);
            JsonArray content = response.getAsJsonArray("content");

            String[] columnNames = {"ID Asignación", "Título Anteproyecto", "Fecha Asignación", "Estado"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            if (content != null) {
                for (JsonElement element : content) {
                    JsonObject assignment = element.getAsJsonObject();
                    Long id = assignment.get("id").getAsLong();
                    String title = assignment.has("anteproyectoTitulo") ? assignment.get("anteproyectoTitulo").getAsString() : "Anteproyecto ID: " + assignment.get("anteproyectoId").getAsString();
                    String date = assignment.has("fechaAsignacion") ? assignment.get("fechaAsignacion").getAsString() : "N/A";
                    String estado = assignment.get("estado").getAsString();

                    model.addRow(new Object[]{id, title, date, estado});
                }
            }

            if (evaluatorView != null) {
                evaluatorView.setTableModel(model);
            }

        } catch (Exception e) {
            if (evaluatorView != null) {
                evaluatorView.showMessage("Error al parsear la respuesta de evaluaciones.", JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }

    private void handleEvaluateAction(ActionEvent event) {
        // ... (Implementación de handleEvaluateAction) ...
        if (evaluatorView == null) return;

        JTable table = evaluatorView.getReviewsTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            evaluatorView.showMessage("Debe seleccionar una asignación.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String estado = (String) table.getModel().getValueAt(selectedRow, 3);
        if (!"PENDIENTE".equals(estado)) {
            evaluatorView.showMessage("La evaluación para esta asignación ya fue completada o está en estado: " + estado, JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long asignacionId = (Long) table.getModel().getValueAt(selectedRow, 0);
        String anteproyectoTitulo = (String) table.getModel().getValueAt(selectedRow, 1);

        EvaluationDialog dialog = new EvaluationDialog(evaluatorView, String.valueOf(asignacionId), anteproyectoTitulo);
        dialog.getSubmitButton().addActionListener(e -> handleSubmitEvaluation(dialog));
        dialog.setVisible(true);
    }

    private void handleSubmitEvaluation(EvaluationDialog dialog) {
        try {
            long asignacionId = Long.parseLong(dialog.getAsignacionId());
            String resultado = (String) dialog.getResultadoComboBox().getSelectedItem();
            String observaciones = dialog.getObservacionesTextArea().getText();

            if (observaciones.trim().isEmpty()) {
                if (evaluatorView != null) {
                    evaluatorView.showMessage("Las observaciones son requeridas.", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }

            String response = ApiClient.enviarResultadoEvaluacion(asignacionId, resultado, observaciones);

            if (evaluatorView != null) {
                evaluatorView.showMessage("✅ Evaluación enviada correctamente. ID Asignación: " + asignacionId, JOptionPane.INFORMATION_MESSAGE);
            }
            dialog.dispose();

            loadAssignedReviews();

        } catch (IOException e) {
            if (evaluatorView != null) {
                evaluatorView.showMessage("Error al enviar la evaluación. Verifique el servicio REVIEW (8084). Detalle: " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        } catch (NumberFormatException e) {
            if (evaluatorView != null) {
                evaluatorView.showMessage("Error interno: ID de asignación no válido.", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ===================================================================
    // MÉTODOS INTERNOS (Auxiliares)
    // ===================================================================

    private void limpiarFormulario() {
        // Asegúrate de que los getters y setters son correctos en TeacherView
        teacherView.getProjectTitle().setText("");
        teacherView.getGeneralObjective().setText("");
        // teacherView.getSpecificObjective().setText(""); // Si existe
        // teacherView.getDirector().setText(""); // Si existe
        // teacherView.getCodirector().setText(""); // Si existe
        // teacherView.getStudent1().setText(""); // Si existe
        // teacherView.getStudent2().setText(""); // Si existe
        selectedPdfFile = null;
        selectedCartaFile = null;
    }

    /**
     * Método helper para manejar el cierre de sesión de forma genérica
     */
    private void performLogout(JFrame view) {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "¿Está seguro que desea cerrar sesión?",
                "Confirmar cierre de sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            view.dispose();
            JOptionPane.showMessageDialog(null, "Sesión cerrada exitosamente");
        }
    }
}