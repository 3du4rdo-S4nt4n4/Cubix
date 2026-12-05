package br.edu.uemg.cubix;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.edu.uemg.cubix.DAO.RankingDAO;
import br.edu.uemg.cubix.Model.Recorde;

/**
 * Tela de fim de jogo. Mostra os pontos e a fase que o jogador alcançou,
 * recebidos da GameActivity pela Intent (putExtra / getIntExtra).
 * Se os pontos entram no top 10, deixa o jogador salvar o nome no ranking (SQLite).
 */
public class GameOverActivity extends AppCompatActivity {

    // Nomes ("chaves") dos dados que vêm junto na Intent
    public static final String EXTRA_PONTOS = "pontos";
    public static final String EXTRA_FASE = "fase";

    private RankingDAO dao;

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

        // ---------- Ranking ----------
        dao = new RankingDAO(this);

        // Bateu o maior recorde de todos?
        if (pontos > 0 && pontos > dao.maiorPontuacao()) {
            findViewById(R.id.txtNovoRecorde).setVisibility(View.VISIBLE);
        }

        // Entrou no top 10? Mostra o campo para digitar o nome
        LinearLayout layoutSalvar = findViewById(R.id.layoutSalvar);
        EditText edtNome = findViewById(R.id.edtNome);
        if (dao.entraNoRanking(pontos)) {
            layoutSalvar.setVisibility(View.VISIBLE);
        }

        // Já deixa preenchido o último nome usado (fica salvo no celular)
        SharedPreferences preferencias = getSharedPreferences("cubix", MODE_PRIVATE);
        edtNome.setText(preferencias.getString("ultimo_nome", ""));

        Button btnSalvar = findViewById(R.id.btnSalvar);
        btnSalvar.setOnClickListener(v -> {
            String nome = edtNome.getText().toString().trim();
            if (nome.isEmpty()) {
                edtNome.setError(getString(R.string.erro_nome));
                return;
            }
            dao.salvar(new Recorde(nome, pontos, fase, System.currentTimeMillis()));
            preferencias.edit().putString("ultimo_nome", nome).apply();
            Toast.makeText(this, R.string.recorde_salvo, Toast.LENGTH_SHORT).show();
            layoutSalvar.setVisibility(View.GONE); // não deixa salvar duas vezes
        });

        Button btnVerRanking = findViewById(R.id.btnVerRanking);
        btnVerRanking.setOnClickListener(v ->
                startActivity(new Intent(GameOverActivity.this, RankingActivity.class)));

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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.close();
    }
}
