package edu.unicauca.GestorTrabajoGrado;

import presentation.interfaces.TeacherController;
import edu.unicauca.presentation.LoginFrame;
import edu.unicauca.presentation.ApiClient;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Ejemplo de uso después del login
        try {
            // 1. Login (esto debería venir de tu LoginFrame)
            String loginResponse = ApiClient.login("fobando@unicauca.edu.co", "Profesor123$");

            // Parsear respuesta para obtener user info
            Gson gson = new Gson();
            JsonObject userData = gson.fromJson(loginResponse, JsonObject.class);

            // 2. Crear controlador y pasar credenciales
            TeacherController controller = new TeacherController();

            if (userData.has("id") && userData.has("role") && userData.has("email")) {
                controller.setUserCredentials(
                        userData.get("id").getAsString(),
                        userData.get("role").getAsString(),
                        userData.get("email").getAsString()
                );
            } else {
                // Si el login no devuelve esos campos, usar valores por defecto
                controller.setUserCredentials("2", "DOCENTE", "docente@unicauca.edu.co");
            }

            // 3. Ejecutar controlador
            controller.run();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}