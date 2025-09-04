package edu.pmdm.pang;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Iterator;

public class Juego extends SurfaceView implements SurfaceHolder.Callback {
    private BucleJuego bucleJuego; //Referencia al hilo principal del juego
    private  Jugador jugador;
    private ArrayList<Disparo> disparos = new ArrayList<>();
    private ArrayList<Burbuja> burbujas = new ArrayList<>();

    public Juego(Context context) {
        super(context); //Aquí indicamos a la superclase (SurfaceView) que nos encontramos en esta actividad
        getHolder().addCallback(this);//Nos registramos para que nos avise cuando la pantalla esté lista
        bucleJuego = new BucleJuego(this); //Creamos el hilo principal del juego
        setFocusable(true);//Activamos la pantalla para que detecte toques o teclas

    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder surfaceHolder) {
        //Este metodo se llama automaticamente cuando la pantalla está creada
        //Entonces iniciamos el hilo del juego que empieza a actualizar y dibujar
        jugador = new Jugador(getContext(), getWidth(), getHeight());
        for (int i = 0; i < 2; i++) {
            burbujas.add(new Burbuja(getContext(),getWidth(),getHeight()));
        }
        bucleJuego = new BucleJuego(this);
        bucleJuego.start();
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder surfaceHolder, int i, int i1, int i2) {
        //Esto se ejecutaría si la pantalla cambia de tamaño, de momento no hacemos nada aqui
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder surfaceHolder) {
        //Este metodo se ejecuta si la pantalla se cierra o el usuario se sale

        //Esta variable nos ayudará en el bucle de mas abajo en caso de que algo salga mal
        //en el join volverá a intentar llevar las acciones de dentro
        boolean retry = true;
        bucleJuego.detenerJuego();//Aqui paramos el hilo

        //Hacemos el siguiente bucle para para asegurarnos que todo sale bien

        while (retry) {
            try {
                //Aqui mediante join esperaremos que el hilo termine su trabajo antes de seguir con el codigo
                //si algo sale mal y falla lo volvera a intentar, en caso de que salga bien, se cambia retry y el bucle acaba
                bucleJuego.join();
                retry = false;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void actualizar() {
        //Actualiza la altura cuando salta el personaje
        jugador.actualizar(getHeight());

        //Actualizamos las burbujas
        for (Burbuja b : burbujas) {
            b.actualizar();
            if(ColisionPersonaje(b)){
                Context context = getContext();
                if (context instanceof android.app.Activity) {
                    Intent intent = new Intent(context, Derrota.class);
                    context.startActivity(intent);

                    // Detenemos el bucle del juego (opcional, si quieres detener el juego actual)
                    bucleJuego.detenerJuego();
                }
            }
        }
        for(Iterator<Burbuja> it_enemigos = burbujas.iterator(); it_enemigos.hasNext();) {
            Burbuja b = it_enemigos.next();
            for(Iterator<Disparo> it_disparos=disparos.iterator();it_disparos.hasNext();) {
                Disparo d=it_disparos.next();
                if (ColisionDisparo(b, d)) {

                    /* eliminamos de las listas tanto el disparo como el enemigo */
                    try {
                        it_enemigos.remove();
                        it_disparos.remove();
                    }
                    catch(Exception ex){}


                }
            }
        }
        if(burbujas.isEmpty()) {
            Context context = getContext();
            if (context instanceof android.app.Activity) {
                Intent intent = new Intent(context, Victoria.class);
                context.startActivity(intent);

                // Detenemos el bucle del juego (opcional, si quieres detener el juego actual)
                bucleJuego.detenerJuego();
            }
        }
        // Mover todos los disparos
        for (int i = disparos.size() - 1; i >= 0; i--) {
            Disparo d = disparos.get(i);
            d.mover(); // mueve el disparo hacia arriba

            // Si el disparo ya salió de la pantalla, lo eliminamos
            if (d.estaFueraPantalla()) {
                disparos.remove(i);
            }
        }

    }

    private boolean ColisionPersonaje(Burbuja b) {
        int alto_mayor=b.getAlto()<jugador.getAlto()? jugador.getAlto() : b.getAlto();
        int ancho_mayor=b.getAncho()<jugador.getAncho()?jugador.getAncho():b.getAncho();
        float diferenciaX=Math.abs(b.getX()-jugador.getX());
        float diferenciaY=Math.abs(b.getY()-jugador.getY());
        return diferenciaX<ancho_mayor && diferenciaY<alto_mayor;
    }

    private boolean ColisionDisparo(Burbuja b, Disparo d) {
        int alto_mayor=b.getAlto()>d.getAlto()?b.getAlto():d.getAlto();
        int ancho_mayor=b.getAncho()>d.getAncho()?b.getAncho():d.getAncho();
        float diferenciaX=Math.abs(b.getX()-d.getX());
        float diferenciaY=Math.abs(b.getY()-d.getY());
        return diferenciaX<ancho_mayor && diferenciaY<alto_mayor;
    }



    public void dibujar() {
        Canvas canvas = null; //Aqui pintaremos lo que se vera en pantalla
        try {
            canvas = getHolder().lockCanvas();//Esto es como pedir al sistema el lienzo para pintar en él, si no hacemos esto no podemos dibujar nada

            //Aqui comprobamos que canvas no sea null para evitar cuando por ejemplo la pantalla no está lista
            if (canvas != null) {
                //synchronized nos asegura que nadie mas use el lienzo mientras dibujamos
                synchronized (getHolder()) {
                    canvas.drawRGB(200, 220, 255); //Pintamos un fondo celeste claro

                    // Dibujamos el suelo: un rectángulo en la parte inferior
                    Paint pinturaSuelo = new Paint();
                    pinturaSuelo.setColor(Color.rgb(150, 75, 0)); // marrón (puedes cambiar el color)
                    canvas.drawRect(0, getHeight() - jugador.getALTURA_CONTROLES(), getWidth(), getHeight(), pinturaSuelo);

                    // Dibujamos al jugador encima del suelo
                    jugador.dibujar(canvas);

                    // Dibujamos todos los disparos
                    for (int i = 0; i < disparos.size(); i++) {
                        disparos.get(i).dibujar(canvas);
                    }

                    //Dibujamos las burbujas
                    for (Burbuja b : burbujas) {
                        b.dibujar(canvas);
                    }
                }
            }

        } finally {
            if (canvas != null) {
                //Una vez terminado el dibujo, liberamos el lienzo, esto es obligatorio sino no se verá lo que dibujamos
                getHolder().unlockCanvasAndPost(canvas);
            }
        }
    }
    public Jugador getJugador() {
        return jugador;
    }

    public void disparar() {
        // Calculamos la posición inicial del disparo (desde el centro del jugador)
        int x = jugador.getX() + jugador.getAncho() / 2 - 15; // 15 = mitad del ancho del disparo
        int y = jugador.getY(); // Disparo desde la cabeza

        // Creamos y añadimos un nuevo disparo a la lista
        disparos.add(new Disparo(getContext(), x, y));
    }


}