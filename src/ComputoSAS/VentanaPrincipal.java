package ComputoSAS;

import Estilo.DiseñoEstilo;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class VentanaPrincipal extends JFrame {
    private final boolean esAdmin;
    private final Connection conexion;
    private JButton btnClientes, btnProveedores, btnProductos, btnInventario, btnVentas, btnSalir;

    public VentanaPrincipal(Connection conexion, boolean esAdmin) {
        this.conexion = conexion;
        this.esAdmin = esAdmin;

        setTitle("Menú Principal - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        DiseñoEstilo.aplicarFuenteGlobal();
        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/Imagenes/fondo.jpg", null);

        crearBotones();
        configurarAcciones();

        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.setOpaque(false);
        panelContenido.setBorder(BorderFactory.createEmptyBorder(50, 60, 20, 20));

        // LOGO ESCALADO
        JLabel logo = crearLogoEscalado("/Imagenes/logo.png", 120, 120);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelContenido.add(logo);
        panelContenido.add(Box.createVerticalStrut(30));

        // BOTONES
        if (esAdmin) {
            panelContenido.add(crearBoton(btnClientes));
            panelContenido.add(crearBoton(btnProveedores));
            panelContenido.add(crearBoton(btnProductos));
            panelContenido.add(crearBoton(btnInventario));
            panelContenido.add(crearBoton(btnVentas));
        } else {
            panelContenido.add(crearBoton(btnProductos));
            panelContenido.add(crearBoton(btnVentas));
        }

        panelContenido.add(Box.createVerticalStrut(30));
        panelContenido.add(crearBoton(btnSalir));

        fondo.setLayout(new BorderLayout());
        fondo.add(panelContenido, BorderLayout.WEST);
    }

    private JLabel crearLogoEscalado(String ruta, int ancho, int alto) {
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource(ruta));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new JLabel(new ImageIcon(imagenEscalada));
    }

    private void crearBotones() {
        btnClientes = new JButton("Clientes");
        btnProveedores = new JButton("Proveedores");
        btnProductos = new JButton("Productos");
        btnInventario = new JButton("Inventario");
        btnVentas = new JButton("Ventas");
        btnSalir = new JButton("Cerrar sesión");

        JButton[] botones = {btnClientes, btnProveedores, btnProductos, btnInventario, btnVentas, btnSalir};
        for (JButton btn : botones) {
            btn.setPreferredSize(new Dimension(240, 60)); // Botón grande
            btn.setMaximumSize(new Dimension(240, 60));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            DiseñoEstilo.aplicarEstiloBoton(btn);
        }
    }

    private Component crearBoton(JButton boton) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(boton);
        panel.add(Box.createVerticalStrut(20));
        return panel;
    }

    private void configurarAcciones() {
        btnClientes.addActionListener(e -> abrirVentana(new VentanaClientes(conexion, this)));
        btnProveedores.addActionListener(e -> abrirVentana(new VentanaProveedores(conexion, this)));
        btnProductos.addActionListener(e -> abrirVentana(new VentanaProductos(conexion, this, esAdmin)));
        btnInventario.addActionListener(e -> abrirVentana(new VentanaInventario(conexion, this, esAdmin)));
        btnVentas.addActionListener(e -> abrirVentana(new VentanaVentas(conexion, this, esAdmin)));
        btnSalir.addActionListener(e -> {
            dispose();
            new VentanaInicio().setVisible(true);
        });
    }

    private void abrirVentana(JFrame ventana) {
        setVisible(false);
        ventana.setVisible(true);
    }
}
