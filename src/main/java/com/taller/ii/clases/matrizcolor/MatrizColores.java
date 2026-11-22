package com.taller.ii.clases.matrizcolor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;


public final class MatrizColores {

    private MatrizColores() {
        // Clase de utilidades.
    }


    public static BufferedImage aplicarMatriz(
            BufferedImage imagen,
            float[][] matriz
    ) {
        validarParametros(imagen, matriz);

        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        BufferedImage resultado = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_ARGB
        );

        boolean transformaAlpha = matriz.length == 4;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {

                int pixel = imagen.getRGB(x, y);

                int alfa = (pixel >>> 24) & 0xFF;
                int rojo = (pixel >>> 16) & 0xFF;
                int verde = (pixel >>> 8) & 0xFF;
                int azul = pixel & 0xFF;

                int rojoFinal = transformarCanal(
                        matriz[0], rojo, verde, azul, alfa, transformaAlpha
                );

                int verdeFinal = transformarCanal(
                        matriz[1], rojo, verde, azul, alfa, transformaAlpha
                );

                int azulFinal = transformarCanal(
                        matriz[2], rojo, verde, azul, alfa, transformaAlpha
                );

                int alfaFinal = transformaAlpha
                        ? transformarCanal(
                        matriz[3], rojo, verde, azul, alfa, true
                )
                        : alfa;

                int pixelFinal = (alfaFinal << 24)
                        | (rojoFinal << 16)
                        | (verdeFinal << 8)
                        | azulFinal;

                resultado.setRGB(x, y, pixelFinal);
            }
        }

        return resultado;
    }


    private static int transformarCanal(
            float[] fila,
            int rojo,
            int verde,
            int azul,
            int alfa,
            boolean incluyeAlpha
    ) {
        float valor = rojo * fila[0]
                + verde * fila[1]
                + azul * fila[2];

        if (incluyeAlpha) {
            valor += alfa * fila[3] + fila[4];
        } else {
            valor += fila[3];
        }

        int valorRedondeado = Math.round(valor);
        return Math.max(0, Math.min(255, valorRedondeado));
    }

    private static void validarParametros(
            BufferedImage imagen,
            float[][] matriz
    ) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen de entrada no puede ser null.");
        }

        if (matriz == null || (matriz.length != 3 && matriz.length != 4)) {
            throw new IllegalArgumentException(
                    "La matriz debe tener 3 filas (RGB) o 4 filas (RGBA)."
            );
        }

        int columnasEsperadas = matriz.length == 3 ? 4 : 5;

        for (int fila = 0; fila < matriz.length; fila++) {
            if (matriz[fila] == null
                    || matriz[fila].length != columnasEsperadas) {
                throw new IllegalArgumentException(
                        "La matriz debe tener dimensiones "
                                + (matriz.length == 3 ? "3x4" : "4x5")
                                + ". Error en la fila " + fila + "."
                );
            }
        }
    }

    /**
     * Ejecución independiente para probar una matriz sin abrir la GUI.
     */
    public static void main(String[] args) {
        try {
            File original = new File("src/main/resources/img/m4.jpg");
            File destino = new File("src/main/resources/img/m4MatrizColores.png");

            BufferedImage imagen = ImageIO.read(original);
            BufferedImage resultado = aplicarMatriz(
                    imagen,
                    Matrices.grisSumativoAlpha
            );

            ImageIO.write(resultado, "png", destino);
            System.out.println("Imagen generada correctamente: " + destino.getPath());

        } catch (Exception e) {
            throw new RuntimeException("No se pudo aplicar la matriz de color.", e);
        }
    }
}
