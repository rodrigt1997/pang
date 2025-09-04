package edu.pmdm.pang;

public class BucleJuego extends Thread{
    private boolean enEjecucion;      // Indica si el bucle sigue corriendo
    private final Juego juego;        // Referencia a la clase Juego (para actualizar y dibujar)
    private static final int FPS_OBJETIVO = 60; // Queremos 60 fotogramas por segundo

    public BucleJuego(Juego juego) {
        this.juego = juego;
        enEjecucion = true; // Comenzamos con el bucle activo
    }

    public void detenerJuego() {
        enEjecucion = false; // Usado para detener el bucle desde surfaceDestroyed
    }

    @Override
    public void run() {
        long tiempoInicio;
        long tiempoFrame;
        long tiempoEspera;

        while (enEjecucion) {
            tiempoInicio = System.nanoTime(); // Guardamos el tiempo de inicio del frame

            juego.actualizar(); // Lógica del juego (aún vacía)
            juego.dibujar();    // Dibuja el fondo (y en el futuro, jugador, burbujas...)

            tiempoFrame = System.nanoTime() - tiempoInicio; // Cuánto tardó este frame

            // Calculamos cuánto hay que esperar para mantener los 60 FPS
            tiempoEspera = (1000000000 / FPS_OBJETIVO) - tiempoFrame;

            if (tiempoEspera > 0) {
                try {
                    Thread.sleep(tiempoEspera / 1000000); // Esperamos lo necesario
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
