package br.edu.uemg.cubix;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela do jogo. Ela só carrega o layout com a GameView,
 * deixa o jogo em tela cheia e mantém a tela ligada.
 *
 * Também é ela que "escuta" o acelerômetro (SensorEventListener)
 * e repassa a inclinação do celular para a GameView.
 */
public class GameActivity extends AppCompatActivity implements SensorEventListener {

    // Quanto é preciso inclinar (em m/s²) para a bola andar na velocidade máxima
    private static final float INCLINACAO_MAXIMA = 4.0f;
    // Inclinações menores que isso são ignoradas (evita a bola "tremer")
    private static final float ZONA_MORTA = 0.4f;

    private GameView gameView;

    private SensorManager sensorManager;
    private Sensor acelerometro;

    // Posição do celular quando o jogo começou: vira o "zero" da inclinação.
    // Assim o jogador pode segurar o celular do jeito que for mais confortável.
    private boolean calibrado = false;
    private float neutroX;
    private float neutroY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Não deixa a tela apagar enquanto o jogador está jogando
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        gameView = findViewById(R.id.gameView);

        // Os botões de volume do celular passam a controlar o som do jogo
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        // Quando a bola cair, abre a tela de Game Over levando os pontos e a fase.
        // O aviso vem da thread do jogo, e só a thread da interface pode abrir telas:
        // por isso o runOnUiThread.
        gameView.setAoTerminarListener((pontos, fase) -> runOnUiThread(() -> {
            Intent intent = new Intent(GameActivity.this, GameOverActivity.class);
            intent.putExtra(GameOverActivity.EXTRA_PONTOS, pontos);
            intent.putExtra(GameOverActivity.EXTRA_FASE, fase);
            startActivity(intent);
            finish(); // fecha a tela do jogo: o "voltar" do Game Over leva ao menu
        }));

        // Pega o serviço de sensores do Android e, dele, o acelerômetro
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    // A tela voltou a interagir: começamos a ouvir o sensor
    @Override
    protected void onResume() {
        super.onResume();
        calibrado = false;
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    // A tela perdeu o foco: paramos de ouvir o sensor para economizar bateria
    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // A tela do jogo vai ser destruída: libera os sons da memória
    @Override
    protected void onDestroy() {
        super.onDestroy();
        gameView.liberarRecursos();
    }

    // Chamado a cada nova leitura do acelerômetro
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!calibrado) {
            neutroX = event.values[0];
            neutroY = event.values[1];
            calibrado = true;
        }
        // values[0] = eixo X (lados) | values[1] = eixo Y (frente e trás)
        // Inclinar para a direita deixa o X negativo, por isso o sinal de menos.
        float x = -(event.values[0] - neutroX);
        // Inclinar o topo do celular para longe de você diminui o Y: a bola vai para frente (para cima na tela)
        float y = event.values[1] - neutroY;

        gameView.setInclinacao(normalizar(x), normalizar(y));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // não usamos
    }

    // Transforma a leitura do sensor em um valor entre -1 e 1
    private float normalizar(float valor) {
        if (Math.abs(valor) < ZONA_MORTA) {
            return 0f;
        }
        float n = valor / INCLINACAO_MAXIMA;
        return Math.max(-1f, Math.min(1f, n));
    }

    // ---------- Teclado (para jogar no emulador) ----------
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (gameView.tecla(keyCode, true)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (gameView.tecla(keyCode, false)) {
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    // Chamado quando a tela ganha ou perde o foco.
    // Sempre que ganhar o foco, escondemos as barras de novo.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            esconderBarrasDoSistema();
        }
    }

    // Modo imersivo: esconde a barra de status e a de navegação.
    // Elas só reaparecem se o jogador deslizar o dedo na borda da tela.
    private void esconderBarrasDoSistema() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
}
