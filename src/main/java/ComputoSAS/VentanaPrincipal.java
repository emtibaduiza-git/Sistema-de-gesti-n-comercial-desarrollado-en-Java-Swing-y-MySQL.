package ComputoSAS;

import Estilo.DiseñoEstilo;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class VentanaPrincipal extends JFrame {

    private final boolean esAdmin;
    private final Connection conexion;

    private JButton btnClientes;
    private JButton btnProveedores;
    private JButton btnProductos;
    private JButton btnInventario;
    private JButton btnVentas;
    private JButton btnSalir;

    public VentanaPrincipal(Connection conexion, boolean esAdmin) {

        this.conexion = conexion;
        this.esAdmin = esAdmin;

        setTitle("Menú Principal - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        DiseñoEstilo.aplicarFuenteGlobal();

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(
                this,
                "/imagenes/fondo.jpg",
                "/imagenes/logo.png"
        );

        fondo.setLayout(new BorderLayout());

        crearBotones();
        configurarAcciones();

        JPanel panelContenido = new JPanel();
        panelContenido.setOpaque(false);
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(50, 60, 20, 20));

        JLabel logo = crearLogoEscalado("/imagenes/logo.png", 120, 120);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelContenido.add(logo);
        panelContenido.add(Box.createVerticalStrut(30));

        if (esAdmin) {

            panelContenido.add(crearBoton(btnClientes));
            panelContenido.add(Box.createVerticalStrut(10));

            panelContenido.add(crearBoton(btnProveedores));
            panelContenido.add(Box.createVerticalStrut(10));

            panelContenido.add(crearBoton(btnProductos));
            panelContenido.add(Box.createVerticalStrut(10));

            panelContenido.add(crearBoton(btnInventario));
            panelContenido.add(Box.createVerticalStrut(10));

            panelContenido.add(crearBoton(btnVentas));

        } else {

            panelContenido.add(crearBoton(btnProductos));
            panelContenido.add(Box.createVerticalStrut(10));

            panelContenido.add(crearBoton(btnVentas));
        }

        panelContenido.add(Box.createVerticalStrut(30));
        panelContenido.add(crearBoton(btnSalir));

        fondo.add(panelContenido, BorderLayout.CENTER);

        setVisible(true);
    }

    private void crearBotones() {

        btnClientes = new JButton("Clientes");
        btnProveedores = new JButton("Proveedores");
        btnProductos = new JButton("Productos");
        btnInventario = new JButton("Inventario");
        btnVentas = new JButton("Ventas");
        btnSalir = new JButton("Salir");

        DiseñoEstilo.aplicarEstiloBoton(btnClientes);
        DiseñoEstilo.aplicarEstiloBoton(btnProveedores);
        DiseñoEstilo.aplicarEstiloBoton(btnProductos);
        DiseñoEstilo.aplicarEstiloBoton(btnInventario);
        DiseñoEstilo.aplicarEstiloBoton(btnVentas);
        DiseñoEstilo.aplicarEstiloBoton(btnSalir);
    }

    private void configurarAcciones() {

        btnClientes.addActionListener(e -> {
            setVisible(false);
            new VentanaClientes(conexion, this).setVisible(true);
        });

        btnProveedores.addActionListener(e -> {
            setVisible(false);
            new VentanaProveedores(conexion, this).setVisible(true);
        });

        btnProductos.addActionListener(e -> {
            setVisible(false);
            new VentanaProductos(conexion, this, esAdmin).setVisible(true);
        });

        btnInventario.addActionListener(e -> {
            setVisible(false);
            new VentanaInventario(conexion, this, esAdmin).setVisible(true);
        });

        btnVentas.addActionListener(e -> {
            setVisible(false);
            new VentanaVentas(conexion, this, esAdmin).setVisible(true);
        });

        btnSalir.addActionListener(e -> System.exit(0));
    }

    private JButton crearBoton(JButton boton) {

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(220, 45));
        boton.setPreferredSize(new Dimension(220, 45));

        return boton;
    }

    private JLabel crearLogoEscalado(String ruta, int ancho, int alto) {

        java.net.URL url = getClass().getResource(ruta);

        if (url == null) {
            System.out.println("⚠ Logo no encontrado: " + ruta);
            return new JLabel("LOGO");
        }

        ImageIcon icon = new ImageIcon(url);

        Image img = icon.getImage().getScaledInstance(
                ancho,
                alto,
                Image.SCALE_SMOOTH
        );

        return new JLabel(new ImageIcon(img));
    }
}