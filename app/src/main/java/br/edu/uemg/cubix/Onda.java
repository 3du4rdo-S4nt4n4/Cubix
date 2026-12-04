package br.edu.uemg.cubix;

import java.util.ArrayList;
import java.util.List;

/**
 * Wave de blocos. Todos os blocos da onda descem juntos.
 */
public class Onda {

    private final List<Bloco> blocos = new ArrayList<>();
    private float topo; // posição da linha de cima da onda
    private boolean contada; // já deu ponto por ter passado pela bola?

    // Monta a onda a partir de um padrão (veja a classe Padroes).
    // A onda nasce logo acima da pista, com a linha de baixo encostando no topo da pista.
    public Onda(String[] padrao, float pistaEsquerda, float pistaTopo, float tamanho) {
        topo = pistaTopo - padrao.length * tamanho;
        for (int linha = 0; linha < padrao.length; linha++) {
            for (int coluna = 0; coluna < padrao[linha].length(); coluna++) {
                char c = padrao[linha].charAt(coluna);
                if (c == 'A' || c == 'B') {
                    int tipo = (c == 'A') ? Bloco.ALTO : Bloco.BAIXO;
                    blocos.add(new Bloco(tipo,
                            pistaEsquerda + coluna * tamanho,
                            topo + linha * tamanho,
                            tamanho));
                }
            }
        }
    }

    public void descer(float dy) {
        topo += dy;
        for (Bloco bloco : blocos) {
            bloco.descer(dy);
        }
    }

    public List<Bloco> getBlocos() { return blocos; }
    public float getTopo() { return topo; }
    public boolean foiContada() { return contada; }
    public void marcarContada() { contada = true; }
}
