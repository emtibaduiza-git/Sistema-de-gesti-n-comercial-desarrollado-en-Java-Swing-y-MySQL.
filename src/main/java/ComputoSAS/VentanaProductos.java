package ComputoSAS;

import Dao.ProductoDAO;
import Estilo.DiseñoEstilo;
import Modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class VentanaProductos extends JFrame {
    private final Connection conexion;
    private final JFrame ventanaPrincipal;
    private final boolean esAdmin;

    private JTable tabla;
    private DefaultTableModel modelo;
    private List<Producto> listaProductos;

    private JTextField tfId, tfNombre, tfDescripcion, tfCantidad, tfPrecio, tfProveedor;
    private final ProductoDAO productoDAO;

    public VentanaProductos(Connection conexion, JFrame ventanaPrincipal, boolean esAdmin) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;
        this.esAdmin = esAdmin;
        this.productoDAO = new ProductoDAO(conexion);

        setTitle("Gestión de Productos - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(
                this,
                "/imagenes/fondo.jpg",
                "/imagenes/logo.png"
        );

        fondo.setLayout(new BorderLayout());

        fondo.add(crearEncabezado(), BorderLayout.NORTH);
        fondo.add(crearTabla(), BorderLayout.CENTER);

        // ==========================
        // PANEL INFERIOR
        // ==========================
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.setOpaque(false);

        // Formulario solo para administradores
        if (esAdmin) {
            panelSur.add(crearFormularioYBotones(), BorderLayout.CENTER);
        }

        // Botones de navegación
        JPanel panelNavegacion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panelNavegacion.setOpaque(false);

        JButton btnVolver = new JButton("Volver");
        JButton btnSalir = new JButton("Salir");

        btnVolver.setPreferredSize(new Dimension(100, 35));
        btnSalir.setPreferredSize(new Dimension(100, 35));

        DiseñoEstilo.aplicarEstiloBoton(btnVolver);
        DiseñoEstilo.aplicarEstiloBoton(btnSalir);

        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        btnSalir.addActionListener(e -> System.exit(0));

        panelNavegacion.add(btnVolver);
        panelNavegacion.add(btnSalir);

        panelSur.add(panelNavegacion, BorderLayout.SOUTH);

        fondo.add(panelSur, BorderLayout.SOUTH);

        cargarProductosEnTabla();

        setVisible(true);
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 40, 0, 0));

        JLabel lblLogo = DiseñoEstilo.crearLogo("/imagenes/logo.png", 80, 40);
        JLabel lblTitulo = new JLabel("Productos");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitulo.setForeground(DiseñoEstilo.COLOR_TEXTO);

        panel.add(lblLogo);
        panel.add(lblTitulo);

        return panel;
    }

    private JScrollPane crearTabla() {
        modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Cantidad", "Precio", "Proveedor"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && esAdmin) {
                Producto p = listaProductos.get(fila);
                tfId.setText(p.getIdProducto());
                tfNombre.setText(p.getNombre());
                tfDescripcion.setText(p.getDescripcion());
                tfCantidad.setText(String.valueOf(p.getCantidad()));
                tfPrecio.setText(String.valueOf(p.getPrecio()));
                tfProveedor.setText(p.getProveedor());
            }
        });

        DiseñoEstilo.aplicarEstiloTabla(tabla);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(800, 400));
        return scroll;
    }

    private JPanel crearFormularioYBotones() {
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        JPanel panelFormulario = new JPanel(new GridLayout(2, 6, 10, 5));
        panelFormulario.setOpaque(false);
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));

        tfId = new JTextField();
        tfNombre = new JTextField();
        tfDescripcion = new JTextField();
        tfCantidad = new JTextField();
        tfPrecio = new JTextField();
        tfProveedor = new JTextField();

        panelFormulario.add(new JLabel("ID:"));
        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(new JLabel("Descripción:"));
        panelFormulario.add(new JLabel("Cantidad:"));
        panelFormulario.add(new JLabel("Precio:"));
        panelFormulario.add(new JLabel("Proveedor:"));

        panelFormulario.add(tfId);
        panelFormulario.add(tfNombre);
        panelFormulario.add(tfDescripcion);
        panelFormulario.add(tfCantidad);
        panelFormulario.add(tfPrecio);
        panelFormulario.add(tfProveedor);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotones.setOpaque(false);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnVolver = new JButton("Volver");

        for (JButton btn : new JButton[]{btnAgregar, btnEditar, btnEliminar, btnVolver}) {
            DiseñoEstilo.aplicarEstiloBoton(btn);
            panelBotones.add(btn);
        }

        btnAgregar.addActionListener(e -> agregarProducto());
        btnEditar.addActionListener(e -> editarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        panelInferior.add(panelFormulario, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        return panelInferior;
    }

    private void cargarProductosEnTabla() {
        modelo.setRowCount(0);
        listaProductos = productoDAO.obtenerTodos();
        for (Producto p : listaProductos) {
            modelo.addRow(new Object[]{
                    p.getIdProducto(), p.getNombre(), p.getDescripcion(),
                    p.getCantidad(), p.getPrecio(), p.getProveedor()
            });
        }
    }

    private void agregarProducto() {
        if (!validarCampos()) return;

        Producto p = new Producto(
                tfId.getText(), tfNombre.getText(), tfDescripcion.getText(),
                Integer.parseInt(tfCantidad.getText()), Double.parseDouble(tfPrecio.getText()), tfProveedor.getText()
        );

        if (productoDAO.insertar(p)) {
            listaProductos.add(p);
            modelo.addRow(new Object[]{
                    p.getIdProducto(), p.getNombre(), p.getDescripcion(),
                    p.getCantidad(), p.getPrecio(), p.getProveedor()
            });
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "❌ No se pudo agregar el producto.");
        }
    }

    private void editarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || !validarCampos()) return;

        Producto p = listaProductos.get(fila);
        p.setNombre(tfNombre.getText());
        p.setDescripcion(tfDescripcion.getText());
        p.setCantidad(Integer.parseInt(tfCantidad.getText()));
        p.setPrecio(Double.parseDouble(tfPrecio.getText()));
        p.setProveedor(tfProveedor.getText());

        if (productoDAO.actualizar(p)) {
            modelo.setValueAt(p.getNombre(), fila, 1);
            modelo.setValueAt(p.getDescripcion(), fila, 2);
            modelo.setValueAt(p.getCantidad(), fila, 3);
            modelo.setValueAt(p.getPrecio(), fila, 4);
            modelo.setValueAt(p.getProveedor(), fila, 5);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Error al actualizar el producto.");
        }
    }

    private void eliminarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;

        Producto p = listaProductos.get(fila);
        if (productoDAO.eliminar(p.getIdProducto())) {
            listaProductos.remove(fila);
            modelo.removeRow(fila);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "❌ No se pudo eliminar el producto.");
        }
    }

    private boolean validarCampos() {
        if (tfId.getText().trim().isEmpty() || tfNombre.getText().trim().isEmpty() ||
                tfDescripcion.getText().trim().isEmpty() || tfCantidad.getText().trim().isEmpty() ||
                tfPrecio.getText().trim().isEmpty() || tfProveedor.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Todos los campos son obligatorios.");
            return false;
        }

        try {
            int cantidad = Integer.parseInt(tfCantidad.getText().trim());
            if (cantidad < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Cantidad debe ser un número entero no negativo.");
            return false;
        }

        try {
            double precio = Double.parseDouble(tfPrecio.getText().trim());
            if (precio < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Precio debe ser un número positivo.");
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        tfId.setText("");
        tfNombre.setText("");
        tfDescripcion.setText("");
        tfCantidad.setText("");
        tfPrecio.setText("");
        tfProveedor.setText("");
        tabla.clearSelection();
    }
}

