package br.edu.uemg.cubix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela inicial do Cubix. **/
public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 1º carrega o layout XML desta tela
        setContentView(R.layout.activity_menu);

        //depois liga o botão do XML a uma variável Java
        Button btnJogar = findViewById(R.id.btnJogar);

        // Intent explícita: daqui (MenuActivity) para a tela do jogo (GameActivity)
        btnJogar.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, GameActivity.class);
            startActivity(intent);
        });

        // Abre a tela do ranking
        Button btnRanking = findViewById(R.id.btnRanking);
        btnRanking.setOnClickListener(v ->
                startActivity(new Intent(MenuActivity.this, RankingActivity.class)));
    }
}
