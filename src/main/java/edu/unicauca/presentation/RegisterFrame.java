package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import edu.unicauca.components.RoundPanel;

/**
 *
 * @author laura
 */

public class RegisterFrame extends JFrame {

    private JTextField txtNombre, txtApellido, txtCorreo, txtTelefono;
    private JPasswordField txtPassword;
    private JComboBox<String> comboCarrera, comboRol;

    public RegisterFrame() {
        // Configuracion general
        setTitle("Registro de Usuario - Universidad del Cauca");
        setSize(900, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panelFondo = new JPanel();
        panelFondo.setBackground(new Color(10, 56, 123));
        panelFondo.setLayout(new GridBagLayout());

        // Panel blanco central
        RoundPanel panelCard = new RoundPanel(25, Color.WHITE, new Color(230, 230, 230), 1);
        panelCard.setPreferredSize(new Dimension(500, 600));
        panelCard.setLayout(null);
        
        JLabel lblLogo = new JLabel();
        lblLogo.setBounds(205, 20, 90, 140);
        ImageIcon logo = new ImageIcon(getClass().getResource("/edu/unicauca/resources/logoUnicauca.png"));
        Image img = logo.getImage().getScaledInstance(90, 140, Image.SCALE_SMOOTH);
        lblLogo.setIcon(new ImageIcon(img));
        panelCard.add(lblLogo);

        JLabel lblTitulo = new JLabel("REGISTRO DE USUARIO", SwingConstants.CENTER);
        lblTitulo.setBounds(0, 170, 500, 30);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(10, 56, 123));
        panelCard.add(lblTitulo);

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 12);

        int xLabel = 100;
        int xField = 100;
        int widthField = 300;
        int heightField = 22;
        int y = 210;
        int gap = 45;

        JLabel lblNombre = new JLabel("<html>Nombre <font color='red'>*</font></html>");
        lblNombre.setBounds(xLabel, y, 150, 20);
        lblNombre.setFont(labelFont);
        panelCard.add(lblNombre);

        txtNombre = new JTextField();
        txtNombre.setBounds(xField, y + 20, widthField, heightField);
        txtNombre.setFont(inputFont);
        panelCard.add(txtNombre);

        y += gap;
        JLabel lblApellido = new JLabel("<html>Apellido <font color='red'>*</font></html>");
        lblApellido.setBounds(xLabel, y, 150, 20);
        lblApellido.setFont(labelFont);
        panelCard.add(lblApellido);

        txtApellido = new JTextField();
        txtApellido.setBounds(xField, y + 20, widthField, heightField);
        txtApellido.setFont(inputFont);
        panelCard.add(txtApellido);

        y += gap;
        JLabel lblCorreo = new JLabel("<html>Correo electrónico <font color='red'>*</font></html>");
        lblCorreo.setBounds(xLabel, y, 200, 20);
        lblCorreo.setFont(labelFont);
        panelCard.add(lblCorreo);

        txtCorreo = new JTextField();
        txtCorreo.setBounds(xField, y + 20, widthField, heightField);
        txtCorreo.setFont(inputFont);
        panelCard.add(txtCorreo);

        y += gap;
        JLabel lblTelefono = new JLabel("<html>Teléfono <font color='red'>*</font></html>");
        lblTelefono.setBounds(xLabel, y, 150, 20);
        lblTelefono.setFont(labelFont);
        panelCard.add(lblTelefono);

        txtTelefono = new JTextField();
        txtTelefono.setBounds(xField, y + 20, widthField, heightField);
        txtTelefono.setFont(inputFont);
        panelCard.add(txtTelefono);

        y += gap;
        JLabel lblPass = new JLabel("<html>Contraseña <font color='red'>*</font></html>");
        lblPass.setBounds(xLabel, y, 150, 20);
        lblPass.setFont(labelFont);
        panelCard.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(xField, y + 20, widthField, heightField);
        txtPassword.setFont(inputFont);
        panelCard.add(txtPassword);

        y += gap;
        JLabel lblCarrera = new JLabel("<html>Carrera <font color='red'>*</font></html>");
        lblCarrera.setBounds(xLabel, y, 150, 20);
        lblCarrera.setFont(labelFont);
        panelCard.add(lblCarrera);

        comboCarrera = new JComboBox<>(new String[]{});
        comboCarrera.setBounds(xField, y + 20, widthField, 22);
        comboCarrera.setFont(inputFont);
        panelCard.add(comboCarrera);

        y += gap;
        JLabel lblRol = new JLabel("<html>Rol <font color='red'>*</font></html>");
        lblRol.setBounds(xLabel, y, 150, 20);
        lblRol.setFont(labelFont);
        panelCard.add(lblRol);

        comboRol = new JComboBox<>(new String[]{});
        comboRol.setBounds(xField, y + 20, widthField, 22);
        comboRol.setFont(inputFont);
        panelCard.add(comboRol);

        JButton btnRegistrar = new JButton("REGISTRARSE");
        btnRegistrar.setBounds(100, 540, 140, 25);
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.setBackground(new Color(10, 56, 123));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistrar.addActionListener(e -> JOptionPane.showMessageDialog(this, "Usuario registrado correctamente"));
        panelCard.add(btnRegistrar);

        JButton btnVolver = new JButton("VOLVER AL LOGIN");
        btnVolver.setBounds(260, 540, 140, 25);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVolver.setBackground(Color.WHITE);
        btnVolver.setForeground(new Color(10, 56, 123));
        btnVolver.setBorder(BorderFactory.createLineBorder(new Color(10, 56, 123), 1));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        panelCard.add(btnVolver);

        panelFondo.add(panelCard);
        add(panelFondo);
    }
}
