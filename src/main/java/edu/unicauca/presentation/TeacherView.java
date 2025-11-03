package edu.unicauca.presentation;

import javax.swing.*;
import java.awt.*;
import edu.unicauca.components.RoundPanel;
import access.models.ModalityEnum;

/**
 *
 * @author laura
 */
public class TeacherView extends JFrame {

    private RoundPanel panelCard;
    private JTextField projectTitle;
    private JTextField director;
    private JTextField codirector;
    private JTextField student1;
    private JTextField student2;
    private JComboBox<String> modality;
    private JTextArea generalObjective;
    private JTextArea specificObjective;
    private JButton format;
    private JButton letter;
    private JButton send;
    private JButton btnBackLogin;
    private JComboBox<String> menu;

    public TeacherView() {
        setTitle("Universidad del Cauca - Panel Profesor");
        setSize(1300, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel de fondo
        JPanel panelFondo = new JPanel();
        panelFondo.setBackground(new Color(240, 240, 240));
        panelFondo.setLayout(null);
        add(panelFondo);

        // Cabecera
        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(new Color(15, 71, 151));
        panelHeader.setBounds(0, 0, 1300, 130);
        panelHeader.setLayout(null);
        panelFondo.add(panelHeader);

        JLabel lblUni = new JLabel("Universidad del Cauca");
        lblUni.setForeground(Color.WHITE);
        lblUni.setFont(new Font("Sylfaen", Font.PLAIN, 24));
        lblUni.setBounds(140, 35, 300, 30);
        panelHeader.add(lblUni);

        JLabel lblModulo = new JLabel("Gestión del Proceso de Trabajo de Grado");
        lblModulo.setForeground(Color.WHITE);
        lblModulo.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblModulo.setBounds(450, 35, 500, 30);
        panelHeader.add(lblModulo);

        JLabel lblPanel = new JLabel("Panel docente");
        lblPanel.setForeground(Color.WHITE);
        lblPanel.setFont(new Font("Baskerville Old Face", Font.PLAIN, 24));
        lblPanel.setBounds(950, 35, 250, 30);
        panelHeader.add(lblPanel);

        btnBackLogin = new JButton("Cerrar sesión");
        btnBackLogin.setForeground(new Color(15, 78, 151));
        btnBackLogin.setBounds(1100, 70, 150, 35);
        panelHeader.add(btnBackLogin);

        // Panel principal redondeado
        panelCard = new RoundPanel(30, new Color(209, 223, 229), new Color(180, 180, 180), 2);
        panelCard.setBounds(250, 150, 900, 600);
        panelFondo.add(panelCard);
        panelCard.setLayout(null);

        JLabel lblTitleCard = new JLabel("Subir formato A");
        lblTitleCard.setForeground(new Color(15, 78, 151));
        lblTitleCard.setFont(new Font("Baskerville Old Face", Font.BOLD, 28));
        lblTitleCard.setBounds(320, 20, 300, 40);
        panelCard.add(lblTitleCard);

        // Campos de formulario
        projectTitle = new JTextField();
        projectTitle.setBounds(30, 90, 250, 25);
        panelCard.add(projectTitle);

        modality = new JComboBox<>();
        for(ModalityEnum m : ModalityEnum.values())
            modality.addItem(m.getName());
        modality.setBounds(30, 140, 250, 25);
        panelCard.add(modality);

        student1 = new JTextField();
        student1.setBounds(30, 190, 250, 25);
        panelCard.add(student1);

        student2 = new JTextField();
        student2.setBounds(30, 240, 250, 25);
        panelCard.add(student2);

        director = new JTextField();
        director.setBounds(30, 290, 250, 25);
        panelCard.add(director);

        codirector = new JTextField();
        codirector.setBounds(30, 340, 250, 25);
        panelCard.add(codirector);

        generalObjective = new JTextArea();
        JScrollPane scrollGeneral = new JScrollPane(generalObjective);
        scrollGeneral.setBounds(300, 90, 550, 100);
        panelCard.add(scrollGeneral);

        specificObjective = new JTextArea();
        JScrollPane scrollSpecific = new JScrollPane(specificObjective);
        scrollSpecific.setBounds(300, 200, 550, 100);
        panelCard.add(scrollSpecific);

        format = new JButton("Subir formato A");
        format.setBackground(new Color(15, 78, 151));
        format.setForeground(Color.WHITE);
        format.setBounds(300, 320, 150, 30);
        panelCard.add(format);

        letter = new JButton("Subir carta");
        letter.setBackground(new Color(15, 78, 151));
        letter.setForeground(Color.WHITE);
        letter.setBounds(470, 320, 150, 30);
        panelCard.add(letter);

        send = new JButton("Enviar formato A");
        send.setBackground(new Color(15, 78, 151));
        send.setForeground(Color.WHITE);
        send.setBounds(320, 380, 200, 40);
        panelCard.add(send);

        JLabel lblMenu = new JLabel("Menú de usuario");
        lblMenu.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblMenu.setForeground(new Color(15, 78, 151));
        lblMenu.setBounds(40, 150, 200, 25);
        panelFondo.add(lblMenu);

        menu = new JComboBox<>();
        menu.setBounds(40, 180, 150, 30);
        panelFondo.add(menu);
    }

    // Getters
    public JButton getBtnBackLogin() { return btnBackLogin; }
    public JTextField getProjectTitle() { return projectTitle; }
    public JTextField getDirector() { return director; }
    public JTextField getCodirector() { return codirector; }
    public JTextField getStudent1() { return student1; }
    public JTextField getStudent2() { return student2; }
    public JComboBox<String> getModality() { return modality; }
    public JTextArea getGeneralObjective() { return generalObjective; }
    public JTextArea getSpecificObjective() { return specificObjective; }
    public JButton getFormatButton() { return format; }
    public JButton getLetterButton() { return letter; }
    public JButton getSendButton() { return send; }
    public JComboBox<String> getMenu() { return menu; }
    public RoundPanel getPanelCard() { return panelCard; }

    public void showMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Módulo de profesor", messageType);
    }
}
