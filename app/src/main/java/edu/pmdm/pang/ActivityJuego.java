package edu.pmdm.pang;

import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class ActivityJuego extends AppCompatActivity {
    private Juego juego;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_juego);//Uso mi layout con botones

        ConstraintLayout layout = findViewById(R.id.main); // ID del ConstraintLayout

        // Creamos e insertamos el SurfaceView del juego por detrás de los botones
        juego = new Juego(this);
        layout.addView(juego, 0); // Lo agregamos en la posición 0 para que quede detrás

        // Obtenemos los botones del layout
        ImageButton btnIzquierda = findViewById(R.id.btnIzquierda);
        ImageButton btnDerecha = findViewById(R.id.btnDerecha);
        ImageButton btnSalto = findViewById(R.id.btnSalto);
        ImageButton btnDisparo = findViewById(R.id.btnDisparo);

// Creamos un Handler que ejecutará tareas con retardo (como un temporizador)
        Handler handler = new Handler();

// Definimos la tarea que mueve al jugador a la izquierda
        Runnable moverIzquierda = new Runnable() {
            @Override
            public void run() {
                // Movemos al jugador hacia la izquierda
                juego.getJugador().moverIzquierda();

                // Volvemos a ejecutar esta tarea tras 16 ms (≈ 60 veces por segundo)
                handler.postDelayed(this, 16);
            }
        };

// Definimos la tarea que mueve al jugador a la derecha
        Runnable moverDerecha = new Runnable() {
            @Override
            public void run() {
                // Movemos al jugador hacia la derecha
                juego.getJugador().moverDerecha(juego.getWidth());

                // Volvemos a ejecutar esta tarea tras 16 ms (≈ 60 veces por segundo)
                handler.postDelayed(this, 16);
            }
        };

// Asignamos una acción al botón de la izquierda al tocarlo
        btnIzquierda.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                // Si el usuario ha tocado el botón (pulsación inicial)
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    handler.post(moverIzquierda); // Empezamos a mover continuamente
                }
                // Si el usuario ha levantado el dedo o cancela el toque
                else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    handler.removeCallbacks(moverIzquierda); // Detenemos el movimiento
                    v.performClick();
                }
                return true; // Indicamos que hemos manejado el evento
            }
        });

// Repetimos el mismo proceso para el botón de la derecha
        btnDerecha.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    handler.post(moverDerecha); // Iniciar movimiento continuo a la derecha
                }
                else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    handler.removeCallbacks(moverDerecha); // Detener movimiento
                    v.performClick();
                }
                return true;
            }
        });

        btnSalto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                juego.getJugador().iniciarSalto();
            }
        });

        btnDisparo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                juego.disparar();//Llama al metodo de la clase juego
            }
        });

    }
    }
