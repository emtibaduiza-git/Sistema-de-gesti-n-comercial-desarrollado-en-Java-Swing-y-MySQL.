package ComputoSAS;

import Dao.MovimientoInventarioDAO;
import Dao.ProductoDAO;
import Estilo.DiseñoEstilo;
import Modelo.MovimientoInventario;
import Modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDateTime;

public class VentanaInventario extends JFrame {
    private JTable tablaInventario, tablaBajos, tablaHistorial;
    private DefaultTableModel modeloInventario, modeloBajos, modeloHistorial;
    private final JFrame ventanaPrincipal;
    private final boolean esAdmin;

    private final ProductoDAO productoDAO;
    private final MovimientoInventarioDAO movimientoDAO;

    public VentanaInventario(Connection conexion, JFrame ventanaPrincipal, boolean esAdmin) {
        this.ventanaPrincipal = ventanaPrincipal;
        this.esAdmin = esAdmin;

        this.productoDAO = new ProductoDAO(conexion);
        this.movimientoDAO = new MovimientoInventarioDAO(conexion);

        setTitle("Inventario de Productos");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/imagenes/fondo.jpg", "/imagenes/logo.png");

        fondo.add(crearTabs(), BorderLayout.CENTER);
        fondo.add(crearFormularioMovimiento(), BorderLayout.SOUTH);

        cargarInventario();
        cargarProductosBajos();
        cargarHistorial();
    }

    private JTabbedPane crearTabs() {
        modeloInventario = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad", "Precio", "Total"}, 0);
        modeloBajos = new DefaultTableModel(new String[]{"ID", "Nombre", "Cantidad"}, 0);
        modeloHistorial = new DefaultTableModel(new String[]{"Producto", "Tipo", "Cantidad", "Fecha", "Descripción"}, 0);

        tablaInventario = new JTable(modeloInventario);
        tablaBajos = new JTable(modeloBajos);
        tablaHistorial = new JTable(modeloHistorial);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Inventario", new JScrollPane(tablaInventario));
        tabs.add("Productos Bajos", new JScrollPane(tablaBajos));
        tabs.add("Historial", new JScrollPane(tablaHistorial));

        return tabs;
    }

    private JPanel crearFormularioMovimiento() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setOpaque(false);

        JPanel panelCampos = new JPanel(new GridLayout(3, 5, 10, 10));
        panelCampos.setOpaque(false);
        panelCampos.setBorder(BorderFactory.createTitledBorder("Registrar Movimiento"));

        JTextField tfId = new JTextField();
        JTextField tfNombre = new JTextField();
        JTextField tfPrecio = new JTextField();
        JTextField tfCantidad = new JTextField();
        JTextField tfDescripcion = new JTextField();
        JLabel lblTotal = new JLabel();

        JButton btnEntrega = new JButton("Registrar Entrega");
        JButton btnRetiro = new JButton("Registrar Retiro");
        JButton btnVolver = new JButton("Volver");

        btnEntrega.addActionListener(e -> registrarMovimiento(tfId, tfNombre, tfPrecio, tfCantidad, tfDescripcion, lblTotal, "Entrada"));
        btnRetiro.addActionListener(e -> registrarMovimiento(tfId, tfNombre, tfPrecio, tfCantidad, tfDescripcion, lblTotal, "Salida"));
        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        panelCampos.add(new JLabel("ID Producto:"));
        panelCampos.add(tfId);
        panelCampos.add(new JLabel("Nombre (si nuevo):"));
        panelCampos.add(tfNombre);
        panelCampos.add(btnEntrega);
        panelCampos.add(new JLabel("Precio (si nuevo):"));
        panelCampos.add(tfPrecio);
        panelCampos.add(new JLabel("Cantidad:"));
        panelCampos.add(tfCantidad);
        panelCampos.add(btnRetiro);
        panelCampos.add(new JLabel("Descripción:"));
        panelCampos.add(tfDescripcion);
        panelCampos.add(lblTotal);

        JPanel panelBotonVolver = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonVolver.setOpaque(false);
        panelBotonVolver.add(btnVolver);

        panelPrincipal.add(panelCampos, BorderLayout.CENTER);
        panelPrincipal.add(panelBotonVolver, BorderLayout.SOUTH);

        actualizarTotal(lblTotal);
        return panelPrincipal;
    }

    private void registrarMovimiento(JTextField tfId, JTextField tfNombre, JTextField tfPrecio,
                                     JTextField tfCantidad, JTextField tfDescripcion,
                                     JLabel lblTotal, String tipo) {
        try {
            String id = tfId.getText().trim();
            String nombre = tfNombre.getText().trim();
            double precio = tfPrecio.getText().isEmpty() ? 0 : Double.parseDouble(tfPrecio.getText().trim());
            int cantidad = Integer.parseInt(tfCantidad.getText().trim());
            String descripcion = tfDescripcion.getText().trim();

            Producto producto = productoDAO.buscarPorId(id);
            if (producto == null) {
                producto = new Producto(id, nombre, "", cantidad, precio, "");
                productoDAO.insertar(producto);
            } else {
                int nuevaCantidad = tipo.equals("Entrada")
                        ? producto.getCantidad() + cantidad
                        : Math.max(0, producto.getCantidad() - cantidad);
                productoDAO.actualizarCantidad(id, nuevaCantidad);
            }

            MovimientoInventario movimiento = new MovimientoInventario(id, tipo, cantidad, LocalDateTime.now(), descripcion);
            movimientoDAO.registrar(movimiento);

            cargarInventario();
            cargarProductosBajos();
            cargarHistorial();
            actualizarTotal(lblTotal);

            tfId.setText("");
            tfNombre.setText("");
            tfPrecio.setText("");
            tfCantidad.setText("");
            tfDescripcion.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void cargarInventario() {
        modeloInventario.setRowCount(0);
        for (Producto p : productoDAO.obtenerTodos()) {
            modeloInventario.addRow(new Object[]{
                    p.getIdProducto(), p.getNombre(), p.getCantidad(), p.getPrecio(), p.getCantidad() * p.getPrecio()
            });
        }
    }

    private void cargarProductosBajos() {
        modeloBajos.setRowCount(0);
        for (Producto p : productoDAO.obtenerTodos()) {
            if (p.getCantidad() <= 10) {
                modeloBajos.addRow(new Object[]{p.getIdProducto(), p.getNombre(), p.getCantidad()});
            }
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        for (MovimientoInventario m : movimientoDAO.obtenerTodos()) {
            modeloHistorial.addRow(new Object[]{
                    m.getIdProducto(), m.getTipoMovimiento(), m.getCantidad(), m.getFecha(), m.getDescripcion()
            });
        }
    }

    private void actualizarTotal(JLabel lblTotal) {
        double total = 0;
        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            total += (double) modeloInventario.getValueAt(i, 4);
        }
        lblTotal.setText("Total del Inventario: $" + total);
    }

}
