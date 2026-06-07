package ComputoSAS;

import Dao.ClienteDAO;
import Estilo.DiseñoEstilo;
import Modelo.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class VentanaClientes extends JFrame {
    private final Connection conexion;
    private final ClienteDAO clienteDAO;
    private final JFrame ventanaPrincipal;

    private final JTable tabla;
    private final DefaultTableModel modelo;
    private List<Cliente> listaClientes = new ArrayList<>();

    private final JTextField tfNombre;
    private final JTextField tfId;
    private final JTextField tfDireccion;
    private final JTextField tfCorreo;
    private final JTextField tfTelefono;
    private final JComboBox<String> cbTipo;

    public VentanaClientes(Connection conexion, JFrame ventanaPrincipal) {
        this.conexion = conexion;
        this.ventanaPrincipal = ventanaPrincipal;
        this.clienteDAO = new ClienteDAO(conexion);

        setTitle("Gestión de Clientes");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        DiseñoEstilo.aplicarFuenteGlobal();

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/imagenes/fondo.jpg", "/imagenes/logo.png");
        fondo.setLayout(new BorderLayout());

// Panel superior con logo al lado del título
        JPanel panelSuperior = new JPanel();
        panelSuperior.setOpaque(false);
        panelSuperior.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        JLabel lblLogo = DiseñoEstilo.crearLogo("/imagenes/logo.png", 80, 40);

        JLabel lblTitulo = new JLabel("Clientes");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitulo.setForeground(DiseñoEstilo.COLOR_TEXTO);

        panelSuperior.add(lblLogo);
        panelSuperior.add(lblTitulo);

        fondo.add(panelSuperior, BorderLayout.NORTH);


        // Tabla clientes
        modelo = new DefaultTableModel(new String[]{"Nombre", "ID", "Tipo", "Dirección", "Correo", "Teléfono"}, 0);
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(800, 400));
        fondo.add(scroll, BorderLayout.CENTER);

        // Formulario de cliente
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setOpaque(false);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 40, 30, 40));

        JLabel subtitulo = new JLabel("Datos del Cliente");
        DiseñoEstilo.aplicarEstiloTitulo(subtitulo);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelFormulario.add(subtitulo);
        panelFormulario.add(Box.createVerticalStrut(10));

        JPanel campos = new JPanel(new GridLayout(2, 3, 15, 10));
        campos.setOpaque(false);

        tfNombre = new JTextField();
        tfId = new JTextField();
        cbTipo = new JComboBox<>(new String[]{"Persona Natural", "Persona Juridica"});
        tfDireccion = new JTextField();
        tfCorreo = new JTextField();
        tfTelefono = new JTextField();

        campos.add(crearCampoVertical("Nombre", tfNombre));
        campos.add(crearCampoVertical("Identificación", tfId));
        campos.add(crearCampoVertical("Tipo de Cliente", cbTipo));
        campos.add(crearCampoVertical("Dirección", tfDireccion));
        campos.add(crearCampoVertical("Correo", tfCorreo));
        campos.add(crearCampoVertical("Teléfono", tfTelefono));

        panelFormulario.add(campos);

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
            DiseñoEstilo.aplicarEstiloBoton(btn);
            panelBotones.add(btn);
        }

        panelFormulario.add(Box.createVerticalStrut(15));
        panelFormulario.add(panelBotones);
        fondo.add(panelFormulario, BorderLayout.SOUTH);

        // Acciones
        btnAgregar.addActionListener(e -> agregarCliente());
        btnEditar.addActionListener(e -> editarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDatosSeleccionados());
        cargarClientesDesdeBD();
    }

    private JPanel crearCampoVertical(String etiqueta, JComponent campo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(etiqueta);
        DiseñoEstilo.aplicarEstiloLabel(lbl);
        DiseñoEstilo.aplicarEstiloRecursivo(campo);
        panel.add(lbl);
        panel.add(campo);
        return panel;
    }

    private void agregarCliente() {
        Cliente c = new Cliente(
                tfNombre.getText(),
                tfDireccion.getText(),
                tfCorreo.getText(),
                cbTipo.getSelectedItem().toString(),
                tfId.getText(),
                tfTelefono.getText()
        );

        if (clienteDAO.insertar(c)) {
            listaClientes.add(c);
            modelo.addRow(new String[]{c.getNombreCliente(), c.getIdCliente(), c.getTipoCliente(), c.getDireccion(), c.getCorreo(), c.getTelefono()});
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al agregar cliente.");
        }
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

            if (clienteDAO.actualizar(c)) {
                modelo.setValueAt(c.getNombreCliente(), fila, 0);
                modelo.setValueAt(c.getIdCliente(), fila, 1);
                modelo.setValueAt(c.getTipoCliente(), fila, 2);
                modelo.setValueAt(c.getDireccion(), fila, 3);
                modelo.setValueAt(c.getCorreo(), fila, 4);
                modelo.setValueAt(c.getTelefono(), fila, 5);
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Cliente editado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, "Error al editar cliente.");
            }
        }
    }

    private void eliminarCliente() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Cliente c = listaClientes.get(fila);
            if (clienteDAO.eliminar(c.getIdCliente())) {
                listaClientes.remove(fila);
                modelo.removeRow(fila);
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar cliente.");
            }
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

    private void cargarClientesDesdeBD() {
        listaClientes = clienteDAO.obtenerTodos();
        modelo.setRowCount(0);
        for (Cliente c : listaClientes) {
            modelo.addRow(new String[]{
                    c.getNombreCliente(), c.getIdCliente(), c.getTipoCliente(),
                    c.getDireccion(), c.getCorreo(), c.getTelefono()
            });
        }
    }
}




