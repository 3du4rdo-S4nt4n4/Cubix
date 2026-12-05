package br.edu.uemg.cubix;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.cubix.DAO.RankingDAO;
import br.edu.uemg.cubix.Model.Recorde;

/**
 * Tela do ranking: lista os 10 melhores recordes salvos no SQLite.
 * Tocar e segurar um recorde abre um menu para excluí-lo.
 */
public class RankingActivity extends AppCompatActivity {

    private ListView lstRanking;
    private RankingDAO dao;
    private List<Recorde> recordes = new ArrayList<>();
    private Recorde recordeSelecionado; // o que foi tocado e segurado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        dao = new RankingDAO(this);

        lstRanking = findViewById(R.id.lstRanking);
        // Quando a lista estiver vazia, mostra a mensagem no lugar dela
        lstRanking.setEmptyView(findViewById(R.id.txtVazio));

        // Toque longo: guarda o recorde e deixa o menu de contexto abrir (return false)
        registerForContextMenu(lstRanking);
        lstRanking.setOnItemLongClickListener((parent, view, position, id) -> {
            recordeSelecionado = recordes.get(position);
            return false;
        });

        Button btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());
    }

    // Recarrega a lista sempre que a tela aparece
    @Override
    protected void onResume() {
        super.onResume();
        carregarRanking();
    }

    private void carregarRanking() {
        recordes = dao.listarMelhores();

        // Monta o texto de cada linha: "1º  Eduardo · 130 pts · fase 5"
        List<String> linhas = new ArrayList<>();
        for (int i = 0; i < recordes.size(); i++) {
            Recorde r = recordes.get(i);
            linhas.add(getString(R.string.ranking_linha, i + 1, r.getNome(), r.getPontos(), r.getFase()));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_ranking, linhas);
        lstRanking.setAdapter(adapter);
    }

    // Menu que aparece ao tocar e segurar um recorde
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(R.string.excluir_recorde).setOnMenuItemClickListener(item -> {
            if (recordeSelecionado != null) {
                dao.excluir(recordeSelecionado);
                carregarRanking();
                Toast.makeText(this, R.string.recorde_excluido, Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.close();
    }
}
