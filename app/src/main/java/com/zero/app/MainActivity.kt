package com.agentezero.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.view.View;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    
    private TextToSpeech voz;
    private boolean vozLista = false;
    private TextToSpeech voz;
    private TextView estado;
    private static final int ESCUCHAR = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

       voz = new TextToSpeech(this, resultado -> {
    if (resultado == TextToSpeech.SUCCESS) {

        int idioma = voz.setLanguage(new Locale("es", "US"));

        if (idioma != TextToSpeech.LANG_MISSING_DATA &&
            idioma != TextToSpeech.LANG_NOT_SUPPORTED) {

            voz.setPitch(0.85f);
            voz.setSpeechRate(0.90f);
            vozLista = true;
        }
    }
});

        LinearLayout pantalla = new LinearLayout(this);
        pantalla.setOrientation(LinearLayout.VERTICAL);
        pantalla.setGravity(Gravity.CENTER);
        pantalla.setBackgroundColor(Color.rgb(4, 10, 28));
        pantalla.setPadding(25, 25, 25, 25);

        TextView titulo = new TextView(this);
        titulo.setText("AGENTE ZERO");
        titulo.setTextColor(Color.CYAN);
        titulo.setTextSize(28);
        titulo.setGravity(Gravity.CENTER);

        OrbView esfera = new OrbView();
        estado = new TextView(this);
        estado.setText("ZERO ESTÁ EN ESPERA");
        estado.setTextColor(Color.WHITE);
        estado.setTextSize(17);
        estado.setGravity(Gravity.CENTER);

        TextView instruccion = new TextView(this);
        instruccion.setText("TOCA LA ESFERA PARA HABLAR");
        instruccion.setTextColor(Color.LTGRAY);
        instruccion.setTextSize(14);
        instruccion.setGravity(Gravity.CENTER);

        pantalla.addView(titulo);
        pantalla.addView(esfera, new LinearLayout.LayoutParams(
                500, 500));
        pantalla.addView(estado);
        pantalla.addView(instruccion);

        setContentView(pantalla);

        esfera.setOnClickListener(v -> escuchar());
    }

    private void escuchar() {
        estado.setText("ZERO ESTÁ ESCUCHANDO");

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "es-ES");

        try {
            startActivityForResult(intent, ESCUCHAR);
        } catch (Exception e) {
            estado.setText("NO HAY RECONOCIMIENTO DE VOZ");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ESCUCHAR &&
                resultCode == RESULT_OK && data != null) {

            ArrayList<String> resultados =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            if (resultados != null && !resultados.isEmpty()) {
                String texto = resultados.get(0);

                estado.setText("TE ESCUCHÉ: " + texto);

                if (voz != null) {
                    voz.speak(
                            "Te escuché decir: " + texto,
                            TextToSpeech.QUEUE_FLUSH,
                            null);
                }
            }
        } else {
            estado.setText("ZERO ESTÁ EN ESPERA");
        }
    }

    class OrbView extends View {

        private Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float pulso = 1f;

        public OrbView() {
            super(MainActivity.this);

            ValueAnimator animacion =
                    ValueAnimator.ofFloat(0.90f, 1.08f);

            animacion.setDuration(1400);
            animacion.setRepeatMode(ValueAnimator.REVERSE);
            animacion.setRepeatCount(ValueAnimator.INFINITE);
            animacion.setInterpolator(
                    new AccelerateDecelerateInterpolator());

            animacion.addUpdateListener(a -> {
                pulso = (float) a.getAnimatedValue();
                invalidate();
            });

            animacion.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float radio = Math.min(getWidth(), getHeight())
                    * 0.32f * pulso;

            pincel.setShader(new RadialGradient(
                    x, y, radio * 1.7f,
                    new int[]{
                            Color.WHITE,
                            Color.CYAN,
                            Color.BLUE,
                            Color.TRANSPARENT
                    },
                    null,
                    Shader.TileMode.CLAMP));

            canvas.drawCircle(x, y, radio * 1.7f, pincel);

            pincel.setShader(new RadialGradient(
                    x - radio * 0.25f,
                    y - radio * 0.25f,
                    radio * 1.2f,
                    new int[]{
                            Color.WHITE,
                            Color.rgb(0, 180, 255),
                            Color.rgb(0, 30, 150)
                    },
                    null,
                    Shader.TileMode.CLAMP));

            canvas.drawCircle(x, y, radio, pincel);

            pincel.setShader(null);
        }
    }

    @Override
    protected void onDestroy() {
        if (voz != null) {
            voz.shutdown();
        }
        super.onDestroy();
    }
voz = new TextToSpeech(this, resultado -> {
    if (resultado == TextToSpeech.SUCCESS) {

        int idioma = voz.setLanguage(new Locale("es", "US"));

        if (idioma != TextToSpeech.LANG_MISSING_DATA &&
            idioma != TextToSpeech.LANG_NOT_SUPPORTED) {

            voz.setPitch(0.85f);
            voz.setSpeechRate(0.90f);
            vozLista = true;
        }
    }
});}
