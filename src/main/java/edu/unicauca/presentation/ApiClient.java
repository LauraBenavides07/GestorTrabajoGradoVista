package edu.unicauca.presentation;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author laura
 */

import com.google.gson.Gson;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api/usuarios";

    public static String login(String correo, String password) throws IOException {
        URL url = new URL(BASE_URL + "/login");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String jsonInput = new Gson().toJson(new UsuarioLogin(correo, password));
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes());
            os.flush();
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) response.append(line);

        conn.disconnect();
        return response.toString();
    }

    public static String registrar(String nombre, String correo, String password) throws IOException {
        URL url = new URL(BASE_URL + "/registro");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String jsonInput = new Gson().toJson(new UsuarioRegistro(nombre, correo, password));
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes());
            os.flush();
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) response.append(line);

        conn.disconnect();
        return response.toString();
    }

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