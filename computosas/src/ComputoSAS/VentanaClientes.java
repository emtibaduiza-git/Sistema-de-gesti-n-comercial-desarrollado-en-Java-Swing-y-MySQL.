package ComputoSAS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaClientes extends JFrame {
    private Connection conexion;
    private JFrame ventanaPrincipal;
    private JTable tabla;
    private DefaultTableModel modelo;
    private List<Cliente> listaClientes = new ArrayList<>();

    private JTextField tfNombre, tfId, tfDireccion, tfCorreo, tfTelefono;
    private JComboBox<String> cbTipo;

    public VentanaClientes(Connection conexion, JFrame ventanaPrincipal) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("Gestión de Clientes");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Fondo con imagen
        PanelConFondo fondo = new PanelConFondo("/imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout());
        setContentPane(fondo);

        // Logo
        ImageIcon logoOriginal = new ImageIcon(getClass().getResource("/imagenes/logo.png"));
        Image logoEscalado = logoOriginal.getImage().getScaledInstance(350, 150, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(logoEscalado));
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        fondo.add(lblLogo, BorderLayout.NORTH);

        // Panel central con tabla y formulario
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setOpaque(false);

        modelo = new DefaultTableModel(new String[]{"Nombre", "ID", "Tipo", "Dirección", "Correo", "Teléfono"}, 0);
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(700, 400));
        panelCentral.add(scroll, BorderLayout.CENTER);

        // Formulario
        JPanel panelFormulario = new JPanel(new GridLayout(7, 2, 10, 10));
        panelFormulario.setBackground(new Color(255, 255, 255, 230));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));

        tfNombre = new JTextField();
        tfId = new JTextField();
        cbTipo = new JComboBox<>(new String[]{"Persona Natural", "Persona Juridica"});
        tfDireccion = new JTextField();
        tfCorreo = new JTextField();
        tfTelefono = new JTextField();

        panelFormulario.add(new JLabel("Nombre:")); panelFormulario.add(tfNombre);
        panelFormulario.add(new JLabel("Identificación:")); panelFormulario.add(tfId);
        panelFormulario.add(new JLabel("Tipo de Cliente:")); panelFormulario.add(cbTipo);
        panelFormulario.add(new JLabel("Dirección:")); panelFormulario.add(tfDireccion);
        panelFormulario.add(new JLabel("Correo:")); panelFormulario.add(tfCorreo);
        panelFormulario.add(new JLabel("Teléfono:")); panelFormulario.add(tfTelefono);

        panelCentral.add(panelFormulario, BorderLayout.EAST);
        fondo.add(panelCentral, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        panelBotones.setOpaque(false);
        Dimension tamañoBoton = new Dimension(140, 40);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnVolver = new JButton("Volver");

        for (JButton btn : new JButton[]{btnAgregar, btnEditar, btnEliminar, btnVolver}) {
            btn.setPreferredSize(tamañoBoton);
            panelBotones.add(btn);
        }

        fondo.add(panelBotones, BorderLayout.SOUTH);

        // Acciones
        btnAgregar.addActionListener(e -> agregarCliente());
        btnEditar.addActionListener(e -> editarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnVolver.addActionListener(e -> {
            this.dispose();
            ventanaPrincipal.setVisible(true);
        });

        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDatosSeleccionados());
        cargarClientesDesdeBD();
    }

    private void agregarCliente() {
        Cliente c = new Cliente(tfNombre.getText(), tfDireccion.getText(), tfCorreo.getText(), cbTipo.getSelectedItem().toString(), tfId.getText(), tfTelefono.getText());
        listaClientes.add(c);
        modelo.addRow(new String[]{c.getNombreCliente(), c.getIdCliente(), c.getTipoCliente(), c.getDireccion(), c.getCorreo(), c.getTelefono()});
        guardarEnBD(c);
        limpiarCampos();
    }

    private void editarCliente() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Cliente c = listaClientes.get(fila);
            c.setNombreCliente(tfNombre.getText());
            c.setIdCliente(tfId.getText());
            c.setTipoCliente(cbTipo.getSelectedItem().toString());
            c.setDireccion(tfDireccion.getText());
            c.setCorreo(tfCorreo.getText());
            c.setTelefono(tfTelefono.getText());

            modelo.setValueAt(c.getNombreCliente(), fila, 0);
            modelo.setValueAt(c.getIdCliente(), fila, 1);
            modelo.setValueAt(c.getTipoCliente(), fila, 2);
            modelo.setValueAt(c.getDireccion(), fila, 3);
            modelo.setValueAt(c.getCorreo(), fila, 4);
            modelo.setValueAt(c.getTelefono(), fila, 5);

            actualizarEnBD(c);
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Cliente editado correctamente.");
        }
    }

    private void eliminarCliente() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Cliente c = listaClientes.get(fila);
            eliminarDeBD(c.getIdCliente());
            listaClientes.remove(fila);
            modelo.removeRow(fila);
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente.");
        }
    }

    private void mostrarDatosSeleccionados() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Cliente c = listaClientes.get(fila);
            tfNombre.setText(c.getNombreCliente());
            tfId.setText(c.getIdCliente());
            cbTipo.setSelectedItem(c.getTipoCliente());
            tfDireccion.setText(c.getDireccion());
            tfCorreo.setText(c.getCorreo());
            tfTelefono.setText(c.getTelefono());
        }
    }

    private void limpiarCampos() {
        tfNombre.setText("");
        tfId.setText("");
        cbTipo.setSelectedIndex(0);
        tfDireccion.setText("");
        tfCorreo.setText("");
        tfTelefono.setText("");
        tabla.clearSelection();
    }

    private void guardarEnBD(Cliente c) {
        String sql = "INSERT INTO clientes(nombre, identificacion, tipo, direccion, correo, telefono) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, c.getNombreCliente());
            pstmt.setString(2, c.getIdCliente());
            pstmt.setString(3, c.getTipoCliente());
            pstmt.setString(4, c.getDireccion());
            pstmt.setString(5, c.getCorreo());
            pstmt.setString(6, c.getTelefono());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al guardar cliente en MySQL: " + e.getMessage());
        }
    }

    private void actualizarEnBD(Cliente c) {
        String sql = "UPDATE clientes SET nombre=?, tipo=?, direccion=?, correo=?, telefono=? WHERE identificacion=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, c.getNombreCliente());
            pstmt.setString(2, c.getTipoCliente());
            pstmt.setString(3, c.getDireccion());
            pstmt.setString(4, c.getCorreo());
            pstmt.setString(5, c.getTelefono());
            pstmt.setString(6, c.getIdCliente());
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar cliente en MySQL: " + e.getMessage());
        }
    }

    private void eliminarDeBD(String idCliente) {
        String sql = "DELETE FROM clientes WHERE identificacion=?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, idCliente);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar cliente en MySQL: " + e.getMessage());
        }
    }

    private void cargarClientesDesdeBD() {
        String sql = "SELECT * FROM clientes";
        try (Statement stmt = conexion.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("correo"),
                        rs.getString("tipo"),
                        rs.getString("identificacion"),
                        rs.getString("telefono")
                );
                listaClientes.add(c);
                modelo.addRow(new String[]{
                        c.getNombreCliente(), c.getIdCliente(), c.getTipoCliente(),
                        c.getDireccion(), c.getCorreo(), c.getTelefono()
                });
            }
        } catch (Exception e) {
            System.out.println("Error al cargar clientes desde MySQL: " + e.getMessage());
        }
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
}
