package br.edu.uemg.cubix;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Um bloco da pista. Ocupa uma coluna e pode ser alto ou baixo.
 */
public class Bloco {

    public static final int ALTO = 0;
    public static final int BAIXO = 1;

    private final int tipo;
    private final RectF area;     // retângulo do bloco na tela (usado na colisão)
    private boolean pulado;       // já deu o ponto extra por ter sido pulado?

    public Bloco(int tipo, float esquerda, float topo, float tamanho) {
        this.tipo = tipo;
        float folga = tamanho * 0.06f; // espacinho entre blocos vizinhos
        area = new RectF(esquerda + folga, topo + folga,
                esquerda + tamanho - folga, topo + tamanho - folga);
    }

    // Desce o bloco junto com o chão
    public void descer(float dy) {
        area.top += dy;
        area.bottom += dy;
    }

    // Desenha a "lateral" (mais escura) e o topo do bloco.
    // A lateral do bloco alto é maior: parece mais alto, visto de cima.
    public void desenhar(Canvas canvas, Paint paintTopo, Paint paintLateral) {
        float altura = area.height() * (tipo == ALTO ? 0.16f : 0.05f);
        float cantos = area.width() * 0.14f;
        canvas.drawRoundRect(area.left, area.top + altura, area.right, area.bottom + altura,
                cantos, cantos, paintLateral);
        canvas.drawRoundRect(area, cantos, cantos, paintTopo);
    }

    public int getTipo() { return tipo; }
    public RectF getArea() { return area; }
    public boolean foiPulado() { return pulado; }
    public void marcarPulado() { pulado = true; }
}
