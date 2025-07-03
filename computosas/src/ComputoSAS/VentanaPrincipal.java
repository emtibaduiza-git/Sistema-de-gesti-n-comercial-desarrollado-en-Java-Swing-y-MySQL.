package ComputoSAS;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class VentanaPrincipal extends JFrame {

    private Connection conexion;
    private Inventario inventario = new Inventario();

    public VentanaPrincipal() {
        // Conexión a la base de datos
        conexion = ConexionMySQL.conectar();
        if (conexion == null) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar a la base de datos.");
            System.exit(1);
        }

        setTitle("Menú Principal");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Ventana maximizada
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel con fondo
        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BoxLayout(fondo, BoxLayout.Y_AXIS));
        setContentPane(fondo);

        // Logo centrado y escalado
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(400, 200, Image.SCALE_SMOOTH);
        ImageIcon iconoEscalado = new ImageIcon(imagenEscalada);

        JLabel lblLogo = new JLabel(iconoEscalado);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));

        fondo.add(lblLogo);

        // Tamaño grande para botones
        Dimension tamañoBoton = new Dimension(250, 80);

        // Crear botones
        JButton btnClientes = new JButton("Clientes");
        JButton btnVentas = new JButton("Ventas");
        JButton btnInventario = new JButton("Inventario");
        JButton btnProductos = new JButton("Productos");
        JButton btnProveedores = new JButton("Proveedores");
        JButton btnSalir = new JButton("Salir");

        // Asignar tamaño
        JButton[] botones = {btnClientes, btnVentas, btnInventario, btnProductos, btnProveedores, btnSalir};
        for (JButton boton : botones) {
            boton.setPreferredSize(tamañoBoton);
        }

        // Crear filas de botones (3 filas horizontales)
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        JPanel fila3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));

        fila1.setOpaque(false);
        fila2.setOpaque(false);
        fila3.setOpaque(false);

        fila1.add(btnClientes);
        fila1.add(btnVentas);

        fila2.add(btnInventario);
        fila2.add(btnProductos);

        fila3.add(btnProveedores);
        fila3.add(btnSalir);

        // Espacio entre filas
        fondo.add(Box.createVerticalStrut(30));
        fondo.add(fila1);
        fondo.add(Box.createVerticalStrut(30));
        fondo.add(fila2);
        fondo.add(Box.createVerticalStrut(30));
        fondo.add(fila3);

        // Acciones
        btnClientes.addActionListener(e -> abrirVentanaClientes());
        btnVentas.addActionListener(e -> abrirVentanaVentas());
        btnInventario.addActionListener(e -> abrirVentanaInventario());
        btnProveedores.addActionListener(e -> abrirVentanaProveedores());
        btnProductos.addActionListener(e -> abrirVentanaProductos());
        btnSalir.addActionListener(e -> System.exit(0));
    }

    private void abrirVentanaClientes() {
        VentanaClientes ventanaClientes = new VentanaClientes(conexion, this);
        this.setVisible(false);
        ventanaClientes.setVisible(true);
    }


    private void abrirVentanaProveedores() {
        VentanaProveedores ventanaProveedores = new VentanaProveedores(conexion, this);
        this.setVisible(false);
        ventanaProveedores.setVisible(true);
    }

    private void abrirVentanaProductos() {
        VentanaProductos ventanaProductos = new VentanaProductos(conexion, this);
        this.setVisible(false);
        ventanaProductos.setVisible(true);
    }


    private void abrirVentanaVentas() {
        VentanaVentas ventanaVentas = new VentanaVentas(conexion,this); // ✅ aquí se pasa la conexión MySQL
        this.setVisible(false);
        ventanaVentas.setVisible(true);
    }

    private void abrirVentanaInventario() {
        VentanaInventario ventanaInventario = new VentanaInventario(conexion,this);
        this.setVisible(false);
        ventanaInventario.setVisible(true);
    }

    // Clase interna para fondo
    class PanelConFondo extends JPanel {
        private Image fondo;

        public PanelConFondo(String ruta) {
            this.fondo = new ImageIcon(getClass().getResource(ruta)).getImage();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
