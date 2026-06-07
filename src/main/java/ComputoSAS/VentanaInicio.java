package ComputoSAS;

import Estilo.DiseñoEstilo;
import Utilidades.ConexionMySQL;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class VentanaInicio extends JFrame {

    public VentanaInicio() {
        setTitle("Bienvenido - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        DiseñoEstilo.aplicarFuenteGlobal();

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/imagenes/fondo.jpg", "/imagenes/logo.png");
        JPanel panelCentro = configurarContenidoCentro();

        fondo.add(panelCentro, BorderLayout.CENTER);
    }

    private JPanel configurarContenidoCentro() {
        JLabel lblTitulo = new JLabel("¿Cómo deseas ingresar?");
        DiseñoEstilo.aplicarEstiloTitulo(lblTitulo);
        lblTitulo.setHorizontalAlignment(SwingConstants.LEFT);

        JButton btnAdmin = crearBoton("Administrador", () -> iniciarVentanaPrincipal(true));
        JButton btnComprador = crearBoton("Comprador", () -> iniciarVentanaPrincipal(false));
        JButton btnSalir = crearBoton("Salir", () -> System.exit(0));

        JPanel panelBotones = configurarPanelBotones(btnAdmin, btnComprador, btnSalir);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(100, 100, 100, 100));
        panelCentro.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelCentro.add(lblTitulo);
        panelCentro.add(Box.createVerticalStrut(30));
        panelCentro.add(panelBotones);

        return panelCentro;
    }

    private JButton crearBoton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        DiseñoEstilo.aplicarEstiloBoton(boton);

        Dimension tamañoUniforme = new Dimension(240, 50);
        boton.setPreferredSize(tamañoUniforme);
        boton.setMaximumSize(tamañoUniforme);

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JPanel configurarPanelBotones(JButton... botones) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        for (JButton boton : botones) {
            panel.add(boton);
            panel.add(Box.createVerticalStrut(20));
        }

        return panel;
    }

    private void iniciarVentanaPrincipal(boolean esAdmin) {
        Connection conexion = ConexionMySQL.conectar();
        if (conexion != null) {
            dispose();
            new VentanaPrincipal(conexion, esAdmin).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo conectar a la base de datos.");
        }
    }
}
