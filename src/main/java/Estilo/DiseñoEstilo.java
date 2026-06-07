package Estilo;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class DiseñoEstilo {

    // ==== COLORES GLOBALES ====
    public static final Color COLOR_PRINCIPAL = new Color(30, 144, 255);
    public static final Color COLOR_FONDO_CLARO = new Color(240, 248, 255);
    public static final Color COLOR_TEXTO = Color.DARK_GRAY;
    public static final Color COLOR_TEXTO_BLANCO = Color.WHITE;

    // ==== FUENTES ====
    public static final Font FUENTE_GENERAL = new Font("Arial", Font.PLAIN, 14);
    public static final Font FUENTE_TITULO = new Font("Arial", Font.BOLD, 18);
    public static final Font FUENTE_BOTON = new Font("Arial", Font.BOLD, 14);

    // ==== TAMAÑOS ====
    public static final Dimension TAM_BOTON = new Dimension(160, 40);

    // =========================
    // ESTILO GLOBAL
    // =========================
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
    }

    // =========================
    // CARGA SEGURA DE IMÁGENES
    // =========================
    public static ImageIcon cargarIconoSeguro(String ruta) {
        URL url = DiseñoEstilo.class.getResource(ruta);

        if (url == null) {
            System.out.println("⚠ Imagen no encontrada: " + ruta);
            return null;
        }

        return new ImageIcon(url);
    }

    // =========================
    // FONDO + LOGO
    // =========================
    public static JPanel establecerFondoYLlogo(JFrame ventana, String rutaFondo, String rutaLogo) {

        ImageIcon fondoIcon = cargarIconoSeguro(rutaFondo);

        JPanel fondo;

        if (fondoIcon == null) {
            // fallback si no hay imagen
            fondo = new JPanel();
            fondo.setBackground(Color.DARK_GRAY);
        } else {
            fondo = new PanelConFondo(fondoIcon.getImage());
        }

        fondo.setLayout(new BorderLayout());

        // LOGO
        if (rutaLogo != null && !rutaLogo.isBlank()) {
            ImageIcon logoIcon = cargarIconoSeguro(rutaLogo);

            if (logoIcon != null) {
                JLabel lblLogo = new JLabel(logoIcon);

                JPanel panelLogo = new JPanel();
                panelLogo.setOpaque(false);
                panelLogo.add(lblLogo);

                fondo.add(panelLogo, BorderLayout.NORTH);
            } else {
                System.out.println("⚠ Logo no encontrado: " + rutaLogo);
            }
        }

        ventana.setContentPane(fondo);
        return fondo;
    }

    // =========================
    // PANEL CON FONDO SEGURO
    // =========================
    static class PanelConFondo extends JPanel {

        private Image imagen;

        public PanelConFondo(Image imagen) {
            this.imagen = imagen;
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (imagen != null) {
                g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    // =========================
// ESTILO DE TÍTULOS
// =========================
    public static void aplicarEstiloTitulo(JLabel label) {
        label.setFont(FUENTE_TITULO);
        label.setForeground(COLOR_TEXTO);
    }

    // =========================
// ESTILO DE LABELS
// =========================
    public static void aplicarEstiloLabel(JLabel label) {
        label.setFont(FUENTE_GENERAL);
        label.setForeground(COLOR_TEXTO);
    }

    // =========================
// ESTILO DE BOTONES
// =========================
    public static void aplicarEstiloBoton(JButton boton) {
        boton.setFont(FUENTE_BOTON);
        boton.setBackground(COLOR_PRINCIPAL);
        boton.setForeground(COLOR_TEXTO_BLANCO);
        boton.setFocusPainted(false);
        boton.setPreferredSize(TAM_BOTON);
    }

    // =========================
// ESTILO RECURSIVO
// =========================
    public static void aplicarEstiloRecursivo(Component componente) {

        if (componente instanceof JLabel lbl) {
            aplicarEstiloLabel(lbl);
        }

        if (componente instanceof JButton btn) {
            aplicarEstiloBoton(btn);
        }

        if (componente instanceof Container contenedor) {
            for (Component hijo : contenedor.getComponents()) {
                aplicarEstiloRecursivo(hijo);
            }
        }
    }

    // =========================
// CREAR LOGO
// =========================
    public static JLabel crearLogo(String ruta, int ancho, int alto) {

        ImageIcon icono = cargarIconoSeguro(ruta);

        if (icono == null) {
            return new JLabel("LOGO");
        }

        Image imagenEscalada = icono.getImage().getScaledInstance(
                ancho,
                alto,
                Image.SCALE_SMOOTH
        );

        return new JLabel(new ImageIcon(imagenEscalada));
    }
    // =========================
// ESTILO DE TABLAS
// =========================
    public static void aplicarEstiloTabla(JTable tabla) {

        tabla.setFont(FUENTE_GENERAL);
        tabla.setRowHeight(25);

        tabla.getTableHeader().setFont(FUENTE_TITULO);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.setGridColor(Color.LIGHT_GRAY);

        tabla.setFillsViewportHeight(true);
    }
}
