package com.taller.ii.tareas;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;
import static org.lwjgl.glfw.GLFWErrorCallback.*;
import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.system.MemoryUtil.*;
import java.nio.IntBuffer;
import static org.lwjgl.system.MemoryStack.*;

public class ZBufferCuboPiramide3D {

    private static Long ventana;
    private static int ancho = 800;
    private static int alto = 600;

    private static boolean activo = false;
    private static void run() {
        init();
        loop();

        glfwFreeCallbacks(ventana);
        glfwDestroyWindow(ventana);
        glfwTerminate();
    }

    private static void init() {
        if (!GLFW.glfwInit())
            throw new IllegalStateException("No se pudo inicializar GLFW");

        ventana = glfwCreateWindow(ancho, alto, "Mi primer grafico", NULL, NULL);

        if (ventana == NULL)
            throw new RuntimeException("Error al crear la ventana GLFW");

        glfwSetKeyCallback(ventana, (window, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE)
                glfwSetWindowShouldClose(window, true);
            if (key == GLFW_KEY_ENTER && action == GLFW_PRESS)
                activo= true;
            else {
                activo = false;
            }
        });

        // Centrar la ventana en la pantalla
        try (MemoryStack stack = stackPush()) {
            IntBuffer pWidth = stack.mallocInt(1);
            IntBuffer pHeight = stack.mallocInt(1);
            glfwGetWindowSize(ventana, pWidth, pHeight);
            GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());
            glfwSetWindowPos(ventana, (vidmode.width() - pWidth.get(0)) / 2, (vidmode.height() - pHeight.get(0)) / 2);
        }


        glfwMakeContextCurrent(ventana);
        glfwSwapInterval(1);
        glfwShowWindow(ventana);

    }

    private static void loop() {
        GL.createCapabilities();
        glClearColor(0.0f, 0.0f, 0.0f, 0);

        while (!glfwWindowShouldClose(ventana)) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            //Hbilitar la prueba de profundidad

            //glDepthFunc(GL_NEVER);

            if(activo)
                glEnable(GL_DEPTH_TEST);
            else{
                glDisable(GL_DEPTH_TEST);
            }

            //Dibujar cubo
            glBegin(GL_TRIANGLES);

            glColor3f(0.0f, 0.4f, 1.0f);
            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(0.15f, -0.45f, -0.45f);
            glVertex3f(0.15f, 0.25f, -0.45f);

            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(0.15f, 0.25f, -0.45f);
            glVertex3f(-0.65f, 0.25f, -0.45f);

            glColor3f(0.0f, 0.2f, 0.6f);
            glVertex3f(-0.40f, -0.20f, 0.35f);
            glVertex3f(0.40f, 0.50f, 0.35f);
            glVertex3f(0.40f, -0.20f, 0.35f);

            glVertex3f(-0.40f, -0.20f, 0.35f);
            glVertex3f(-0.40f, 0.50f, 0.35f);
            glVertex3f(0.40f, 0.50f, 0.35f);

            glColor3f(0.0f, 0.8f, 0.9f);
            glVertex3f(0.15f, -0.45f, -0.45f);
            glVertex3f(0.40f, -0.20f, 0.35f);
            glVertex3f(0.40f, 0.50f, 0.35f);

            glVertex3f(0.15f, -0.45f, -0.45f);
            glVertex3f(0.40f, 0.50f, 0.35f);
            glVertex3f(0.15f, 0.25f, -0.45f);

            glColor3f(0.2f, 0.7f, 1.0f);
            glVertex3f(-0.65f, 0.25f, -0.45f);
            glVertex3f(0.15f, 0.25f, -0.45f);
            glVertex3f(0.40f, 0.50f, 0.35f);

            glVertex3f(-0.65f, 0.25f, -0.45f);
            glVertex3f(0.40f, 0.50f, 0.35f);
            glVertex3f(-0.40f, 0.50f, 0.35f);

            glColor3f(0.0f, 0.3f, 0.7f);
            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(-0.65f, 0.25f, -0.45f);
            glVertex3f(-0.40f, 0.50f, 0.35f);

            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(-0.40f, 0.50f, 0.35f);
            glVertex3f(-0.40f, -0.20f, 0.35f);

            glColor3f(0.0f, 0.5f, 0.8f);
            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(-0.40f, -0.20f, 0.35f);
            glVertex3f(0.40f, -0.20f, 0.35f);

            glVertex3f(-0.65f, -0.45f, -0.45f);
            glVertex3f(0.40f, -0.20f, 0.35f);
            glVertex3f(0.15f, -0.45f, -0.45f);

            glEnd();

            //Dibujar piramide
            glBegin(GL_TRIANGLES);

            glColor3f(1.0f, 0.8f, 0.0f);
            glVertex3f(-0.10f, -0.38f, 0.45f);
            glVertex3f(0.70f, -0.38f, 0.45f);
            glVertex3f(0.70f, 0.22f, 0.45f);

            glVertex3f(-0.10f, -0.38f, 0.45f);
            glVertex3f(0.70f, 0.22f, 0.45f);
            glVertex3f(-0.10f, 0.22f, 0.45f);

            glColor3f(1.0f, 0.2f, 0.0f);
            glVertex3f(0.30f, 0.82f, -0.75f);
            glVertex3f(-0.10f, -0.38f, 0.45f);
            glVertex3f(0.70f, -0.38f, 0.45f);

            glColor3f(1.0f, 0.5f, 0.0f);
            glVertex3f(0.30f, 0.82f, -0.75f);
            glVertex3f(0.70f, -0.38f, 0.45f);
            glVertex3f(0.70f, 0.22f, 0.45f);

            glColor3f(1.0f, 0.3f, 0.2f);
            glVertex3f(0.30f, 0.82f, -0.75f);
            glVertex3f(0.70f, 0.22f, 0.45f);
            glVertex3f(-0.10f, 0.22f, 0.45f);

            glColor3f(0.9f, 0.1f, 0.0f);
            glVertex3f(0.30f, 0.82f, -0.75f);
            glVertex3f(-0.10f, 0.22f, 0.45f);
            glVertex3f(-0.10f, -0.38f, 0.45f);

            glEnd();
        }
    }

    public static void main(String... args) {
        run();
    }

    //DEBER
    //Dibujar un cubo y una piramide la idea es que se genere el efecto de profundidad
    //O sea los solidos se superponen y se mira el efecto de profundidad
}


