package edu.pmdm.pang;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.media.MediaPlayer;

public class Disparo {
    private int x, y; //Posicion del disparo
    private int ancho, alto;
    private int velocidad = 20;//Velocidad con la que sube
    private Bitmap imagen; //imagen del disparo
    private MediaPlayer mediaPlayer; //reproduce el sonido

    public Disparo(Context context, int x, int y) {
        //Cargamos la imagen del disparo desde drawable
        imagen = BitmapFactory.decodeResource(context.getResources(),R.drawable.disparo);
        ancho = 30;
        alto = 60;
        //Escalamos la imagen ya que esta será demasiado grande sino
        imagen = Bitmap.createScaledBitmap(imagen, ancho, alto, true);

        //Aqui establecemos la posicion inicial del disparo
        this.x = x;
        this.y = y;
        mediaPlayer=MediaPlayer.create(context,R.raw.disparo);
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                mp.release();
            }
        });
        mediaPlayer.start();

    }

    //Metodo para mover el disparo
    public void mover(){
        y -= velocidad;
    }

    // Metodo para dibujar el disparo en el canvas
    public void dibujar(Canvas canvas){
        canvas.drawBitmap(imagen,x,y,null);
    }

    // Devuelve true si el disparo ha salido de la pantalla
    public boolean estaFueraPantalla() {
        return y + imagen.getHeight() < 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public int getPuntoColisionY(){
        return y+alto;
    }

    public int getPuntoColisionX(){
        return x;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }
}
