package mvcsalaespera;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;

// Colores, letra y dibujos comunes de la sala (segun el storyboard).
final class Estilo {

    // Mismos colores que las pantallas de Jugar
    static final Color FONDO = new Color(0xFDEAE6);
    static final Color TITULO = new Color(0x8B2A1A);
    static final Color NARANJA_OPCION = new Color(0xF5A31A);
    static final Color CAFE_PUNTAJES = new Color(0xA67C62);
    static final Color CAFE_NOMBRE = new Color(0x7B3F2E);
    static final Color ROJO_SALIR = new Color(0xC8101E);
    static final Color VERDE = new Color(0x2DC653);
    static final Color FONDO_AVATAR = new Color(0x9FD3E6);

    private static final String FUENTE = "Comic Sans MS";
    private static final Map<String, BufferedImage> imagenes = new HashMap<>();

    private Estilo() {
    }

    static Font fuente(int tamano) {
        return new Font(FUENTE, Font.BOLD, tamano);
    }

    static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g2;
    }

    // Boton como el de Jugar, desactivado se ve deslavado.
    static JButton boton(String texto, Color fondo, Color letra, int tamano) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suavizar(g);
                g2.setColor(isEnabled() ? fondo : mezclar(fondo, FONDO));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        boton.setFont(fuente(tamano));
        boton.setForeground(letra);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(2, 14, 2, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static Color mezclar(Color a, Color b) {
        return new Color((a.getRed() + b.getRed()) / 2, (a.getGreen() + b.getGreen()) / 2, (a.getBlue() + b.getBlue()) / 2);
    }

    // Avatar circular, sin imagen pone la inicial.
    static void pintarAvatar(Graphics2D g, String ruta, String nombre, int x, int y, int d) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(FONDO_AVATAR);
        g2.fillOval(x, y, d, d);
        BufferedImage imagen = ruta == null ? null : cargarImagen(g2, ruta, d);
        if (imagen != null) {
            g2.setClip(new Ellipse2D.Float(x, y, d, d));
            g2.drawImage(imagen, x, y, d, d, null);
        } else if (nombre != null && !nombre.isEmpty()) {
            g2.setColor(Color.WHITE);
            g2.setFont(fuente(d / 2));
            FontMetrics fm = g2.getFontMetrics();
            String inicial = nombre.substring(0, 1).toUpperCase();
            g2.drawString(inicial, x + (d - fm.stringWidth(inicial)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }

    static void texto(Graphics2D g, String texto, Font fuente, Color color, int x, int yCentro) {
        g.setFont(fuente);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, x, yCentro - fm.getHeight() / 2 + fm.getAscent());
    }

    static void textoCentrado(Graphics2D g, String texto, Font fuente, Color color, int ancho, int yCentro) {
        g.setFont(fuente);
        int x = (ancho - g.getFontMetrics().stringWidth(texto)) / 2;
        texto(g, texto, fuente, color, x, yCentro);
    }

    // Escala una sola vez por tamano real en pixeles
    private static BufferedImage cargarImagen(Graphics2D g, String ruta, int d) {
        int p = (int) Math.ceil(d * g.getTransform().getScaleX());
        String llave = ruta + "@" + p;
        if (!imagenes.containsKey(llave)) {
            BufferedImage original = leer(ruta);
            imagenes.put(llave, original == null ? null : reducir(original, p));
        }
        return imagenes.get(llave);
    }

    private static BufferedImage leer(String ruta) {
        URL url = Estilo.class.getResource(ruta);
        if (url == null) {
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            return null;
        }
    }

    // Reduce por mitades para que no se vea escalonado
    private static BufferedImage reducir(BufferedImage imagen, int lado) {
        BufferedImage actual = imagen;
        int w = imagen.getWidth();
        int h = imagen.getHeight();
        do {
            w = Math.max(lado, w / 2);
            h = Math.max(lado, h / 2);
            BufferedImage paso = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = paso.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(actual, 0, 0, w, h, null);
            g2.dispose();
            actual = paso;
        } while (w != lado || h != lado);
        return actual;
    }
}
