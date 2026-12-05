package br.edu.uemg.cubix.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.cubix.Model.Recorde;

/**
 * Acesso ao banco SQLite onde fica o ranking dos recordes.
 * Mesma estrutura do ProdutosDAO visto em aula.
 */
public class RankingDAO extends SQLiteOpenHelper {

    private static final String DATABASE = "cubix";
    private static final int VERSION = 1;
    private static final String TABELA = "recordes";

    // O ranking mostra só os 10 melhores
    public static final int TAMANHO_RANKING = 10;

    public RankingDAO(Context context) {
        super(context, DATABASE, null, VERSION);
    }

    // Roda só uma vez: quando o banco ainda não existe
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABELA + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                + "nome TEXT NOT NULL, "
                + "pontos INTEGER NOT NULL, "
                + "fase INTEGER NOT NULL, "
                + "data INTEGER NOT NULL)");
    }

    // Roda quando a VERSION muda: apaga a tabela antiga e cria de novo
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA);
        onCreate(db);
    }

    // C — salva um recorde novo
    public void salvar(Recorde recorde) {
        ContentValues values = new ContentValues();
        values.put("nome", recorde.getNome());
        values.put("pontos", recorde.getPontos());
        values.put("fase", recorde.getFase());
        values.put("data", recorde.getData());
        getWritableDatabase().insert(TABELA, null, values);
    }

    // R — os 10 melhores, do maior para o menor.
    // Em caso de empate, fica na frente quem fez primeiro.
    public List<Recorde> listarMelhores() {
        String[] colunas = {"id", "nome", "pontos", "fase", "data"};
        Cursor cursor = getReadableDatabase().query(TABELA, colunas,
                null, null, null, null,
                "pontos DESC, data ASC",
                String.valueOf(TAMANHO_RANKING));

        List<Recorde> recordes = new ArrayList<>();
        while (cursor.moveToNext()) {
            Recorde recorde = new Recorde();
            recorde.setId(cursor.getLong(0));
            recorde.setNome(cursor.getString(1));
            recorde.setPontos(cursor.getInt(2));
            recorde.setFase(cursor.getInt(3));
            recorde.setData(cursor.getLong(4));
            recordes.add(recorde);
        }
        cursor.close();
        return recordes;
    }

    // A maior pontuação já feita (0 se o ranking estiver vazio)
    public int maiorPontuacao() {
        List<Recorde> melhores = listarMelhores();
        return melhores.isEmpty() ? 0 : melhores.get(0).getPontos();
    }

    // Esses pontos entram no top 10?
    public boolean entraNoRanking(int pontos) {
        if (pontos <= 0) {
            return false;
        }
        List<Recorde> melhores = listarMelhores();
        if (melhores.size() < TAMANHO_RANKING) {
            return true;
        }
        return pontos > melhores.get(melhores.size() - 1).getPontos();
    }

    // D — exclui um recorde
    public void excluir(Recorde recorde) {
        String[] args = {String.valueOf(recorde.getId())};
        getWritableDatabase().delete(TABELA, "id=?", args);
    }
}
