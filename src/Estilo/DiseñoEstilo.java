package Estilo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DiseñoEstilo {

    // ==== COLORES GLOBALES ====
    public static final Color COLOR_PRINCIPAL = new Color(30, 144, 255);     // Azul Dodger
    public static final Color COLOR_FONDO_CLARO = new Color(240, 248, 255);  // Azul muy claro
    public static final Color COLOR_TEXTO = Color.DARK_GRAY;
    public static final Color COLOR_TEXTO_BLANCO = Color.WHITE;

    // ==== FUENTES GLOBALES ====
    public static final Font FUENTE_GENERAL = new Font("Arial", Font.PLAIN, 14);
    public static final Font FUENTE_TITULO = new Font("Arial", Font.BOLD, 18);
    public static final Font FUENTE_BOTON = new Font("Arial", Font.BOLD, 14);

    // ==== TAMAÑOS BASE ====
    public static final Dimension TAM_BOTON = new Dimension(160, 40);

    // ==== ESTILO GLOBAL APLICADO POR UIManager ====
    public static void aplicarFuenteGlobal() {
        UIManager.put("Label.font", FUENTE_GENERAL);
        UIManager.put("Button.font", FUENTE_GENERAL);
        UIManager.put("TextField.font", FUENTE_GENERAL);
        UIManager.put("TextArea.font", FUENTE_GENERAL);
        UIManager.put("CheckBox.font", FUENTE_GENERAL);
        UIManager.put("RadioButton.font", FUENTE_GENERAL);
        UIManager.put("ComboBox.font", FUENTE_GENERAL);
        UIManager.put("Table.font", FUENTE_GENERAL);
        UIManager.put("TableHeader.font", FUENTE_TITULO);
        UIManager.put("TabbedPane.font", FUENTE_GENERAL);
        UIManager.put("List.font", FUENTE_GENERAL);
        UIManager.put("Menu.font", FUENTE_GENERAL);
        UIManager.put("MenuItem.font", FUENTE_GENERAL);
        UIManager.put("TitledBorder.font", FUENTE_GENERAL);
    }

    // ==== FONDOS ====
    public static JPanel establecerFondoYLlogo(JFrame ventana, String rutaFondo, String rutaLogo) {
        JPanel fondo = new PanelConFondo(rutaFondo);
        fondo.setLayout(new BorderLayout());

        if (rutaLogo != null && !rutaLogo.isBlank()) {
            JLabel lblLogo = crearLogo(rutaLogo, 120, 120); // Tamaño tipo ícono
            JPanel panelLogo = new JPanel();
            panelLogo.setOpaque(false);
            panelLogo.add(lblLogo);
            fondo.add(panelLogo, BorderLayout.NORTH);
        }

        ventana.setContentPane(fondo);
        return fondo;
    }


    public static JPanel crearPanelConFondo(String rutaImagen) {
        return new PanelConFondo(rutaImagen);
    }

    // ==== LOGO ====
    public static JLabel crearLogo(String rutaLogo, int ancho, int alto) {
        if (rutaLogo == null || rutaLogo.isBlank()) {
            return new JLabel(); // Logo vacío si no se pasa una ruta válida
        }

        java.net.URL recurso = DiseñoEstilo.class.getResource(rutaLogo);
        if (recurso == null) {
            System.err.println("No se encontró la imagen del logo: " + rutaLogo);
            return new JLabel();
        }

        ImageIcon iconoOriginal = new ImageIcon(recurso);
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        JLabel lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        return lblLogo;
    }


    // ==== BOTÓN VOLVER ====
    public static JPanel crearBotonVolver(JFrame ventanaActual, JFrame ventanaAnterior) {
        JButton btnVolver = new JButton("Volver al Menú");
        aplicarEstiloBoton(btnVolver);

        btnVolver.addActionListener(e -> {
            ventanaActual.dispose();
            ventanaAnterior.setVisible(true);
        });

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setOpaque(false);
        panel.add(btnVolver);
        return panel;
    }

    // ==== ESTILOS INDIVIDUALES ====
    public static void aplicarEstiloBoton(JButton boton) {
        boton.setFont(FUENTE_BOTON);
        boton.setBackground(COLOR_PRINCIPAL);
        boton.setForeground(COLOR_TEXTO_BLANCO);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(TAM_BOTON);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(10, 20, 10, 20));
    }

    public static void aplicarEstiloLabel(JLabel label) {
        label.setFont(FUENTE_GENERAL);
        label.setForeground(COLOR_TEXTO);
    }

    public static void aplicarEstiloTitulo(JLabel label) {
        label.setFont(FUENTE_TITULO);
        label.setForeground(COLOR_TEXTO);
    }

    public static void aplicarEstiloCampoTexto(JTextField campo) {
        campo.setFont(FUENTE_GENERAL);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    }

    public static void aplicarEstiloTabla(JTable tabla) {
        tabla.setFont(FUENTE_GENERAL);
        tabla.getTableHeader().setFont(FUENTE_TITULO);
        tabla.setRowHeight(24);
        tabla.setGridColor(Color.LIGHT_GRAY);
        tabla.setShowGrid(true);
    }

    // ==== APLICACIÓN RECURSIVA A UN PANEL ====
    public static void aplicarEstiloRecursivo(Component comp) {
        if (comp instanceof JLabel) aplicarEstiloLabel((JLabel) comp);
        else if (comp instanceof JButton) aplicarEstiloBoton((JButton) comp);
        else if (comp instanceof JTextField) aplicarEstiloCampoTexto((JTextField) comp);
        else if (comp instanceof JTable) aplicarEstiloTabla((JTable) comp);

        if (comp instanceof Container) {
            for (Component hijo : ((Container) comp).getComponents()) {
                aplicarEstiloRecursivo(hijo);
            }
        }
    }

    // ==== PANEL CON IMAGEN DE FONDO ====
    static class PanelConFondo extends JPanel {
        private final Image fondo;

        public PanelConFondo(String ruta) {
            this.fondo = new ImageIcon(getClass().getResource(ruta)).getImage();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}


