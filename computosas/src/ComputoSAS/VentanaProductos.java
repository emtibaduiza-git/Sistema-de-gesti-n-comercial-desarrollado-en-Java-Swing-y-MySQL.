package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaProductos extends JFrame {
    private Connection conexion;
    private JTable tabla;
    private DefaultTableModel modelo;
    private List<Producto> listaProductos = new ArrayList<>();
    private JTextField tfId, tfNombre, tfDescripcion, tfCantidad, tfPrecio, tfProveedor;
    private JFrame ventanaPrincipal;

    public VentanaProductos(Connection conexion, JFrame ventanaPrincipal) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;
        setTitle("Gestión de Productos");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Fondo
        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        // Logo
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        fondo.add(lblLogo, BorderLayout.NORTH);

        // Tabla
        modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Cantidad", "Precio", "Proveedor"}, 0);
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        fondo.add(scroll, BorderLayout.CENTER);

        // Formulario
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 10, 10));
        panelFormulario.setOpaque(false);
        tfId = new JTextField();
        tfNombre = new JTextField();
        tfDescripcion = new JTextField();
        tfCantidad = new JTextField();
        tfPrecio = new JTextField();
        tfProveedor = new JTextField();

        panelFormulario.add(new JLabel("ID:")); panelFormulario.add(tfId);
        panelFormulario.add(new JLabel("Nombre:")); panelFormulario.add(tfNombre);
        panelFormulario.add(new JLabel("Descripción:")); panelFormulario.add(tfDescripcion);
        panelFormulario.add(new JLabel("Cantidad:")); panelFormulario.add(tfCantidad);
        panelFormulario.add(new JLabel("Precio:")); panelFormulario.add(tfPrecio);
        panelFormulario.add(new JLabel("Proveedor:")); panelFormulario.add(tfProveedor);

        fondo.add(panelFormulario, BorderLayout.WEST);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panelBotones.setOpaque(false);
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnVolver = new JButton("Volver");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVolver);
        fondo.add(panelBotones, BorderLayout.SOUTH);

        // Listeners
        btnAgregar.addActionListener(e -> agregarProducto());
        btnEditar.addActionListener(e -> editarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnVolver.addActionListener(e -> {
            this.dispose();
            ventanaPrincipal.setVisible(true);
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                Producto p = listaProductos.get(fila);
                tfId.setText(p.getIdProducto());
                tfNombre.setText(p.getNombre());
                tfDescripcion.setText(p.getDescripcion());
                tfCantidad.setText(String.valueOf(p.getCantidad()));
                tfPrecio.setText(String.valueOf(p.getPrecio()));
                tfProveedor.setText(p.getProveedor());
            }
        });

        cargarDesdeBD();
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

    private void agregarProducto() {
        try {
            Producto p = new Producto(
                    tfId.getText(), tfNombre.getText(), tfDescripcion.getText(),
                    Integer.parseInt(tfCantidad.getText()), Double.parseDouble(tfPrecio.getText()), tfProveedor.getText()
            );
            listaProductos.add(p);
            modelo.addRow(new Object[]{
                    p.getIdProducto(), p.getNombre(), p.getDescripcion(),
                    p.getCantidad(), p.getPrecio(), p.getProveedor()
            });
            guardarEnBD(p);
            limpiarCampos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al agregar: " + e.getMessage());
        }
    }

    private void editarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Producto p = listaProductos.get(fila);
            p.setNombre(tfNombre.getText());
            p.setDescripcion(tfDescripcion.getText());
            p.setCantidad(Integer.parseInt(tfCantidad.getText()));
            p.setPrecio(Double.parseDouble(tfPrecio.getText()));
            p.setProveedor(tfProveedor.getText());

            modelo.setValueAt(p.getNombre(), fila, 1);
            modelo.setValueAt(p.getDescripcion(), fila, 2);
            modelo.setValueAt(p.getCantidad(), fila, 3);
            modelo.setValueAt(p.getPrecio(), fila, 4);
            modelo.setValueAt(p.getProveedor(), fila, 5);

            actualizarEnBD(p);
            limpiarCampos();
        }
    }

    private void eliminarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Producto p = listaProductos.get(fila);
            eliminarDeBD(p.getIdProducto());
            listaProductos.remove(fila);
            modelo.removeRow(fila);
            limpiarCampos();
        }
    }

    private void guardarEnBD(Producto p) {
        String sql = "INSERT INTO productos (id, nombre, descripcion, cantidad, precio, proveedor) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, p.getIdProducto());
            pstmt.setString(2, p.getNombre());
            pstmt.setString(3, p.getDescripcion());
            pstmt.setInt(4, p.getCantidad());
            pstmt.setDouble(5, p.getPrecio());
            pstmt.setString(6, p.getProveedor());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al guardar producto: " + e.getMessage());
        }
    }

    private void actualizarEnBD(Producto p) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, cantidad=?, precio=?, proveedor=? WHERE id=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setString(2, p.getDescripcion());
            pstmt.setInt(3, p.getCantidad());
            pstmt.setDouble(4, p.getPrecio());
            pstmt.setString(5, p.getProveedor());
            pstmt.setString(6, p.getIdProducto());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar producto: " + e.getMessage());
        }
    }

    private void eliminarDeBD(String id) {
        String sql = "DELETE FROM productos WHERE id=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar producto: " + e.getMessage());
        }
    }

    private void cargarDesdeBD() {
        String sql = "SELECT * FROM productos";
        try (Statement stmt = conexion.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Producto p = new Producto(
                        rs.getString("id"), rs.getString("nombre"),
                        rs.getString("descripcion"), rs.getInt("cantidad"),
                        rs.getDouble("precio"), rs.getString("proveedor")
                );
                listaProductos.add(p);
                modelo.addRow(new Object[]{
                        p.getIdProducto(), p.getNombre(), p.getDescripcion(),
                        p.getCantidad(), p.getPrecio(), p.getProveedor()
                });
            }
        } catch (Exception e) {
            System.out.println("Error al cargar productos: " + e.getMessage());
        }
    }

    // Clase para fondo personalizado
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
}
