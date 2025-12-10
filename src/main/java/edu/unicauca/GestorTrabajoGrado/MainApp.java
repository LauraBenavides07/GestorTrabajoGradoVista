package edu.unicauca.GestorTrabajoGrado;

// Importaciones necesarias para el Coordinador
import edu.unicauca.presentation.CoordinatorView;
import edu.unicauca.presentation.CoordinatorController;
// Importaciones existentes
import presentation.interfaces.TeacherController;
import edu.unicauca.presentation.ApiClient;
import javax.swing.*;
import java.io.IOException;

public class MainApp {
    public static void main(String[] args) {
        try {
            // 1. Login con las credenciales solicitadas: jefe1 / Jefe1
            String loginResponse = ApiClient.login("jefe1", "Jefe1");

            // 2. Obtener el rol del usuario logueado (Se obtiene del ApiClient estático)
            String userRole = ApiClient.getCurrentUserRole();

            // 3. Inicializar el controlador basado en el rol
            if ("JEFE_DEPARTAMENTO".equals(userRole) || "COORDINADOR".equals(userRole)) {

                // Iniciar el flujo del Coordinador
                CoordinatorView coordinatorView = new CoordinatorView();
                CoordinatorController coordinatorController = new CoordinatorController(coordinatorView);
                coordinatorController.run();

                JOptionPane.showMessageDialog(null, "Login exitoso como Jefe/Coordinador", "Bienvenido", JOptionPane.INFORMATION_MESSAGE);

            } else if ("DOCENTE".equals(userRole) || "EVALUADOR".equals(userRole)) {

                // Iniciar el flujo del Docente/Evaluador
                TeacherController teacherController = new TeacherController();
                // Nota: El TeacherController debe gestionar su vista internamente
                teacherController.run();

                JOptionPane.showMessageDialog(null, "Login exitoso como Docente/Evaluador", "Bienvenido", JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(null, "Rol de usuario no soportado: " + userRole, "Error de Rol", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            // Si falla el login por credenciales (Error 401) o conexión.
            JOptionPane.showMessageDialog(null, "Error al iniciar sesión: " + e.getMessage(), "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    // Archivo: MainApp.java

//    public static void main(String[] args) {
//        // Ejecutar la interfaz de usuario en el Event Dispatch Thread de Swing
//        SwingUtilities.invokeLater(() -> {
//            try {
//                // 1. CAMBIAR CREDENCIALES: Iniciar sesión como Docente/Evaluador
//                // para probar el flujo de evaluación.
//                // Reemplaza con credenciales válidas si las de mock son diferentes.
//                String loginResponse = ApiClient.login("docente1", "Docente1");
//
//                // 2. Obtener el rol del usuario logueado
//                String userRole = ApiClient.getCurrentUserRole();
//
//                // 3. Inicializar el controlador basado en el rol
//                if ("JEFE_DEPARTAMENTO".equals(userRole) || "COORDINADOR".equals(userRole)) {
//
//                    // Iniciar el flujo del Coordinador
//                    CoordinatorView coordinatorView = new CoordinatorView();
//                    // El controlador está en el paquete edu.unicauca.presentation
//                    edu.unicauca.presentation.CoordinatorController coordinatorController = new edu.unicauca.presentation.CoordinatorController(coordinatorView);
//                    coordinatorController.run();
//
//                    JOptionPane.showMessageDialog(null, "Login exitoso como Jefe/Coordinador", "Bienvenido", JOptionPane.INFORMATION_MESSAGE);
//
//                } else if ("DOCENTE".equals(userRole) || "EVALUADOR".equals(userRole)) {
//
//                    // Iniciar el flujo del Docente/Evaluador
//                    // El controlador gestionará la TeacherView y la EvaluatorView internamente
//                    TeacherController teacherController = new TeacherController();
//                    teacherController.run();
//
//                    JOptionPane.showMessageDialog(null, "Login exitoso como Docente/Evaluador", "Bienvenido", JOptionPane.INFORMATION_MESSAGE);
//
//                } else {
//                    JOptionPane.showMessageDialog(null, "Rol de usuario no soportado: " + userRole, "Error de Rol", JOptionPane.ERROR_MESSAGE);
//                }
//
//            } catch (Exception e) {
//                // Si falla el login por credenciales (Error 401) o conexión.
//                JOptionPane.showMessageDialog(null, "Error al iniciar sesión: " + e.getMessage(), "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
//                e.printStackTrace();
//            }
//        });
//    }

}