package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaProveedores extends JFrame {
    private Connection conexion;
    private JFrame ventanaPrincipal;
    private JTable tabla;
    private DefaultTableModel modelo;
    private List<Proveedor> listaProveedores = new ArrayList<>();

    private JTextField tfId, tfNombre, tfDireccion, tfTelefono, tfCorreo, tfEmpresa;

    public VentanaProveedores(Connection conexion, JFrame ventanaPrincipal) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("Gestión de Proveedores");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Fondo
        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BoxLayout(fondo, BoxLayout.Y_AXIS));
        this.setContentPane(fondo);

        // Logo
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        fondo.add(lblLogo);

        // Tabla
        modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Dirección", "Teléfono", "Correo", "Empresa"}, 0);
        tabla = new JTable(modelo);
        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        fondo.add(scrollPane);

        // Formulario
        JPanel panelFormulario = new JPanel(new GridLayout(7, 2, 5, 5));
        panelFormulario.setOpaque(false);
        tfId = new JTextField();
        tfNombre = new JTextField();
        tfDireccion = new JTextField();
        tfTelefono = new JTextField();
        tfCorreo = new JTextField();
        tfEmpresa = new JTextField();

        panelFormulario.add(new JLabel("ID:")); panelFormulario.add(tfId);
        panelFormulario.add(new JLabel("Nombre:")); panelFormulario.add(tfNombre);
        panelFormulario.add(new JLabel("Dirección:")); panelFormulario.add(tfDireccion);
        panelFormulario.add(new JLabel("Teléfono:")); panelFormulario.add(tfTelefono);
        panelFormulario.add(new JLabel("Correo:")); panelFormulario.add(tfCorreo);
        panelFormulario.add(new JLabel("Empresa:")); panelFormulario.add(tfEmpresa);
        fondo.add(panelFormulario);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setOpaque(false);
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnVolver = new JButton("Volver");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVolver);
        fondo.add(panelBotones);

        // Eventos
        btnAgregar.addActionListener(e -> agregarProveedor());
        btnEditar.addActionListener(e -> editarProveedor());
        btnEliminar.addActionListener(e -> eliminarProveedor());
        btnVolver.addActionListener(e -> {
            this.dispose();
            ventanaPrincipal.setVisible(true);
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                Proveedor p = listaProveedores.get(fila);
                tfId.setText(p.getIdProveedor());
                tfNombre.setText(p.getNombre());
                tfDireccion.setText(p.getDireccion());
                tfTelefono.setText(p.getTelefono());
                tfCorreo.setText(p.getCorreo());
                tfEmpresa.setText(p.getEmpresa());
            }
        });

        cargarDesdeBD();
    }

    private void limpiarCampos() {
        tfId.setText("");
        tfNombre.setText("");
        tfDireccion.setText("");
        tfTelefono.setText("");
        tfCorreo.setText("");
        tfEmpresa.setText("");
        tabla.clearSelection();
    }

    private void agregarProveedor() {
        try {
            Proveedor p = new Proveedor(
                    tfId.getText(),
                    tfNombre.getText(),
                    tfDireccion.getText(),
                    tfTelefono.getText(),
                    tfCorreo.getText(),
                    tfEmpresa.getText()
            );
            listaProveedores.add(p);
            modelo.addRow(new String[]{
                    p.getIdProveedor(), p.getNombre(), p.getDireccion(),
                    p.getTelefono(), p.getCorreo(), p.getEmpresa()
            });
            guardarEnBD(p);
            limpiarCampos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al agregar proveedor: " + e.getMessage());
        }
    }

    private void editarProveedor() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Proveedor p = listaProveedores.get(fila);
            p.setIdProveedor(tfId.getText());
            p.setNombre(tfNombre.getText());
            p.setDireccion(tfDireccion.getText());
            p.setTelefono(tfTelefono.getText());
            p.setCorreo(tfCorreo.getText());
            p.setEmpresa(tfEmpresa.getText());

            modelo.setValueAt(p.getIdProveedor(), fila, 0);
            modelo.setValueAt(p.getNombre(), fila, 1);
            modelo.setValueAt(p.getDireccion(), fila, 2);
            modelo.setValueAt(p.getTelefono(), fila, 3);
            modelo.setValueAt(p.getCorreo(), fila, 4);
            modelo.setValueAt(p.getEmpresa(), fila, 5);

            actualizarEnBD(p);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor para editar.");
        }
    }

    private void eliminarProveedor() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Proveedor p = listaProveedores.get(fila);
            eliminarDeBD(p.getIdProveedor());
            listaProveedores.remove(fila);
            modelo.removeRow(fila);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor para eliminar.");
        }
    }

    private void guardarEnBD(Proveedor p) {
        String sql = "INSERT INTO proveedores (id, nombre, direccion, telefono, correo, empresa) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, p.getIdProveedor());
            pstmt.setString(2, p.getNombre());
            pstmt.setString(3, p.getDireccion());
            pstmt.setString(4, p.getTelefono());
            pstmt.setString(5, p.getCorreo());
            pstmt.setString(6, p.getEmpresa());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al guardar proveedor: " + e.getMessage());
        }
    }

    private void actualizarEnBD(Proveedor p) {
        String sql = "UPDATE proveedores SET nombre=?, direccion=?, telefono=?, correo=?, empresa=? WHERE id=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setString(2, p.getDireccion());
            pstmt.setString(3, p.getTelefono());
            pstmt.setString(4, p.getCorreo());
            pstmt.setString(5, p.getEmpresa());
            pstmt.setString(6, p.getIdProveedor());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar proveedor: " + e.getMessage());
        }
    }

    private void eliminarDeBD(String idProveedor) {
        String sql = "DELETE FROM proveedores WHERE id=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, idProveedor);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar proveedor: " + e.getMessage());
        }
    }

    private void cargarDesdeBD() {
        String sql = "SELECT * FROM proveedores";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Proveedor p = new Proveedor(
                        rs.getString("id"),
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("empresa")
                );
                listaProveedores.add(p);
                modelo.addRow(new Object[]{
                        p.getIdProveedor(), p.getNombre(), p.getDireccion(),
                        p.getTelefono(), p.getCorreo(), p.getEmpresa()
                });
            }
        } catch (Exception e) {
            System.out.println("Error al cargar proveedores: " + e.getMessage());
        }
    }

    class PanelConFondo extends JPanel {
        private Image fondo;

        public PanelConFondo(String ruta) {
            this.fondo = new ImageIcon(this.getClass().getResource(ruta)).getImage();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(this.fondo, 0, 0, this.getWidth(), this.getHeight(), this);
        }
    }
}
