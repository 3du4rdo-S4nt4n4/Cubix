package br.edu.uemg.cubix;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * A bola controlada pelo jogador.
 * Guarda a posição (x, y), o raio, o estado do pulo
 * e os pincéis (Paint) usados para desenhá-la.
 */
public class Bola {

    // Quanto tempo a bola fica no ar em cada pulo (em segundos)
    private static final float DURACAO_PULO = 0.6f;

    private float x;
    private float y;
    private final float raio;

    // Tempo desde o início do pulo. Menor que zero = bola no chão.
    private volatile float tempoNoAr = -1f;

    // Tamanho da bola: 1 = normal. Diminui quando ela cai no abismo.
    private float escala = 1f;

    private final Paint paintCorpo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintBorda = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintBrilho = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintSombra = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Bola(float x, float y, float raio, int cor, int corBorda) {
        this.x = x;
        this.y = y;
        this.raio = raio;

        paintCorpo.setColor(cor);

        paintBorda.setColor(corBorda);
        paintBorda.setStyle(Paint.Style.STROKE); // só o contorno
        paintBorda.setStrokeWidth(raio * 0.15f);

        paintBrilho.setColor(corBorda);
        paintBrilho.setAlpha(170); // um pouco transparente

        paintSombra.setColor(0xFF000000);
    }

    // ---------- Pulo ----------

    // Só pula se estiver no chão (não dá para pular no ar).
    // Devolve true se o pulo começou agora.
    public boolean pular() {
        if (estaNoAr()) {
            return false;
        }
        tempoNoAr = 0f;
        return true;
    }

    public boolean estaNoAr() {
        return tempoNoAr >= 0f;
    }

    // Altura do pulo de 0 (chão) até 1 (ponto mais alto), em forma de arco
    public float getAlturaPulo() {
        if (!estaNoAr()) {
            return 0f;
        }
        return (float) Math.sin(Math.PI * tempoNoAr / DURACAO_PULO);
    }

    // Avança o tempo do pulo. dt = segundos desde o quadro anterior.
    public void atualizar(double dt) {
        if (estaNoAr()) {
            tempoNoAr += (float) dt;
            if (tempoNoAr >= DURACAO_PULO) {
                tempoNoAr = -1f; // voltou ao chão
            }
        }
    }

    // ---------- Desenho ----------
    public void desenhar(Canvas canvas) {
        float altura = getAlturaPulo();

        if (escala < 1f) {
            // caindo no abismo: só a bola, cada vez menor (sem sombra)
            float r = raio * escala;
            canvas.drawCircle(x, y, r, paintCorpo);
            canvas.drawCircle(x, y, r, paintBorda);
            return;
        }

        // A sombra fica no chão e diminui enquanto a bola sobe
        float tamanhoSombra = raio * (1f - 0.35f * altura);
        paintSombra.setAlpha((int) (90 * (1f - 0.5f * altura)));
        canvas.drawOval(x - tamanhoSombra, y + raio * 0.55f,
                x + tamanhoSombra, y + raio * 0.55f + tamanhoSombra * 0.6f, paintSombra);

        // No ar, a bola fica maior e um pouco mais para cima: parece que está pulando
        float raioDesenho = raio * (1f + 0.4f * altura);
        float yDesenho = y - raio * 0.9f * altura;

        canvas.drawCircle(x, yDesenho, raioDesenho, paintCorpo);
        canvas.drawCircle(x, yDesenho, raioDesenho, paintBorda);
        // brilho pequeno no canto de cima, para parecer uma esfera
        canvas.drawCircle(x - raioDesenho * 0.35f, yDesenho - raioDesenho * 0.35f,
                raioDesenho * 0.28f, paintBrilho);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getRaio() { return raio; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setEscala(float escala) { this.escala = escala; }
}
