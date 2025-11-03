package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import edu.unicauca.components.RoundPanel;

/**
 *
 * @author laura
 */

public class LoginFrame extends JFrame {

    private JTextField txtCorreo;
    private JPasswordField txtPassword;

    public LoginFrame() {
        // Configuracion general
        setTitle("Universidad del Cauca - Inicio de Sesión");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panelFondo = new JPanel();
        panelFondo.setBackground(new Color(10, 56, 123));
        panelFondo.setLayout(new GridBagLayout());

        // Panel blanca centrada
        RoundPanel panelCard = new RoundPanel(30, Color.WHITE);
        panelCard.setPreferredSize(new Dimension(400, 500));
        panelCard.setLayout(null);
        panelCard.setOpaque(false);
        panelCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblLogo = new JLabel();
        lblLogo.setBounds(170, 25, 60, 94);
        ImageIcon logo = new ImageIcon(getClass().getResource("/edu/unicauca/resources/logoUnicauca.png"));
        Image img = logo.getImage().getScaledInstance(60, 94, Image.SCALE_SMOOTH);
        lblLogo.setIcon(new ImageIcon(img));
        panelCard.add(lblLogo);

        JLabel lblTitulo = new JLabel("BIENVENIDO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(10, 56, 123));
        lblTitulo.setBounds(0, 130, 400, 30);
        panelCard.add(lblTitulo);

        JLabel lblCorreo = new JLabel("<html>Correo electrónico <font color='red'>*</font></html>");
        lblCorreo.setBounds(50, 180, 300, 20);
        lblCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelCard.add(lblCorreo);

        txtCorreo = new JTextField("Correo electrónico");
        txtCorreo.setBounds(50, 205, 300, 35);
        txtCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCorreo.setForeground(Color.GRAY);
        txtCorreo.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));

        txtCorreo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtCorreo.getText().equals("Correo electrónico")) {
                    txtCorreo.setText("");
                    txtCorreo.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtCorreo.getText().isEmpty()) {
                    txtCorreo.setText("Correo electrónico");
                    txtCorreo.setForeground(Color.GRAY);
                }
            }
        });
        panelCard.add(txtCorreo);

        JLabel lblPass = new JLabel("<html>Contraseña <font color='red'>*</font></html>");
        lblPass.setBounds(50, 255, 300, 20);
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelCard.add(lblPass);

        txtPassword = new JPasswordField("Contraseña");
        txtPassword.setEchoChar((char) 0);
        txtPassword.setBounds(50, 280, 300, 35);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setForeground(Color.GRAY);
        txtPassword.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));

        txtPassword.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (String.valueOf(txtPassword.getPassword()).equals("Contraseña")) {
                    txtPassword.setText("");
                    txtPassword.setForeground(Color.BLACK);
                    txtPassword.setEchoChar('•');
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (String.valueOf(txtPassword.getPassword()).isEmpty()) {
                    txtPassword.setText("Contraseña");
                    txtPassword.setForeground(Color.GRAY);
                    txtPassword.setEchoChar((char) 0);
                }
            }
        });
        panelCard.add(txtPassword);

        JLabel lblRegistro = new JLabel("¿No tienes una cuenta? ");
        lblRegistro.setBounds(90, 340, 200, 30);
        lblRegistro.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRegistro.setForeground(Color.GRAY);
        panelCard.add(lblRegistro);

        JLabel lblLinkRegistro = new JLabel("Regístrate aquí");
        lblLinkRegistro.setBounds(230, 340, 150, 30);
        lblLinkRegistro.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLinkRegistro.setForeground(new Color(10, 56, 123));
        lblLinkRegistro.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLinkRegistro.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                RegisterFrame registerFrame = new RegisterFrame();
                registerFrame.setVisible(true);
                dispose();
            }
        });
        panelCard.add(lblLinkRegistro);

        JButton btnLogin = new JButton("INICIAR SESIÓN");
        btnLogin.setBounds(120, 390, 160, 35);
        btnLogin.setBackground(new Color(10, 56, 123));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder());
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> iniciarSesion());
        panelCard.add(btnLogin);

        panelFondo.add(panelCard);
        add(panelFondo);
    }

    private void iniciarSesion() {
        String correo = txtCorreo.getText();
        String password = new String(txtPassword.getPassword());

        if (correo.isEmpty() || correo.equals("Correo electrónico") ||
            password.isEmpty() || password.equals("Contraseña")) {
            JOptionPane.showMessageDialog(this, "Por favor ingresa todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Iniciando sesión para: " + correo);
        }
    }
}