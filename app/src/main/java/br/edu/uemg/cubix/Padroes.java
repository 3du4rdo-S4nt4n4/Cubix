package br.edu.uemg.cubix;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Os padrões de ondas de blocos, desenhados à mão.
 *
 * Cada padrão é uma lista de linhas, de cima para baixo. Cada linha tem 5 letras,
 * uma por coluna da pista:
 *   A = bloco alto  (precisa desviar)
 *   B = bloco baixo (pode pular ou desviar)
 *
 */
public final class Padroes {

    // Fase 1: só blocos altos
    private static final String[][] FASE_1 = {
            {"AA.AA"},
            {".AAAA"},
            {"AAAA."},
            {"A.A.A"},
            {".AAA.", "..A.."},
            {"A....", "AAAA."},
    };

    // Fase 2: entram os blocos baixos
    private static final String[][] FASE_2 = {
            {"BBBBB"},
            {"AABAA"},
            {"...AA", "BBB.."},
            {".AA..", "AA..."},
            {"A.B.A"},
            {"BAAAB"},
            {"B.AAA"},
            {"BB.AA"},
            {"AA.AA", "B...B"},
    };

    // Fase 3: duas fileiras seguidas e menos espaço
    private static final String[][] FASE_3 = {
            {"..AAA", ".....", "AAA.."},
            {"A...A", "AA.AA"},
            {"AA.AA", ".....", "BBBBB"},
            {"A.AAA", "A.AAA"},
            {".AA..", ".AA.."},
            {"BAAAB", ".....", "AA.AA"},
            {"AABBB", ".....", "BBBAA"},
            {"BBBBB", ".....", "BBBBB"},
            {"B.A.B", "A...A"},
            {"...AA", ".....", "..A..", ".....", "AA..."},
    };

    private Padroes() {
        // classe só com métodos estáticos: não precisa criar objetos dela
    }

    // Sorteia um padrão. Os padrões se acumulam: na fase 2 vale fase 1 + fase 2,
    // e da fase 3 em diante valem todos.
    // Metade das vezes o padrão vem espelhado (esquerda <-> direita),
    // assim fica mais difícil decorar.
    public static String[] sortear(int fase, Random random) {
        List<String[]> disponiveis = new ArrayList<>();
        adicionar(disponiveis, FASE_1);
        if (fase >= 2) {
            adicionar(disponiveis, FASE_2);
        }
        if (fase >= 3) {
            adicionar(disponiveis, FASE_3);
        }
        String[] padrao = disponiveis.get(random.nextInt(disponiveis.size()));
        if (random.nextBoolean()) {
            padrao = espelhar(padrao);
        }
        return padrao;
    }

    // Inverte cada linha: "AAA.B" vira "B.AAA"
    private static String[] espelhar(String[] padrao) {
        String[] espelhado = new String[padrao.length];
        for (int i = 0; i < padrao.length; i++) {
            espelhado[i] = new StringBuilder(padrao[i]).reverse().toString();
        }
        return espelhado;
    }

    private static void adicionar(List<String[]> lista, String[][] padroes) {
        for (String[] padrao : padroes) {
            lista.add(padrao);
        }
    }
}
