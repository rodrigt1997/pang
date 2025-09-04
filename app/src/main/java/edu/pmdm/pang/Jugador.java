package edu.pmdm.pang;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

public class Jugador {

    private final int ALTURA_CONTROLES = 700;
    private Bitmap imagen; //Imagen del personaje
    private int x, y; //Posición en pantalla
    private int ancho, alto; //Tamaño de la imagen
    private boolean saltando = false;           // Indica si el jugador está actualmente saltando
    private int velocidadSalto = -20;           // Velocidad inicial hacia arriba al comenzar el salto (negativa porque sube)
    private int velocidadActual = 0;            // Velocidad que va cambiando en cada fotograma por la gravedad
    private final int GRAVEDAD = 2;             // Gravedad que "tira" del jugador hacia abajo

    public Jugador(Context context, int pantallaAncho, int pantallaAlto) {
        //Cargamos la imagen desde drawable
        imagen = BitmapFactory.decodeResource(context.getResources(),R.drawable.personaje);

        // Elegimos un tamaño deseado (por ejemplo, 100px de ancho)
        ancho = 100;
        alto = imagen.getHeight() * ancho / imagen.getWidth(); // Escala proporcional

        // Escalamos la imagen al nuevo tamaño
        imagen = Bitmap.createScaledBitmap(imagen, ancho, alto, true);
        //Colocamos al jugador en la parte inferior centrado
        x = pantallaAncho / 2 - ancho / 2;
        y = pantallaAlto - alto - ALTURA_CONTROLES; //Un poco arriba del borde inferior
    }

    //Metodo para dibujar el jugador en el canvas
    public void dibujar(Canvas canvas){
        canvas.drawBitmap(imagen, x, y, null);
    }

    public void moverIzquierda(){
        x -= 7;
        if(x<0){
            x=0; //Evita que salga de la pantalla por el borde izquierdo
        }
    }

    public void moverDerecha(int pantallaAncho){
        x += 7;
        if(x+ancho > pantallaAncho){
            x = pantallaAncho - ancho; //Evita que salga de la pantalla por el borde derecho
        }
    }

    // Este metodo se llama una sola vez cuando pulsas el botón de saltar
    public void iniciarSalto(){
        if (!saltando) {
            saltando = true;            // Marca que estamos saltando
            velocidadActual = velocidadSalto; // Inicia con velocidad negativa (hacia arriba)
        }
    }

    // Este metodo se llama en cada frame desde el juego
    public void actualizar(int pantallaAlto){
        if (saltando) {
            y += velocidadActual;       // Mueve al jugador en vertical según su velocidad actual
            velocidadActual += GRAVEDAD; // Aplica la gravedad (cada frame baja más rápido)

            int suelo = pantallaAlto - alto - ALTURA_CONTROLES;
            if (y >= suelo) {
                y = suelo;              // Lo colocamos justo en el suelo
                saltando = false;       // Fin del salto
            }
        }
    }

    public int getALTURA_CONTROLES() {
        return ALTURA_CONTROLES;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }
}
