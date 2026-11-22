package com.taller.ii.clases.matrizcolor;

public  class Matrices {

    public static  float[][] identidad= {
            {1,0,0, 0},
            {0,1,0, 0},
            {0,0,1, 0}
    };
    public static  float[][] brilloSumativo= {
            {1,0,0, 255*0.80f},
            {0,1,0, 255*0.80f},
            {0,0,1, 255*0.80f}
    };

    public static  float[][] brilloMultiplicativo= {
            {1.35f,0,0 ,0},
            {0,1.35f,0, 0},
            {0,0,1.35f, 0}
    };

    //Deber
    //Aplicar la matriz gris y la matriz sepia con canal alpha en sumativo y multipliactivo


    public static float[][] grisSumativoAlpha = {
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0, 0, 0, 1, -64}
    };


    public static float[][] grisMultiplicativoAlpha = {
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0.299f, 0.587f, 0.114f, 0, 0},
            {0, 0, 0, 0.65f, 0}
    };


    public static float[][] sepiaSumativoAlpha = {
            {0.393f, 0.769f, 0.189f, 0, 0},
            {0.349f, 0.686f, 0.168f, 0, 0},
            {0.272f, 0.534f, 0.131f, 0, 0},
            {0, 0, 0, 1, -64}
    };


    public static float[][] sepiaMultiplicativoAlpha = {
            {0.393f, 0.769f, 0.189f, 0, 0},
            {0.349f, 0.686f, 0.168f, 0, 0},
            {0.272f, 0.534f, 0.131f, 0, 0},
            {0, 0, 0, 0.65f, 0}
    };


}
