package br.edu.uemg.cubix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/**
 * A tela onde o jogo é desenhado.
 *
 * Usa SurfaceView (e não uma View comum) porque assim conseguimos desenhar
 * a partir de uma thread separada, o game loop, sem travar a interface.
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    // ---------- Thread do jogo ----------
    private GameThread gameThread;

    // ---------- Medidas da tela (calculadas em onSizeChanged) ----------
    private int larguraTela;
    private int alturaTela;
    private final RectF pista = new RectF(); // retângulo da pista
    private float larguraColuna;             // a pista tem 5 colunas
    public static final int COLUNAS = 5;

    // ---------- Chão andando ----------
    private float deslocamentoChao; // quanto as faixas do chão já desceram
    private float velocidadeChao;   // em pixels por segundo

    // ---------- Elementos do jogo ----------
    private Bola bola;
    private float velocidadeBola;

    // ---------- Controles ----------
    // Inclinação do celular, de -1 a 1 (vem do acelerômetro, pela GameActivity)
    private volatile float inclinacaoX;
    private volatile float inclinacaoY;
    // Setas do teclado (para jogar no emulador).
    // Cada vez que uma seta é apertada, a bola ganha um "passo" para andar
    // (uma coluna). Segurando a seta, os passos se somam e a bola continua andando.
    // Isso funciona bem mesmo com o emulador mandando as teclas de forma irregular.
    private float passoTeclado;          // tamanho de cada passo, em pixels
    private volatile float faltaAndarX, faltaAndarY; // quanto a bola ainda precisa andar pelas setas

    // ---------- Pincéis (Paint) ----------
    private final Paint paintPista = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFaixa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAbismo = new Paint();
    private final int corFundo;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Avisa que esta classe quer saber quando a superfície for criada/destruída
        getHolder().addCallback(this);

        corFundo = context.getColor(R.color.fundo);
        paintPista.setColor(context.getColor(R.color.pista));
        paintFaixa.setColor(context.getColor(R.color.faixa_chao));
        paintAbismo.setColor(context.getColor(R.color.abismo));
    }

    // Chamado quando a View descobre o tamanho dela na tela.
    // Todas as medidas do jogo são proporcionais ao tamanho da tela,
    // assim o jogo fica igual em qualquer celular.
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        larguraTela = w;
        alturaTela = h;

        float margemLateral = w * 0.05f;
        pista.set(margemLateral, h * 0.10f, w - margemLateral, h * 0.90f);
        larguraColuna = pista.width() / COLUNAS;

        paintFaixa.setStrokeWidth(larguraColuna * 0.06f);
        velocidadeChao = h * 0.25f; // o chão percorre 1/4 da tela por segundo

        velocidadeBola = pista.width() * 0.9f; // atravessa a pista em pouco mais de 1 segundo
        passoTeclado = larguraColuna;

        // a bola começa no meio da pista, perto da borda de baixo
        float raio = larguraColuna * 0.32f;
        bola = new Bola(pista.centerX(), pista.bottom - larguraColuna * 1.5f, raio,
                getContext().getColor(R.color.bola),
                getContext().getColor(R.color.bola_borda));
    }

    // ---------- Lógica (chamada a cada quadro pela thread) ----------

    // dt = tempo, em segundos, desde o quadro anterior.
    // Mover usando o tempo deixa a velocidade igual em celulares rápidos e lentos.
    private void atualizar(double dt) {
        if (bola == null) return; // a tela ainda não tem tamanho
        deslocamentoChao += (float) (velocidadeChao * dt);
        if (deslocamentoChao >= larguraColuna) {
            deslocamentoChao -= larguraColuna; // volta para não crescer para sempre
        }

        moverBola(dt);
        bola.atualizar(dt); // avança o pulo
    }

    // Move a bola conforme o teclado (se ainda houver passos para andar) ou a inclinação
    private void moverBola(double dt) {
        float dx;
        float dy;
        float maximoNoQuadro = (float) (velocidadeBola * dt); // o máximo que a bola anda neste quadro

        if (faltaAndarX != 0 || faltaAndarY != 0) {
            // anda um pedaço do que falta, sem passar da velocidade máxima
            dx = limitar(faltaAndarX, maximoNoQuadro);
            dy = limitar(faltaAndarY, maximoNoQuadro);
            faltaAndarX -= dx;
            faltaAndarY -= dy;
        } else {
            dx = inclinacaoX * maximoNoQuadro;
            dy = inclinacaoY * maximoNoQuadro;
        }

        float novoX = bola.getX() + dx;
        float novoY = bola.getY() + dy;

        // As laterais da pista são paredes: a bola não sai por elas
        float r = bola.getRaio();
        novoX = Math.max(pista.left + r, Math.min(pista.right - r, novoX));
        // Sozinha, a bola também não passa do topo nem da borda de baixo.
        // (Só um bloco vai conseguir empurrá-la para fora, no próximo commit.)
        novoY = Math.max(pista.top + r, Math.min(pista.bottom - r, novoY));

        // se bateu na parede, esquece o resto do passo nessa direção
        if (novoX != bola.getX() + dx) faltaAndarX = 0;
        if (novoY != bola.getY() + dy) faltaAndarY = 0;

        bola.setX(novoX);
        bola.setY(novoY);
    }

    // Devolve o valor, mas no máximo "limite" para mais ou para menos
    private static float limitar(float valor, float limite) {
        return Math.max(-limite, Math.min(limite, valor));
    }

    // ---------- Entradas (chamadas pela GameActivity e pelo toque) ----------

    public void setInclinacao(float x, float y) {
        inclinacaoX = x;
        inclinacaoY = y;
    }

    // Soma um passo na direção da seta. O limite de 2 passos evita que a bola
    // continue andando muito tempo depois que o jogador soltou a tecla.
    private void darPasso(float x, float y) {
        faltaAndarX = limitar(faltaAndarX + x * passoTeclado, passoTeclado * 2);
        faltaAndarY = limitar(faltaAndarY + y * passoTeclado, passoTeclado * 2);
    }

    // Recebe uma tecla apertada ou solta. Devolve true se for uma tecla do jogo.
    // As setas só fazem algo quando são apertadas (soltar não muda nada).
    public boolean tecla(int keyCode, boolean apertada) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:  if (apertada) darPasso(-1, 0); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: if (apertada) darPasso(1, 0);  return true;
            case KeyEvent.KEYCODE_DPAD_UP:    if (apertada) darPasso(0, -1); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:  if (apertada) darPasso(0, 1);  return true;
            case KeyEvent.KEYCODE_SPACE:
                if (apertada && bola != null) {
                    bola.pular();
                }
                return true;
            default:
                return false;
        }
    }

    // Tocar na tela faz a bola pular
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && bola != null) {
            bola.pular();
        }
        return true; // consumimos o toque
    }

    // ---------- Desenho (chamado a cada quadro pela thread) ----------
    private void desenhar(Canvas canvas) {
        if (bola == null) return;
        canvas.drawColor(corFundo);

        // abismo: a área embaixo da pista, onde a bola cai
        canvas.drawRect(0, pista.bottom, larguraTela, alturaTela, paintAbismo);

        // pista
        float cantos = larguraColuna * 0.15f;
        canvas.drawRoundRect(pista, cantos, cantos, paintPista);

        // faixas horizontais descendo: dão a sensação de que o chão está andando
        for (float y = pista.top + deslocamentoChao; y < pista.bottom; y += larguraColuna) {
            canvas.drawLine(pista.left, y, pista.right, y, paintFaixa);
        }

        // linhas que separam as 5 colunas
        for (int i = 1; i < COLUNAS; i++) {
            float x = pista.left + i * larguraColuna;
            canvas.drawLine(x, pista.top, x, pista.bottom, paintFaixa);
        }

        bola.desenhar(canvas);
    }

    // ---------- SurfaceHolder.Callback ----------

    // A superfície existe: podemos começar a desenhar, então iniciamos a thread
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        gameThread = new GameThread(holder);
        gameThread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // nada a fazer: as medidas já são tratadas em onSizeChanged
    }

    // A superfície vai sumir (ex.: o app saiu da tela): paramos a thread
    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        gameThread.parar();
        boolean tentarDeNovo = true;
        while (tentarDeNovo) {
            try {
                gameThread.join(); // espera a thread terminar
                tentarDeNovo = false;
            } catch (InterruptedException e) {
                // tenta de novo até a thread terminar
            }
        }
    }

    // ---------- Game loop ----------
    private class GameThread extends Thread {

        private final SurfaceHolder holder;
        private volatile boolean rodando = true;

        GameThread(SurfaceHolder holder) {
            this.holder = holder;
            setName("GameThread");
        }

        void parar() {
            rodando = false;
        }

        @Override
        public void run() {
            long tempoAnterior = System.currentTimeMillis();

            while (rodando) {
                Canvas canvas = null;
                try {
                    // pega o Canvas da superfície com exclusividade
                    canvas = holder.lockCanvas();
                    if (canvas == null) {
                        continue;
                    }
                    synchronized (holder) {
                        long agora = System.currentTimeMillis();
                        double dt = (agora - tempoAnterior) / 1000.0;
                        tempoAnterior = agora;
                        // evita um "pulo" grande se o celular travar por um instante
                        if (dt > 0.05) {
                            dt = 0.05;
                        }
                        atualizar(dt);
                        desenhar(canvas);
                    }
                } finally {
                    // mostra o quadro na tela (sempre, mesmo se der erro)
                    if (canvas != null) {
                        holder.unlockCanvasAndPost(canvas);
                    }
                }
            }
        }
    }
}
