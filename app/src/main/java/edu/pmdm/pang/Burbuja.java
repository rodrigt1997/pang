package edu.pmdm.pang;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

public class Burbuja {
    private Bitmap imagen;
    private int x, y; //Posición de la burbuja
    private int vx, vy; //Velocidad en eje x e y
    private int ancho, alto;
    private int pantallaAncho, pantallaAlto;
    private int centroX, centroY, radio;

    public Burbuja(Context context,int pantallaAncho, int pantallaAlto) {
        //Cargar la imagen de la burbuja
        imagen = BitmapFactory.decodeResource(context.getResources(),R.drawable.burbuja);

        //Escalamos el tamaño de la burbuja para que sea acorde
        ancho = 200;
        alto = imagen.getHeight() * ancho / imagen.getWidth();
        imagen = Bitmap.createScaledBitmap(imagen, ancho, alto, true);

        //Guardamos tamaño de pantalla
        this.pantallaAncho = pantallaAncho;
        this.pantallaAlto = pantallaAlto;

        //Posición inicial aleatoria y parte baja de la pantalla
        x = (int)(Math.random()*(pantallaAncho-ancho));
        y = pantallaAlto / 2;

        //Velocidad aleatoria
        vx = 8;
        vy = -20; //Empieza yendo hacia arriba
    }

    public void actualizar(){
        x += vx;
        y += vy;


        //Rebote horizontal
        if(x <= 0 || x + ancho >= pantallaAncho){
            vx = -vx;
        }

        // Rebote vertical (contra el suelo)
        int suelo = pantallaAlto - 700;
        if(y + alto >= suelo){
            y = suelo - alto;
            vy = -20;
        }

        if(y <= 0){
            y = 0;
            vy = +20;
        }

    }

    public int getCentroX() {
        return centroX + ancho / 2;
    }

    public int getCentroY() {
        return centroY + alto / 2;
    }

    public int getRadio() {
        return ancho / 2;
    }

    public int getPuntoColisionY(){
        return y+alto;
    }

    public int getPuntoColisionX(){
        return x;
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

    public void dibujar(Canvas canvas){
        canvas.drawBitmap(imagen,x,y,null);
    }
}
