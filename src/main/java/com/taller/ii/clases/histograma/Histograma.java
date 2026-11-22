package com.taller.ii.clases;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.util.Arrays;

/**
 * Calcula y dibuja histogramas RGB de una imagen.
 *
 * Ofrece dos representaciones:
 *  - Histograma normal: tres curvas superpuestas (rojo, verde y azul).
 *  - Histograma de barras: tres barras agrupadas por cada intensidad.
 *
 * El histograma considera las intensidades RGB (0 a 255). El canal alfa
 * no interviene en el conteo.
 */
public final class Histograma {

    private static final int ANCHO_GRAFICO = 1024;
    private static final int ALTO_GRAFICO = 560;

    private static final int MARGEN_IZQUIERDO = 70;
    private static final int MARGEN_DERECHO = 25;
    private static final int MARGEN_SUPERIOR = 65;
    private static final int MARGEN_INFERIOR = 55;

    private static final Color ROJO = new Color(220, 35, 45);
    private static final Color VERDE = new Color(0, 145, 70);
    private static final Color AZUL = new Color(35, 90, 220);
    private static final Color COLOR_REJILLA = new Color(220, 225, 232);
    private static final Color COLOR_EJES = new Color(65, 75, 90);

    private Histograma() {
        // Clase de utilidades: no requiere instancias.
    }

    /**
     * Genera un histograma RGB de líneas o de barras.
     *
     * @param imagen imagen cuyos canales RGB serán analizados
     * @param barras true para barras agrupadas; false para líneas
     * @return imagen con el gráfico generado
     */
    public static BufferedImage generarHistograma(
            BufferedImage imagen,
            boolean barras
    ) {
        validarImagen(imagen);

        int[][] frecuencias = calcularFrecuencias(imagen);
        int maximo = obtenerFrecuenciaMaxima(frecuencias);

        if (barras) {
            return crearHistogramaBarras(
                    ANCHO_GRAFICO,
                    ALTO_GRAFICO,
                    frecuencias[0],
                    frecuencias[1],
                    frecuencias[2],
                    maximo
            );
        }

        return crearHistogramaRGB(
                ANCHO_GRAFICO,
                ALTO_GRAFICO,
                frecuencias[0],
                frecuencias[1],
                frecuencias[2],
                maximo
        );
    }

    /**
     * Calcula las frecuencias de los canales rojo, verde y azul.
     * El resultado contiene tres arreglos de 256 posiciones.
     */
    public static int[][] calcularFrecuencias(BufferedImage imagen) {
        validarImagen(imagen);

        int[] histoRed = new int[256];
        int[] histoGreen = new int[256];
        int[] histoBlue = new int[256];

        for (int y = 0; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                int pixel = imagen.getRGB(x, y);

                int rojo = (pixel >>> 16) & 0xFF;
                int verde = (pixel >>> 8) & 0xFF;
                int azul = pixel & 0xFF;

                histoRed[rojo]++;
                histoGreen[verde]++;
                histoBlue[azul]++;
            }
        }

