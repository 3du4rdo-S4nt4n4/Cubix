package br.edu.uemg.cubix;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * A bola controlada pelo jogador.
 * Guarda a posição (x, y), o raio e os pincéis (Paint) usados para desenhá-la.
 */
public class Bola {

    private float x;
    private float y;
    private final float raio;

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
        paintSombra.setAlpha(90);
    }

    public void desenhar(Canvas canvas) {
        // sombra no chão, embaixo da bola
        canvas.drawOval(x - raio, y + raio * 0.55f, x + raio, y + raio * 1.15f, paintSombra);
        // corpo e contorno
        canvas.drawCircle(x, y, raio, paintCorpo);
        canvas.drawCircle(x, y, raio, paintBorda);
        // brilho pequeno no canto de cima, para parecer uma esfera
        canvas.drawCircle(x - raio * 0.35f, y - raio * 0.35f, raio * 0.28f, paintBrilho);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getRaio() { return raio; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
}
