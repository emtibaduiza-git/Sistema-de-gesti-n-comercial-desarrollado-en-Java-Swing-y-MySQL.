package ComputoSAS;

import Dao.ProveedorDAO;
import Estilo.DiseñoEstilo;
import Modelo.Proveedor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class VentanaProveedores extends JFrame {
    private final Connection conexion;
    private final ProveedorDAO proveedorDAO;
    private final JFrame ventanaPrincipal;

    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField tfId, tfNombre, tfDireccion, tfTelefono, tfCorreo, tfEmpresa;

    public VentanaProveedores(Connection conexion, VentanaPrincipal ventanaPrincipal) {
        this.conexion = conexion;
        this.proveedorDAO = new ProveedorDAO(conexion);
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("Gestión de Proveedores - Computo.SAS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fondo = DiseñoEstilo.establecerFondoYLlogo(this, "/imagenes/fondo.jpg", "/imagenes/logo.png");
        fondo.setLayout(new BorderLayout());

        fondo.add(crearEncabezado(), BorderLayout.NORTH);
        fondo.add(crearTabla(), BorderLayout.CENTER);
        fondo.add(crearFormularioYBotones(), BorderLayout.SOUTH);

        setContentPane(fondo);
        cargarProveedores();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 40, 0, 0));

        JLabel lblLogo = DiseñoEstilo.crearLogo("/imagenes/logo.png", 80, 40);
        JLabel lblTitulo = new JLabel("Proveedores");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitulo.setForeground(DiseñoEstilo.COLOR_TEXTO);

        panel.add(lblLogo);
        panel.add(lblTitulo);

        return panel;
    }

    private JScrollPane crearTabla() {
        modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Dirección", "Teléfono", "Correo", "Empresa"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(e -> cargarSeleccion());
        DiseñoEstilo.aplicarEstiloTabla(tabla);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(800, 400));
        return scroll;
    }

    private JPanel crearFormularioYBotones() {
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        // Formulario horizontal
        JPanel panelFormulario = new JPanel(new GridLayout(2, 6, 10, 5));
        panelFormulario.setOpaque(false);
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Proveedor"));

        tfId = new JTextField();
        tfNombre = new JTextField();
        tfDireccion = new JTextField();
        tfTelefono = new JTextField();
        tfCorreo = new JTextField();
        tfEmpresa = new JTextField();

        panelFormulario.add(new JLabel("ID:"));
        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(new JLabel("Dirección:"));
        panelFormulario.add(new JLabel("Teléfono:"));
        panelFormulario.add(new JLabel("Correo:"));
        panelFormulario.add(new JLabel("Empresa:"));

        panelFormulario.add(tfId);
        panelFormulario.add(tfNombre);
        panelFormulario.add(tfDireccion);
        panelFormulario.add(tfTelefono);
        panelFormulario.add(tfCorreo);
        panelFormulario.add(tfEmpresa);

        // Botones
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

        btnAgregar.addActionListener(e -> agregar());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnVolver.addActionListener(e -> {
            dispose();
            ventanaPrincipal.setVisible(true);
        });

        panelInferior.add(panelFormulario, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        return panelInferior;
    }

    private void cargarProveedores() {
        modelo.setRowCount(0);
        List<Proveedor> lista = proveedorDAO.obtenerTodos();
        for (Proveedor p : lista) {
            modelo.addRow(new String[]{
                    p.getIdProveedor(), p.getNombre(), p.getDireccion(),
                    p.getTelefono(), p.getCorreo(), p.getEmpresa()
            });
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            tfId.setText((String) modelo.getValueAt(fila, 0));
            tfNombre.setText((String) modelo.getValueAt(fila, 1));
            tfDireccion.setText((String) modelo.getValueAt(fila, 2));
            tfTelefono.setText((String) modelo.getValueAt(fila, 3));
            tfCorreo.setText((String) modelo.getValueAt(fila, 4));
            tfEmpresa.setText((String) modelo.getValueAt(fila, 5));
        }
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

    private Proveedor leerFormulario() {
        return new Proveedor(
                tfId.getText().trim(),
                tfNombre.getText().trim(),
                tfDireccion.getText().trim(),
                tfTelefono.getText().trim(),
                tfCorreo.getText().trim(),
                tfEmpresa.getText().trim()
        );
    }

    private void agregar() {
        Proveedor p = leerFormulario();
        if (proveedorDAO.insertar(p)) {
            modelo.addRow(new String[]{
                    p.getIdProveedor(), p.getNombre(), p.getDireccion(),
                    p.getTelefono(), p.getCorreo(), p.getEmpresa()
            });
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al agregar proveedor. Verifica que el ID no exista.");
        }
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor.");
            return;
        }
        Proveedor p = leerFormulario();
        if (proveedorDAO.actualizar(p)) {
            modelo.setValueAt(p.getIdProveedor(), fila, 0);
            modelo.setValueAt(p.getNombre(), fila, 1);
            modelo.setValueAt(p.getDireccion(), fila, 2);
            modelo.setValueAt(p.getTelefono(), fila, 3);
            modelo.setValueAt(p.getCorreo(), fila, 4);
            modelo.setValueAt(p.getEmpresa(), fila, 5);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar proveedor.");
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor.");
            return;
        }
        String id = (String) modelo.getValueAt(fila, 0);
        if (proveedorDAO.eliminar(id)) {
            modelo.removeRow(fila);
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al eliminar proveedor.");
        }
    }
}
