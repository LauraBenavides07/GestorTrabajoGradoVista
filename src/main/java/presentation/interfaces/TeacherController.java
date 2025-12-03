package presentation.interfaces;

import edu.unicauca.presentation.TeacherView;
import edu.unicauca.presentation.ApiClient;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Implementación del controlador para el módulo de profesor
 */
public class TeacherController implements iGUITeacherController {

    private TeacherView teacherView;
    private File selectedPdfFile = null;
    private File selectedCartaFile = null;
    private String currentUserId = null;
    private String currentUserRole = null;
    private String currentUserEmail = null;

    @Override
    public void run() {
        teacherView = new TeacherView();

        // Configurar listeners
        teacherView.getFormatButton().addActionListener(e -> seleccionarArchivoFormato());
        teacherView.getLetterButton().addActionListener(e -> seleccionarArchivoCarta());
        teacherView.getSendButton().addActionListener(e -> enviarFormatoA());

        // ✅ CORREGIDO: Usar getBtnBackLogin() en lugar de getButtonBackLogin()
        teacherView.getBtnBackLogin().addActionListener(e -> logout(teacherView));

        // Configurar menú
        teacherView.getMenu().addItem("Subir Formato A");
        teacherView.getMenu().addItem("Subir Anteproyecto");
        teacherView.getMenu().addItem("Ver Proyectos");

        teacherView.setVisible(true);
    }

    /**
     * Método para establecer las credenciales del usuario logueado
     */
    public void setUserCredentials(String userId, String userRole, String userEmail) {
        this.currentUserId = userId;
        this.currentUserRole = userRole;
        this.currentUserEmail = userEmail;
    }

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

    @Override
    public void saveProject(TeacherView prmGUITeacher) {
        // Validar campos
        if (prmGUITeacher.getProjectTitle().getText().trim().isEmpty()) {
            teacherView.showMessage("El título del proyecto es obligatorio",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (prmGUITeacher.getGeneralObjective().getText().trim().isEmpty()) {
            teacherView.showMessage("El objetivo general es obligatorio",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedPdfFile == null) {
            teacherView.showMessage("Debe seleccionar el archivo PDF del Formato A",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Verificar si es práctica profesional y necesita carta
        String modalidad = (String) prmGUITeacher.getModality().getSelectedItem();
        if ("PRACTICA_PROFESIONAL".equalsIgnoreCase(modalidad) && selectedCartaFile == null) {
            teacherView.showMessage("Para modalidad Práctica Profesional se requiere carta de aceptación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Llamar al Submission Service - Template Method Pattern
            String response = ApiClient.crearFormatoA(
                    currentUserId,
                    currentUserRole,
                    currentUserEmail,
                    prmGUITeacher.getProjectTitle().getText(),
                    modalidad,
                    prmGUITeacher.getGeneralObjective().getText(),
                    selectedPdfFile,
                    selectedCartaFile
            );

            // Parsear respuesta
            Gson gson = new Gson();
            JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

            if (jsonResponse.has("id")) {
                Long proyectoId = jsonResponse.get("id").getAsLong();
                teacherView.showMessage(
                        "✅ Formato A creado exitosamente\n" +
                                "ID del proyecto: " + proyectoId + "\n" +
                                "El Template Method Pattern procesó el documento correctamente",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Limpiar formulario
                limpiarFormulario();

                // Mostrar permisos del proyecto (State Pattern)
                mostrarPermisosProyecto(proyectoId.toString());

            } else {
                teacherView.showMessage("Error al crear Formato A: " + response,
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (IOException e) {
            teacherView.showMessage("Error de conexión: " + e.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void enviarFormatoA() {
        saveProject(teacherView);
    }

    private void limpiarFormulario() {
        teacherView.getProjectTitle().setText("");
        teacherView.getGeneralObjective().setText("");
        teacherView.getSpecificObjective().setText("");
        teacherView.getDirector().setText("");
        teacherView.getCodirector().setText("");
        teacherView.getStudent1().setText("");
        teacherView.getStudent2().setText("");
        selectedPdfFile = null;
        selectedCartaFile = null;
    }

    private void mostrarPermisosProyecto(String proyectoId) {
        try {
            String permisosJson = ApiClient.obtenerPermisosProyecto(proyectoId);
            Gson gson = new Gson();
            JsonObject permisos = gson.fromJson(permisosJson, JsonObject.class);

            StringBuilder mensaje = new StringBuilder();
            mensaje.append("🔍 **Estado del proyecto (State Pattern):**\n\n");
            mensaje.append("📊 Permisos actuales:\n");
            mensaje.append("   • Puede avanzar: ").append(permisos.get("puedeAvanzar").getAsBoolean() ? "✅ Sí" : "❌ No").append("\n");
            mensaje.append("   • Permite reenvío Formato A: ").append(permisos.get("permiteReenvioFormatoA").getAsBoolean() ? "✅ Sí" : "❌ No").append("\n");
            mensaje.append("   • Permite subir anteproyecto: ").append(permisos.get("permiteSubirAnteproyecto").getAsBoolean() ? "✅ Sí" : "❌ No").append("\n\n");

            mensaje.append("🎯 **Siguientes pasos posibles:**\n");
            if (permisos.get("permiteSubirAnteproyecto").getAsBoolean()) {
                mensaje.append("   • Puede subir anteproyecto ahora\n");
            }
            if (permisos.get("permiteReenvioFormatoA").getAsBoolean()) {
                mensaje.append("   • Puede reenviar Formato A con correcciones\n");
            }

            teacherView.showMessage(mensaje.toString(), JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            teacherView.showMessage("No se pudieron obtener los permisos del proyecto",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void logout(TeacherView prmGUITeacher) {
        int confirm = JOptionPane.showConfirmDialog(
                teacherView,
                "¿Está seguro que desea cerrar sesión?",
                "Confirmar cierre de sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            teacherView.dispose();
            // Aquí deberías volver a la pantalla de login
            // Ejemplo: new LoginFrame().setVisible(true);
            JOptionPane.showMessageDialog(null, "Sesión cerrada exitosamente");
        }
    }
}