        return new int[][]{histoRed, histoGreen, histoBlue};
    }

    // =====================================================
    // HISTOGRAMA NORMAL: CURVAS RGB
    // =====================================================

    public static BufferedImage crearHistogramaRGB(
            int ancho,
            int alto,
            int[] histoRed,
            int[] histoGreen,
            int[] histoBlue,
            int maxInten
    ) {
        validarDatosGrafico(ancho, alto, histoRed, histoGreen, histoBlue, maxInten);

        BufferedImage resultado = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D gr = prepararLienzo(resultado, "Histograma RGB - Líneas");
        AreaGrafico area = crearAreaGrafico(ancho, alto);

        dibujarRejillaYEscalas(gr, area, maxInten);

        gr.setStroke(new BasicStroke(1.7f));
        dibujarCurva(gr, histoRed, area, maxInten, ROJO);
        dibujarCurva(gr, histoGreen, area, maxInten, VERDE);
        dibujarCurva(gr, histoBlue, area, maxInten, AZUL);

        dibujarLeyenda(gr, area, alto);
        gr.dispose();

        return resultado;
    }

    private static void dibujarCurva(
            Graphics2D gr,
            int[] histograma,
            AreaGrafico area,
            int maximo,
            Color color
    ) {
        gr.setColor(color);

        int xAnterior = area.x;
        int yAnterior = obtenerY(histograma[0], maximo, area);

        for (int intensidad = 1; intensidad < 256; intensidad++) {
            int xActual = area.x + Math.round(
                    intensidad * (area.ancho - 1) / 255.0f
            );
            int yActual = obtenerY(histograma[intensidad], maximo, area);

            gr.drawLine(xAnterior, yAnterior, xActual, yActual);

            xAnterior = xActual;
            yAnterior = yActual;
        }
    }

    // =====================================================
    // HISTOGRAMA DE BARRAS RGB
    // =====================================================

    public static BufferedImage crearHistogramaBarras(
            int ancho,
            int alto,
            int[] histoRed,
            int[] histoGreen,
            int[] histoBlue,
            int maxInten
    ) {
        validarDatosGrafico(ancho, alto, histoRed, histoGreen, histoBlue, maxInten);

        BufferedImage resultado = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D gr = prepararLienzo(resultado, "Histograma RGB - Barras");
        AreaGrafico area = crearAreaGrafico(ancho, alto);

        dibujarRejillaYEscalas(gr, area, maxInten);

        float anchoGrupo = (float) area.ancho / 256.0f;
        float anchoBarra = anchoGrupo / 3.0f;

        for (int intensidad = 0; intensidad < 256; intensidad++) {
            int xBase = area.x + Math.round(intensidad * anchoGrupo);

            dibujarBarra(
                    gr,
                    xBase,
                    anchoBarra,
                    histoRed[intensidad],
                    maxInten,
                    area,
                    ROJO
            );

            dibujarBarra(
                    gr,
                    xBase + Math.round(anchoBarra),
                    anchoBarra,
                    histoGreen[intensidad],
                    maxInten,
                    area,
                    VERDE
            );

            dibujarBarra(
                    gr,
                    xBase + Math.round(anchoBarra * 2),
                    anchoBarra,
                    histoBlue[intensidad],
                    maxInten,
                    area,
                    AZUL
            );
        }

        dibujarLeyenda(gr, area, alto);
        gr.dispose();

        return resultado;
    }

    private static void dibujarBarra(
            Graphics2D gr,
            int x,
            float ancho,
            int frecuencia,
            int maximo,
            AreaGrafico area,
            Color color
    ) {
        int altura = Math.round(
                frecuencia * (area.alto / (float) maximo)
        );

        if (altura <= 0) {
            return;
        }

        int anchoPixel = Math.max(1, Math.round(ancho));
        int y = area.y + area.alto - altura;

        gr.setColor(color);
        gr.fillRect(x, y, anchoPixel, altura);
    }

    // =====================================================
    // ELEMENTOS COMUNES DEL GRÁFICO
    // =====================================================

    private static Graphics2D prepararLienzo(
            BufferedImage imagen,
            String titulo
    ) {
        Graphics2D gr = imagen.createGraphics();

        gr.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        gr.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        gr.setColor(Color.WHITE);
        gr.fillRect(0, 0, imagen.getWidth(), imagen.getHeight());

        gr.setColor(new Color(30, 41, 59));
        gr.setFont(new Font("SansSerif", Font.BOLD, 19));
        gr.drawString(titulo, MARGEN_IZQUIERDO, 32);

        return gr;
    }

    private static AreaGrafico crearAreaGrafico(int ancho, int alto) {
        int x = MARGEN_IZQUIERDO;
        int y = MARGEN_SUPERIOR;
        int anchoArea = ancho - MARGEN_IZQUIERDO - MARGEN_DERECHO;
        int altoArea = alto - MARGEN_SUPERIOR - MARGEN_INFERIOR;

        return new AreaGrafico(x, y, anchoArea, altoArea);
    }

    private static void dibujarRejillaYEscalas(
            Graphics2D gr,
            AreaGrafico area,
            int maximo
    ) {
        gr.setFont(new Font("SansSerif", Font.PLAIN, 11));
        NumberFormat formato = NumberFormat.getIntegerInstance();

        // Líneas horizontales y etiquetas de frecuencia.
        for (int nivel = 0; nivel <= 4; nivel++) {
            int y = area.y + area.alto - Math.round(
                    nivel * area.alto / 4.0f
            );
            int valor = Math.round(nivel * maximo / 4.0f);

            gr.setColor(COLOR_REJILLA);
            gr.drawLine(area.x, y, area.x + area.ancho, y);

            gr.setColor(new Color(75, 85, 99));
            String etiqueta = formato.format(valor);
            int anchoTexto = gr.getFontMetrics().stringWidth(etiqueta);
            gr.drawString(etiqueta, area.x - anchoTexto - 9, y + 4);
        }

        // Ejes.
        gr.setColor(COLOR_EJES);
        gr.setStroke(new BasicStroke(1.2f));
        gr.drawLine(area.x, area.y, area.x, area.y + area.alto);
        gr.drawLine(
                area.x,
                area.y + area.alto,
                area.x + area.ancho,
                area.y + area.alto
        );

        // Intensidades de 0 a 255.
        int[] intensidades = {0, 64, 128, 192, 255};
        for (int intensidad : intensidades) {
            int x = area.x + Math.round(
                    intensidad * (area.ancho - 1) / 255.0f
            );

            gr.setColor(COLOR_EJES);
            gr.drawLine(
                    x,
                    area.y + area.alto,
                    x,
                    area.y + area.alto + 5
            );

            String etiqueta = String.valueOf(intensidad);
            int anchoTexto = gr.getFontMetrics().stringWidth(etiqueta);
            gr.drawString(
                    etiqueta,
                    x - anchoTexto / 2,
                    area.y + area.alto + 20
            );
        }

        gr.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gr.drawString(
                "Intensidad del color",
                area.x + area.ancho / 2 - 48,
                area.y + area.alto + 42
        );
    }

    private static void dibujarLeyenda(
            Graphics2D gr,
            AreaGrafico area,
            int alto
    ) {
        // La leyenda va en la franja superior para no superponerse
        // con la etiqueta del eje X.
        int y = 51;
        int x = area.x + area.ancho / 2 - 105;

        gr.setFont(new Font("SansSerif", Font.BOLD, 12));

        gr.setColor(ROJO);
        gr.fillRect(x, y - 9, 12, 12);
        gr.setColor(Color.DARK_GRAY);
        gr.drawString("Rojo", x + 17, y + 1);

        x += 75;
        gr.setColor(VERDE);
        gr.fillRect(x, y - 9, 12, 12);
        gr.setColor(Color.DARK_GRAY);
        gr.drawString("Verde", x + 17, y + 1);

        x += 82;
        gr.setColor(AZUL);
        gr.fillRect(x, y - 9, 12, 12);
        gr.setColor(Color.DARK_GRAY);
        gr.drawString("Azul", x + 17, y + 1);
    }

    private static int obtenerY(
            int frecuencia,
            int maximo,
            AreaGrafico area
    ) {
        int altura = Math.round(
                frecuencia * (area.alto / (float) maximo)
        );
        return area.y + area.alto - altura;
    }

    // =====================================================
    // VALIDACIONES Y UTILIDADES
    // =====================================================

    private static int obtenerFrecuenciaMaxima(int[][] frecuencias) {
        int maximo = 0;

        for (int[] canal : frecuencias) {
            maximo = Math.max(maximo, Arrays.stream(canal).max().orElse(0));
        }

        return Math.max(1, maximo);
    }

    private static void validarImagen(BufferedImage imagen) {
        if (imagen == null) {
            throw new IllegalArgumentException(
                    "La imagen para calcular el histograma no puede ser null."
            );
        }
        if (imagen.getWidth() <= 0 || imagen.getHeight() <= 0) {
            throw new IllegalArgumentException(
                    "La imagen debe tener dimensiones mayores que cero."
            );
        }
    }

    private static void validarDatosGrafico(
            int ancho,
            int alto,
            int[] histoRed,
            int[] histoGreen,
            int[] histoBlue,
            int maxInten
    ) {
        if (ancho < MARGEN_IZQUIERDO + MARGEN_DERECHO + 256
                || alto < MARGEN_SUPERIOR + MARGEN_INFERIOR + 100) {
            throw new IllegalArgumentException(
                    "El gráfico debe tener al menos 381 píxeles de ancho y 220 de alto."
            );
        }

        validarCanal(histoRed, "rojo");
        validarCanal(histoGreen, "verde");
        validarCanal(histoBlue, "azul");

        if (maxInten <= 0) {
            throw new IllegalArgumentException(
                    "La frecuencia máxima debe ser mayor que cero."
            );
        }
    }

    private static void validarCanal(int[] canal, String nombre) {
        if (canal == null || canal.length != 256) {
            throw new IllegalArgumentException(
                    "El histograma del canal " + nombre
                            + " debe contener exactamente 256 frecuencias."
            );
        }
    }

    private static final class AreaGrafico {
        private final int x;
        private final int y;
        private final int ancho;
        private final int alto;

        private AreaGrafico(int x, int y, int ancho, int alto) {
            this.x = x;
            this.y = y;
            this.ancho = ancho;
            this.alto = alto;
        }
    }

    /**
     * Ejecución independiente: genera ambas representaciones en PNG.
     */
    public static void main(String[] args) {
        File original = new File("src/main/resources/img/m4.jpg");
        File destinoLineas = new File(
                "src/main/resources/img/m4HistogramaRGB.png"
        );
        File destinoBarras = new File(
                "src/main/resources/img/m4HistogramaBarras.png"
        );

        try {
            BufferedImage imagen = ImageIO.read(original);
            validarImagen(imagen);

            ImageIO.write(generarHistograma(imagen, false), "png", destinoLineas);
            ImageIO.write(generarHistograma(imagen, true), "png", destinoBarras);

            System.out.println("Histogramas generados correctamente.");
            System.out.println("Líneas: " + destinoLineas.getPath());
            System.out.println("Barras: " + destinoBarras.getPath());

        } catch (Exception e) {
            System.err.println(
                    "Error procesando el histograma: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}
