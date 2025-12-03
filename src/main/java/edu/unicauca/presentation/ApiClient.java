package edu.unicauca.presentation;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javax.swing.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ApiClient {
    private static final String IDENTITY_BASE_URL = "http://localhost:8080/api/auth";
    private static final String SUBMISSION_BASE_URL = "http://localhost:8082/api/submissions";
    private static final Gson gson = new Gson();

    // ========== IDENTITY SERVICE METHODS ==========

    public static String login(String correo, String password) throws IOException {
        URL url = new URL(IDENTITY_BASE_URL + "/login");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        Map<String, String> loginData = new HashMap<>();
        loginData.put("email", correo);
        loginData.put("password", password);

        String jsonInput = gson.toJson(loginData);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK ?
                                conn.getInputStream() : conn.getErrorStream()
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Login failed: " + response.toString());
        }

        return response.toString();
    }

    public static String getUserInfo(String userId) throws IOException {
        URL url = new URL(IDENTITY_BASE_URL + "/users/search?query=" +
                URLEncoder.encode(userId, "UTF-8") + "&page=0&size=1");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK ?
                                conn.getInputStream() : conn.getErrorStream()
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to get user info: " + response.toString());
        }

        return response.toString();
    }

    public static String getCoordinadorEmail() throws IOException {
        URL url = new URL(IDENTITY_BASE_URL + "/users/search?rol=COORDINADOR&page=0&size=1");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK ?
                                conn.getInputStream() : conn.getErrorStream()
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to get coordinador: " + response.toString());
        }

        // Parse response to get email
        JsonObject jsonResponse = gson.fromJson(response.toString(), JsonObject.class);
        if (jsonResponse.has("data") && jsonResponse.getAsJsonArray("data").size() > 0) {
            JsonObject coordinador = jsonResponse.getAsJsonArray("data").get(0).getAsJsonObject();
            return coordinador.get("email").getAsString();
        }

        return "coordinador@unicauca.edu.co"; // Fallback email
    }

    // ========== SUBMISSION SERVICE METHODS ==========

    /**
     * Crear Formato A - Template Method Pattern
     */
    public static String crearFormatoA(String userId, String userRole, String userEmail,
                                       String titulo, String modalidad, String objetivoGeneral,
                                       File pdfFile, File cartaFile) throws IOException {

        String boundary = "------------------------" + System.currentTimeMillis();
        URL url = new URL(SUBMISSION_BASE_URL + "/formatoA");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("X-User-Id", userId);
        conn.setRequestProperty("X-User-Role", userRole);
        conn.setRequestProperty("X-User-Email", userEmail);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        conn.setDoOutput(true);
        conn.setDoInput(true);

        try (OutputStream os = conn.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8), true)) {

            // JSON data part
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"data\"\r\n");
            writer.append("Content-Type: application/json\r\n\r\n");

            Map<String, Object> data = new HashMap<>();
            data.put("titulo", titulo);
            data.put("modalidad", modalidad);
            data.put("objetivoGeneral", objetivoGeneral);

            writer.append(gson.toJson(data)).append("\r\n");
            writer.flush();

            // PDF file part
            if (pdfFile != null && pdfFile.exists()) {
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"pdf\"; filename=\"")
                        .append(pdfFile.getName()).append("\"\r\n");
                writer.append("Content-Type: application/pdf\r\n\r\n");
                writer.flush();

                // Copy file to output stream
                try (FileInputStream fis = new FileInputStream(pdfFile)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    os.flush();
                }

                writer.append("\r\n");
                writer.flush();
            }

            // Carta file part (optional)
            if (cartaFile != null && cartaFile.exists()) {
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"carta\"; filename=\"")
                        .append(cartaFile.getName()).append("\"\r\n");
                writer.append("Content-Type: application/pdf\r\n\r\n");
                writer.flush();

                // Copy file to output stream
                try (FileInputStream fis = new FileInputStream(cartaFile)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    os.flush();
                }

                writer.append("\r\n");
                writer.flush();
            }

            writer.append("--").append(boundary).append("--\r\n");
            writer.flush();
        }

        // Read response
        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED ?
                                conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK && responseCode != HttpURLConnection.HTTP_CREATED) {
            throw new IOException("Failed to create Formato A: " + response.toString());
        }

        return response.toString();
    }

    /**
     * Listar Formatos A del docente
     */
    public static String listarFormatosA(String userId, String userRole) throws IOException {
        URL url = new URL(SUBMISSION_BASE_URL + "/formatoA?docenteId=" +
                URLEncoder.encode(userId, "UTF-8") + "&page=0&size=20");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("X-User-Id", userId);
        conn.setRequestProperty("X-User-Role", userRole);

        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK ?
                                conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to list Formato A: " + response.toString());
        }

        return response.toString();
    }

    /**
     * Subir Anteproyecto - Template Method Pattern
     */
    public static String subirAnteproyecto(String userId, String userRole, String userEmail,
                                           Long proyectoId, File pdfFile) throws IOException {

        String boundary = "------------------------" + System.currentTimeMillis();
        URL url = new URL(SUBMISSION_BASE_URL + "/anteproyecto");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("X-User-Id", userId);
        conn.setRequestProperty("X-User-Role", userRole);
        conn.setRequestProperty("X-User-Email", userEmail);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        conn.setDoOutput(true);
        conn.setDoInput(true);

        try (OutputStream os = conn.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8), true)) {

            // JSON data part
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"data\"\r\n");
            writer.append("Content-Type: application/json\r\n\r\n");

            Map<String, Object> data = new HashMap<>();
            data.put("proyectoId", proyectoId);

            writer.append(gson.toJson(data)).append("\r\n");
            writer.flush();

            // PDF file part
            if (pdfFile != null && pdfFile.exists()) {
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"pdf\"; filename=\"")
                        .append(pdfFile.getName()).append("\"\r\n");
                writer.append("Content-Type: application/pdf\r\n\r\n");
                writer.flush();

                // Copy file to output stream
                try (FileInputStream fis = new FileInputStream(pdfFile)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    os.flush();
                }

                writer.append("\r\n");
                writer.flush();
            }

            writer.append("--").append(boundary).append("--\r\n");
            writer.flush();
        }

        // Read response
        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED ?
                                conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK && responseCode != HttpURLConnection.HTTP_CREATED) {
            throw new IOException("Failed to upload Anteproyecto: " + response.toString());
        }

        return response.toString();
    }

    /**
     * Obtener permisos del proyecto - State Pattern
     */
    public static String obtenerPermisosProyecto(String proyectoId) throws IOException {
        URL url = new URL("http://localhost:8082/api/project-state/" +
                URLEncoder.encode(proyectoId, "UTF-8") + "/permisos");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        responseCode == HttpURLConnection.HTTP_OK ?
                                conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        conn.disconnect();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to get project permissions: " + response.toString());
        }

        return response.toString();
    }

    // ========== HELPER METHODS ==========

    public static String getUserName(String userId) {
        try {
            String userInfo = getUserInfo(userId);
            JsonObject jsonResponse = gson.fromJson(userInfo, JsonObject.class);

            if (jsonResponse.has("data") && jsonResponse.getAsJsonArray("data").size() > 0) {
                JsonObject user = jsonResponse.getAsJsonArray("data").get(0).getAsJsonObject();
                if (user.has("name")) {
                    return user.get("name").getAsString();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return "Docente"; // Default name
    }

    // Inner classes for Identity Service requests (kept for compatibility)
    static class UsuarioLogin {
        String correo, password;
        UsuarioLogin(String correo, String password) {
            this.correo = correo;
            this.password = password;
        }
    }

    static class UsuarioRegistro {
        String nombre, correo, password;
        UsuarioRegistro(String nombre, String correo, String password) {
            this.nombre = nombre;
            this.correo = correo;
            this.password = password;
        }
    }
}