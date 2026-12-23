package com.taller.ii.evaluaciones;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class CorreccionPruebaReyes {

    static File original = new File("src/main/resources/img/m4.jpg" );
    static File salida1 = new File("src/main/resources/img/m4_version1.jpg");
    static File salida2 = new File("src/main/resources/img/m4_version2.jpg");
    static File salida3 = new File("src/main/resources/img/m4_version3.jpg");


    static float [][] matrizKernelEnfoque = {
            {-1, -1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1, -1},
            {-1, -1, -1,  49, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1, -1}
    };

    //tiene que ser matriz negativo

    static float [][] matrizNegativo = {
            {-1, 0, 0},
            {0, -1, 0},
            {0, 0, -1}
    };


    public static void main(String[] args) {

        try {

            reduccionBits(original);

            convolucion(matrizKernelEnfoque, salida1);

            matrizColores(matrizNegativo, salida2);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    public static void reduccionBits(File image) throws IOException {

        //realiza reduccion a 6 bits con escalamiento

        BufferedImage bi = ImageIO.read(image);


        int ancho = bi.getWidth();
        int alto = bi.getHeight();

        BufferedImage bi2  = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < ancho; x++){
            for (int y = 0; y < alto ; y++){

                int pixel = bi.getRGB(x, y);

                Color color = new Color(pixel);

                int r = color.getRed();
                int g = color.getGreen();
                int b = color.getBlue();

                int r2 = r>>2;
                int g2 = g>>2;
                int b2 = b>>2;

                int rFinal = (int) Math.round(r2 * 255.0 / 63);
                int gFinal = (int) Math.round(g2 * 255.0 / 63);
                int bFinal = (int) Math.round(b2 * 255.0 / 63);

                int pixel2 = (rFinal<<16) | (gFinal<<8) | bFinal;

                bi2.setRGB(x,y, pixel2);
            }
        }

        System.out.println("Imagen con escalamiento creada con exito");

        ImageIO.write(bi2, "jpg", salida1 );

    }

    public static void convolucion(float [][] matriz, File image) throws IOException {

        //aqui se lee la imagen original, se obtiene los colores rgb y se obtene el pixel y se aplica la matriz convolucion para enfoque

        BufferedImage bi = ImageIO.read(image);

        int ancho = bi.getWidth();
        int alto = bi.getHeight();

        int borde = 3;

        BufferedImage bi2 = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int x = borde; x < ancho - borde; x++){
            for (int y = borde; y < alto - borde ; y++){

                float r = 0;
                float g = 0;
                float b = 0;

                for(int i = 0; i< 7; i++){
                    for (int j = 0; j<7; j++){

                        int pixel = bi.getRGB(x+j -borde, y + i -borde);

                        Color color = new Color(pixel);

                        int red = color.getRed();
                        int green = color.getGreen();
                        int blue = color.getBlue();

                        r+= red * matriz[i][j];
                        g+= green * matriz[i][j];
                        b+= blue * matriz[i][j];



                    }
                }

                int r1 = Math.max(0, Math.min(255, Math.round(r)));
                int g1 = Math.max(0, Math.min(255, Math.round(g)));
                int b1 = Math.max(0, Math.min(255, Math.round(b)));

                int pixel2 = (r1<<16) | (g1<<8) | b1;

                bi2.setRGB(x, y, pixel2);
            }
        }

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {

                if (x < borde || x >= ancho - borde ||
                        y < borde || y >= alto - borde) {

                    bi2.setRGB(x, y, bi.getRGB(x, y));
                }
            }
        }

        System.out.println("Imagen aplicada el kernel de convolucion");
        ImageIO.write(bi2, "jpg", salida2);
    }

    public static void matrizColores(float [][] matrizColores, File image) throws IOException {

        //aqui se lee la imagen original, se obtiene los colores rgb, se obtiene cada pixel y se aplica el filtro negativo con la matrizNegativo


        BufferedImage bi = ImageIO.read(image);

        int ancho = bi.getWidth();
        int alto = bi.getHeight();

        BufferedImage bi2 = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < ancho; x++){
            for (int y = 0; y < alto ; y++){

                int pixel = bi.getRGB(x, y);

                Color color = new Color(pixel);

                int r = color.getRed();
                int g = color.getGreen();
                int b = color.getBlue();

                int r2 = (int) (r * matrizColores[0][0]
                        + g * matrizColores[0][1]
                        + b * matrizColores[0][2] + 255);

                int g2 = (int) (r * matrizColores[1][0]
                        + g * matrizColores[1][1]
                        + b * matrizColores[1][2] + 255);

                int b2 = (int) (r * matrizColores[2][0]
                        + g * matrizColores[2][1]
                        + b * matrizColores[2][2] + 255);

                r2 = Math.max(0, Math.min(255, r2));
                g2 = Math.max(0, Math.min(255, g2));
                b2 = Math.max(0, Math.min(255, b2));

                int pixel2 = (r2<<16) | (g2<<8) | b2;

                bi2.setRGB(x,y, pixel2);

            }
        }
        System.out.println("Imagen aplicado el filtro negatico creada con exito");

        ImageIO.write(bi2, "jpg", salida3);
    }

}
