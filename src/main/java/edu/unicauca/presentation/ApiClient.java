package edu.unicauca.presentation;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private static final String KEYCLOAK_TOKEN_URL = "http://localhost:8080/realms/submission-service/protocol/openid-connect/token";
    private static final String KEYCLOAK_CLIENT_ID = "submission";
    private static final String KEYCLOAK_CLIENT_SECRET = "VTmZiCyba88qTyrslViSDIF4uh5pv1nf";

    // --- Almacenamiento del Token y Rol ---
    private static String currentAccessToken = null;
    private static String currentUserRole = null;

    //private static final String IDENTITY_BASE_URL = "http://localhost:8080/api/auth";
    private static final String SUBMISSION_BASE_URL = "http://localhost:8082/api/submissions";
    private static final String REVIEW_BASE_URL = "http://localhost:8084/api/review";
    private static final Gson gson = new Gson();

    // ========== GETTERS Y SETTERS ==========

    public static String getCurrentAccessToken() { return currentAccessToken; }
    public static String getCurrentUserRole() { return currentUserRole; }
    public static void setCurrentUserRole(String role) { currentUserRole = role; }


    // ========== HELPER METHODS ==========

    /**
     * Helper para añadir el token de autenticación a la conexión HTTP.
     */
    private static void addAuthHeader(HttpURLConnection conn) {
        if (currentAccessToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + currentAccessToken);
        }
    }

    /**
     * Helper para leer la respuesta (simplificado) y manejar errores.
     */
    private static String readResponse(HttpURLConnection conn) throws IOException {
        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();
        InputStream is = (responseCode < 400) ? conn.getInputStream() : conn.getErrorStream();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        if (responseCode >= 400) {
            throw new IOException("HTTP Error " + responseCode + ": " + response.toString());
        }

        return response.toString();
    }

    /**
     * Extrae el rol principal del payload del JWT. (Simplificación)
     */
    public static String extractRoleFromToken(String accessToken) {
        try {
            String[] parts = accessToken.split("\\.");
            if (parts.length != 3) return "ROL_DESCONOCIDO";

            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            JsonObject jsonPayload = gson.fromJson(payload, JsonObject.class);

            if (jsonPayload.has("realm_access") && jsonPayload.getAsJsonObject("realm_access").has("roles")) {
                List<String> roles = gson.fromJson(
                        jsonPayload.getAsJsonObject("realm_access").getAsJsonArray("roles"),
                        new TypeToken<List<String>>() {}.getType());

                if (roles.contains("JEFE_DEPARTAMENTO")) return "JEFE_DEPARTAMENTO";
                if (roles.contains("DOCENTE")) return "DOCENTE";
                if (roles.contains("EVALUADOR")) return "EVALUADOR";
            }
        } catch (Exception e) {
            System.err.println("Error decodificando JWT para extraer rol: " + e.getMessage());
        }
        return "ESTUDIANTE";
    }

    // ========== IDENTITY SERVICE METHODS ==========

    public static String login(String username, String password) throws IOException {
        URL url = new URL(KEYCLOAK_TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        String urlParameters = String.format("grant_type=password&client_id=%s&client_secret=%s&username=%s&password=%s",
                KEYCLOAK_CLIENT_ID,
                KEYCLOAK_CLIENT_SECRET,
                URLEncoder.encode(username, StandardCharsets.UTF_8),
                URLEncoder.encode(password, StandardCharsets.UTF_8));

        try (OutputStream os = conn.getOutputStream()) {
            os.write(urlParameters.getBytes(StandardCharsets.UTF_8));
        }

        String responseBody = readResponse(conn);
        conn.disconnect();

        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
        ApiClient.currentAccessToken = jsonResponse.get("access_token").getAsString();
        ApiClient.currentUserRole = extractRoleFromToken(ApiClient.currentAccessToken);

        return responseBody;
    }

    // ... (getUserInfo y getCoordinadorEmail se mantienen sin cambios si no requieren JWT) ...

    // ========== SUBMISSION SERVICE METHODS (Adaptados a JWT) ==========

    /**
     * Crear Formato A - Adaptado a JWT (5 argumentos)
     */
    public static String crearFormatoA(String titulo, String modalidad, String objetivoGeneral,
                                       File pdfFile, File cartaFile) throws IOException {

        String boundary = "------------------------" + System.currentTimeMillis();
        URL url = new URL(SUBMISSION_BASE_URL + "/formatoA");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        addAuthHeader(conn);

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

        return readResponse(conn);
    }

    /**
     * Listar Formatos A (Adaptado a JWT)
     */
    public static String listarFormatosA() throws IOException {
        URL url = new URL(SUBMISSION_BASE_URL + "/formatoA?page=0&size=20");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        addAuthHeader(conn);

        return readResponse(conn);
    }

    /**
     * Subir Anteproyecto - Adaptado a JWT
     */
    public static String subirAnteproyecto(Long proyectoId, File pdfFile) throws IOException {

        String boundary = "------------------------" + System.currentTimeMillis();
        URL url = new URL(SUBMISSION_BASE_URL + "/anteproyecto");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        addAuthHeader(conn);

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

        return readResponse(conn);
    }

    /**
     * Listar Anteproyectos para la vista del Coordinador/Jefe.
     */
    public static String listarAnteproyectos() throws IOException {
        URL url = new URL(SUBMISSION_BASE_URL + "/anteproyecto?page=0&size=50");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        addAuthHeader(conn);

        String responseBody = readResponse(conn);
        conn.disconnect();
        return responseBody;
    }

    // ===================================================================
    // METODOS PARA LA ASIGNACIÓN DE EVALUADORES
    // ===================================================================

    /**
     * MOCK: Lista de Docentes/Evaluadores, simulando la respuesta del microservicio de identidad.
     * Retorna un JSON con la estructura que el CoordinatorController espera (clave "content", campos "id", "nombre").
     */
    public static String listarDocentes() throws IOException {
        // La estructura debe coincidir con la que espera populateEvaluadoresMap: {"content": [...]}
        String mockResponse = "{" +
                "\"content\": [" +
                // IDs de tipo Long para asignación, y nombres (String) para visualización.
                "   {\"id\": 101, \"nombre\": \"Dr. Juan Pérez\", \"email\": \"jperez@unicauca.edu.co\"}," +
                "   {\"id\": 102, \"nombre\": \"Dra. Ana López\", \"email\": \"alopez@unicauca.edu.co\"}," +
                "   {\"id\": 103, \"nombre\": \"Ing. Carlos Ruiz\", \"email\": \"cruiz@unicauca.edu.co\"}" +
                "]" +
                "}";

        // No hay necesidad de conexión HTTP para este mock
        return mockResponse;
    }


    /**
     * Envía el resultado de la evaluación al microservicio REVIEW.
     * Endpoint: POST /api/review/evaluacion/{asignacionId}
     */
    public static String enviarResultadoEvaluacion(long asignacionId, String resultado, String observaciones) throws IOException {
        URL url = new URL(REVIEW_BASE_URL + "/evaluacion/" + asignacionId);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        addAuthHeader(conn);
        conn.setRequestProperty("X-User-Role", currentUserRole);

        Map<String, String> evaluationData = new HashMap<>();
        evaluationData.put("resultado", resultado);
        evaluationData.put("observaciones", observaciones);

        String jsonInput = gson.toJson(evaluationData);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        String responseBody = readResponse(conn);
        conn.disconnect();
        return responseBody;
    }

    /*public static String listarDocentes() throws IOException {
        URL url = new URL(IDENTITY_BASE_URL + "/users/search?rol=DOCENTE&page=0&size=50");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        // Se asume que este endpoint es público o usa otro tipo de autenticación

        String responseBody = readResponse(conn);
        conn.disconnect();
        return responseBody;
    }*/

    public static String asignarEvaluadores(long anteproyectoId, long evaluador1Id, long evaluador2Id) throws IOException {
        URL url = new URL(REVIEW_BASE_URL + "/asignaciones");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        addAuthHeader(conn);
        conn.setRequestProperty("X-User-Role", currentUserRole);

        Map<String, Long> assignmentData = new HashMap<>();
        assignmentData.put("anteproyectoId", anteproyectoId);
        assignmentData.put("evaluador1Id", evaluador1Id);
        assignmentData.put("evaluador2Id", evaluador2Id);

        String jsonInput = gson.toJson(assignmentData);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        String responseBody = readResponse(conn);
        conn.disconnect();
        return responseBody;
    }

    /**
     * Listar las asignaciones de revisión pendientes para el evaluador logueado.
     * Endpoint: GET /api/review/asignaciones/evaluador
     * El servicio obtiene el ID del evaluador del token JWT.
     */
    public static String listarAsignacionesEvaluador() throws IOException {
        // Asumiendo que el endpoint de Review Service es /asignaciones/evaluador
        URL url = new URL(REVIEW_BASE_URL + "/asignaciones/evaluador?page=0&size=20");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        addAuthHeader(conn); // Autenticación con JWT (Bearer Token)

        // Opcional: Se envía el rol por si el servicio de revisión lo usa para lógica de negocio
        conn.setRequestProperty("X-User-Role", currentUserRole);

        String responseBody = readResponse(conn);
        conn.disconnect();
        return responseBody;
    }

    /**
     * Obtener permisos del proyecto - State Pattern
     * (Método que faltaba y causaba el error)
     */
    public static String obtenerPermisosProyecto(String proyectoId) throws IOException {
        URL url = new URL("http://localhost:8082/api/project-state/" +
                URLEncoder.encode(proyectoId, "UTF-8") + "/permisos");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        // Este endpoint no requiere JWT según el código original

        String responseBody = readResponse(conn);
        conn.disconnect();

        return responseBody;
    }

    // ... (getUserName, UsuarioLogin, UsuarioRegistro permanecen sin cambios)

}