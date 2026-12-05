package br.edu.uemg.cubix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela de fim de jogo. Mostra os pontos e a fase que o jogador alcançou,
 * recebidos da GameActivity pela Intent (putExtra / getIntExtra).
 */
public class GameOverActivity extends AppCompatActivity {

    // Nomes ("chaves") dos dados que vêm junto na Intent
    public static final String EXTRA_PONTOS = "pontos";
    public static final String EXTRA_FASE = "fase";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        // Pega os dados enviados pela GameActivity (o segundo valor é o padrão, se não vier nada)
        int pontos = getIntent().getIntExtra(EXTRA_PONTOS, 0);
        int fase = getIntent().getIntExtra(EXTRA_FASE, 1);

        TextView txtPontos = findViewById(R.id.txtPontos);
        TextView txtFase = findViewById(R.id.txtFase);
        txtPontos.setText(String.valueOf(pontos));
        txtFase.setText(getString(R.string.fim_fase, fase));

        // Jogar de novo: abre uma partida nova e fecha esta tela
        Button btnJogarNovamente = findViewById(R.id.btnJogarNovamente);
        btnJogarNovamente.setOnClickListener(v -> {
            startActivity(new Intent(GameOverActivity.this, GameActivity.class));
            finish();
        });

        // Menu: só fecha esta tela, e o menu (que ficou embaixo) aparece de novo
        Button btnMenu = findViewById(R.id.btnMenu);
        btnMenu.setOnClickListener(v -> finish());
    }
}
