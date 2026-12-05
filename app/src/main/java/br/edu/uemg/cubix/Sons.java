package br.edu.uemg.cubix;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/**
 * Os efeitos sonoros do jogo.
 *
 * Usa SoundPool, igual ao Cannon Game do Capítulo 6: ele carrega os sons curtos
 * na memória uma vez só e toca na hora, sem atraso. Os arquivos ficam em res/raw.
 */
public class Sons {

    private final SoundPool soundPool;

    // Cada som carregado recebe um número (id) do SoundPool
    private final int somPulo;
    private final int somBatida;
    private final int somPonto;
    private final int somBonus;
    private final int somFase;
    private final int somQueda;

    public Sons(Context context) {
        // Diz ao Android que estes sons são de um jogo
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4) // até 4 sons tocando ao mesmo tempo
                .setAudioAttributes(atributos)
                .build();

        somPulo = soundPool.load(context, R.raw.som_pulo, 1);
        somBatida = soundPool.load(context, R.raw.som_batida, 1);
        somPonto = soundPool.load(context, R.raw.som_ponto, 1);
        somBonus = soundPool.load(context, R.raw.som_bonus, 1);
        somFase = soundPool.load(context, R.raw.som_fase, 1);
        somQueda = soundPool.load(context, R.raw.som_queda, 1);
    }

    // play(som, volume esquerdo, volume direito, prioridade, repetir (0 = não), velocidade)
    private void tocar(int som) {
        soundPool.play(som, 1f, 1f, 1, 0, 1f);
    }

    public void pulo() { tocar(somPulo); }
    public void batida() { tocar(somBatida); }
    public void ponto() { tocar(somPonto); }
    public void bonus() { tocar(somBonus); }
    public void fase() { tocar(somFase); }
    public void queda() { tocar(somQueda); }

    // Libera a memória dos sons. Chamado quando a tela do jogo é fechada.
    public void liberar() {
        soundPool.release();
    }
}
