package br.edu.uemg.cubix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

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
    private float velocidadeChao;   // em pixels por segundo (os blocos andam junto com o chão)
    private float velocidadeBase;   // velocidade do chão na fase 1
    // Até 1,6 vez a velocidade da fase 1, o jogo acelera 5% por fase.
    // Depois disso acelera só 2% por fase, até o limite de 2 vezes.
    private static final float VELOCIDADE_ACELERACAO_LENTA = 1.6f;
    private static final float VELOCIDADE_MAXIMA = 2.0f;

    // ---------- Som e vibração ----------
    private final Sons sons;
    private final Vibrator vibrador;
    private boolean encostandoAntes; // a bola já estava encostada em um bloco no quadro anterior?

    // ---------- Elementos do jogo ----------
    private Bola bola;
    private float velocidadeBola;
    private float velocidadeBolaBase; // velocidade da bola na fase 1

    // ---------- Blocos ----------
    private final List<Onda> ondas = new ArrayList<>();
    private final Random random = new Random();
    private float distanciaAteProximaOnda; // quanto o chão ainda anda até nascer a próxima onda

    // ---------- Pontuação e fases ----------
    // Quantas ondas é preciso passar em cada fase. Da fase 3 em diante, sempre 25.
    private static final int[] ONDAS_POR_FASE = {10, 15, 25};
    private int fase;
    private int ondasNaFase;      // ondas já passadas nesta fase
    private int pontos;
    private float tempoAvisoFase; // por quanto tempo ainda mostrar o aviso "FASE X!"

    // ---------- Estado do jogo ----------
    private static final int JOGANDO = 0;
    private static final int CAINDO = 1; // a bola está caindo no abismo
    private static final int FIM = 2;    // esperando o toque para jogar de novo
    private static final float DURACAO_QUEDA = 0.6f;
    private volatile int estado;
    private float tempoQueda;
    // O toque acontece na thread da interface, mas quem reinicia é a thread do jogo
    // (assim as duas nunca mexem na lista de ondas ao mesmo tempo)
    private volatile boolean pedidoReiniciar;

    // ---------- Controles ----------
    // Inclinação do celular, de -1 a 1 (vem do acelerômetro, pela GameActivity)
    private volatile float inclinacaoX;
    private volatile float inclinacaoY;
    // Setas do teclado (para jogar no emulador).
    // Enquanto a seta está apertada, a bola anda; soltou, ela para.
    // Ao segurar uma tecla, o emulador não avisa "segurando": ele manda "apertou" e
    // "soltou" juntos, a cada ~30 ms. Por isso a tecla só conta como solta
    // se não for apertada de novo em 60 ms.
    private static final long TOLERANCIA_SOLTAR_MS = 60;
    private static final int ESQUERDA = 0, DIREITA = 1, CIMA = 2, BAIXO = 3;
    private final boolean[] teclaApertada = new boolean[4];
    private final long[] teclaSoltaEm = new long[4];

    // ---------- Pincéis (Paint) ----------
    private final Paint paintPista = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFaixa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAbismo = new Paint();
    private final Paint paintAltoTopo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAltoLateral = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintBaixoTopo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintBaixoLateral = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTextoSuave = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintDestaque = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAviso = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintCobertura = new Paint();
    private final int corFundo;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Avisa que esta classe quer saber quando a superfície for criada/destruída
        getHolder().addCallback(this);

        sons = new Sons(context);
        vibrador = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);

        corFundo = context.getColor(R.color.fundo);
        paintPista.setColor(context.getColor(R.color.pista));
        paintFaixa.setColor(context.getColor(R.color.faixa_chao));
        paintAbismo.setColor(context.getColor(R.color.abismo));
        paintAltoTopo.setColor(context.getColor(R.color.bloco_alto));
        paintAltoLateral.setColor(context.getColor(R.color.bloco_alto_lateral));
        paintBaixoTopo.setColor(context.getColor(R.color.bloco_baixo));
        paintBaixoLateral.setColor(context.getColor(R.color.bloco_baixo_lateral));
        paintTexto.setColor(context.getColor(R.color.texto));
        paintTextoSuave.setColor(context.getColor(R.color.texto_suave));
        paintDestaque.setColor(context.getColor(R.color.bloco_alto));
        paintDestaque.setTypeface(Typeface.DEFAULT_BOLD);
        paintAviso.setColor(context.getColor(R.color.bloco_alto));
        paintAviso.setTypeface(Typeface.DEFAULT_BOLD);
        paintAviso.setTextAlign(Paint.Align.CENTER);
        paintCobertura.setColor(context.getColor(R.color.cobertura));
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
        // na fase 1, o chão (e os blocos) atravessam a pista em uns 3 segundos
        velocidadeBase = pista.height() * 0.35f;

        velocidadeBolaBase = pista.width() * 0.9f; // atravessa a pista em pouco mais de 1 segundo

        // tamanhos dos textos, proporcionais à largura da tela
        paintTexto.setTextSize(w * 0.045f);
        paintTextoSuave.setTextSize(w * 0.045f);
        paintDestaque.setTextSize(w * 0.05f);
        paintAviso.setTextSize(w * 0.11f);

        reiniciar();
    }

    // Começa (ou recomeça) uma partida do zero: fase 1, sem pontos, bola no lugar inicial
    private void reiniciar() {
        ondas.clear();
        fase = 1;
        ondasNaFase = 0;
        pontos = 0;
        estado = JOGANDO;
        tempoQueda = 0f;
        encostandoAntes = false;
        velocidadeChao = velocidadeBase;
        velocidadeBola = velocidadeBolaBase;
        distanciaAteProximaOnda = larguraColuna * 2; // um respiro antes da primeira onda
        tempoAvisoFase = 1.5f;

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

        if (pedidoReiniciar) {
            pedidoReiniciar = false;
            reiniciar();
        }
        if (tempoAvisoFase > 0) {
            tempoAvisoFase -= (float) dt;
        }

        if (estado == FIM) {
            return; // jogo parado, esperando o toque
        }
        if (estado == CAINDO) {
            atualizarQueda(dt);
            return;
        }

        float dy = (float) (velocidadeChao * dt); // quanto o chão anda neste quadro
        deslocamentoChao += dy;
        if (deslocamentoChao >= larguraColuna) {
            deslocamentoChao -= larguraColuna; // volta para não crescer para sempre
        }

        moverOndas(dy);
        moverBola(dt);
        bola.atualizar(dt); // avança o pulo
        resolverColisoes();
        contarOndas();

        // Um bloco empurrou a bola para fora da pista, pela borda de baixo: ela cai
        if (bola.getY() > pista.bottom) {
            estado = CAINDO;
            tempoQueda = 0f;
            sons.queda();
            vibrar(400);
        }
    }

    // A bola encolhe até sumir no abismo
    private void atualizarQueda(double dt) {
        tempoQueda += (float) dt;
        bola.setEscala(Math.max(0f, 1f - tempoQueda / DURACAO_QUEDA));
        if (tempoQueda >= DURACAO_QUEDA) {
            estado = FIM;
        }
    }

    // ---------- Ondas de blocos ----------

    private void moverOndas(float dy) {
        for (Onda onda : ondas) {
            onda.descer(dy);
        }

        // apaga as ondas que já saíram da pista por baixo
        Iterator<Onda> it = ondas.iterator();
        while (it.hasNext()) {
            if (it.next().getTopo() > pista.bottom) {
                it.remove();
            }
        }

        // hora de nascer uma onda nova lá em cima?
        distanciaAteProximaOnda -= dy;
        if (distanciaAteProximaOnda <= 0) {
            String[] padrao = Padroes.sortear(fase, random);
            ondas.add(new Onda(padrao, pista.left, pista.top, larguraColuna));
            distanciaAteProximaOnda = (padrao.length + espacoEntreOndas()) * larguraColuna;
        }
    }

    // Espaço vazio entre uma onda e a próxima, em linhas. Diminui nas fases mais difíceis.
    private float espacoEntreOndas() {
        if (fase == 1) return 4.0f;
        if (fase == 2) return 3.5f;
        return 3.0f;
    }

    // Uma onda conta ponto quando passa inteira pela bola
    private void contarOndas() {
        for (Onda onda : ondas) {
            if (!onda.foiContada() && onda.getTopo() > bola.getY() + bola.getRaio()) {
                onda.marcarContada();
                pontos++;
                ondasNaFase++;
                if (ondasNaFase >= ondasParaPassar()) {
                    proximaFase();
                    sons.fase();
                } else {
                    sons.ponto();
                }
            }
        }
    }

    private int ondasParaPassar() {
        return ONDAS_POR_FASE[Math.min(fase, ONDAS_POR_FASE.length) - 1];
    }

    // Fases 2 e 3: +20% de velocidade. Depois da 3: +5% por fase até 1,6 vez
    // a velocidade da fase 1, e daí em diante +2% por fase, até 2 vezes.
    // A bola acelera junto com o chão: assim sempre dá tempo de desviar.
    private void proximaFase() {
        fase++;
        ondasNaFase = 0;
        tempoAvisoFase = 1.5f;

        float aumento;
        if (fase <= 3) {
            aumento = 1.2f;
        } else if (velocidadeChao < velocidadeBase * VELOCIDADE_ACELERACAO_LENTA) {
            aumento = 1.05f;
        } else {
            aumento = 1.02f;
        }
        float novaVelocidade = Math.min(velocidadeChao * aumento, velocidadeBase * VELOCIDADE_MAXIMA);
        float fator = novaVelocidade / velocidadeChao;
        velocidadeChao = novaVelocidade;
        velocidadeBola *= fator;
    }

    // ---------- Colisão ----------

    // Se a bola encosta em um bloco, o bloco a empurra para fora.
    // No ar, a bola passa por cima dos blocos baixos (e ganha 1 ponto extra).
    private void resolverColisoes() {
        float r = bola.getRaio();
        boolean encostando = false;
        for (Onda onda : ondas) {
            for (Bloco bloco : onda.getBlocos()) {
                RectF area = bloco.getArea();
                if (!encostando(area, bola.getX(), bola.getY(), r)) {
                    continue;
                }
                if (bloco.getTipo() == Bloco.BAIXO && bola.estaNoAr()) {
                    if (!bloco.foiPulado()) {
                        bloco.marcarPulado();
                        pontos++;
                        sons.bonus();
                    }
                    continue;
                }
                empurrar(area, r);
                encostando = true;
            }
        }

        // Som e vibração só no momento da batida, e não o tempo todo
        // enquanto o bloco continua empurrando a bola
        if (encostando && !encostandoAntes) {
            sons.batida();
            vibrar(40);
        }
        encostandoAntes = encostando;
    }

    // Vibra o celular por alguns milissegundos.
    // A partir do Android 8 (API 26) o jeito certo é com VibrationEffect.
    private void vibrar(long milissegundos) {
        if (vibrador == null || !vibrador.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrador.vibrate(VibrationEffect.createOneShot(milissegundos, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrador.vibrate(milissegundos);
        }
    }

    // Libera os sons da memória. Chamado pela GameActivity quando a tela é fechada.
    public void liberarRecursos() {
        sons.liberar();
    }

    // A bola (círculo) encosta no bloco (retângulo)?
    // Acha o ponto do retângulo mais perto do centro da bola e mede a distância.
    private static boolean encostando(RectF area, float cx, float cy, float r) {
        float px = Math.max(area.left, Math.min(cx, area.right));
        float py = Math.max(area.top, Math.min(cy, area.bottom));
        float dx = cx - px;
        float dy = cy - py;
        return dx * dx + dy * dy < r * r;
    }

    // Tira a bola de dentro do bloco, empurrando-a para longe dele
    private void empurrar(RectF area, float r) {
        float cx = bola.getX();
        float cy = bola.getY();
        float px = Math.max(area.left, Math.min(cx, area.right));
        float py = Math.max(area.top, Math.min(cy, area.bottom));
        float dx = cx - px;
        float dy = cy - py;
        float distancia = (float) Math.sqrt(dx * dx + dy * dy);

        if (distancia > 0.001f) {
            // afasta a bola até ela só encostar na borda do bloco
            cx = px + dx / distancia * r;
            cy = py + dy / distancia * r;
        } else {
            // o centro da bola ficou dentro do bloco: empurra para baixo, que é para onde o bloco anda
            cy = area.bottom + r;
        }

        // A bola não atravessa as paredes laterais. Se ficar presa entre o bloco
        // e a parede, o bloco a empurra para baixo.
        float xNaPista = Math.max(pista.left + r, Math.min(pista.right - r, cx));
        if (xNaPista != cx) {
            cx = xNaPista;
            if (encostando(area, cx, cy, r)) {
                cy = area.bottom + r;
            }
        }

        bola.setX(cx);
        bola.setY(cy);
    }

    // Move a bola conforme o teclado (se alguma seta estiver apertada) ou a inclinação
    private void moverBola(double dt) {
        float direcaoX;
        float direcaoY;
        long agora = System.currentTimeMillis();
        boolean esquerda = teclaAtiva(ESQUERDA, agora);
        boolean direita = teclaAtiva(DIREITA, agora);
        boolean cima = teclaAtiva(CIMA, agora);
        boolean baixo = teclaAtiva(BAIXO, agora);

        if (esquerda || direita || cima || baixo) {
            direcaoX = (direita ? 1 : 0) - (esquerda ? 1 : 0);
            direcaoY = (baixo ? 1 : 0) - (cima ? 1 : 0);
        } else {
            direcaoX = inclinacaoX;
            direcaoY = inclinacaoY;
        }

        float maximoNoQuadro = (float) (velocidadeBola * dt); // o máximo que a bola anda neste quadro
        float dx = direcaoX * maximoNoQuadro;
        float dy = direcaoY * maximoNoQuadro;

        float novoX = bola.getX() + dx;
        float novoY = bola.getY() + dy;

        // As laterais da pista são paredes: a bola não sai por elas
        float r = bola.getRaio();
        novoX = Math.max(pista.left + r, Math.min(pista.right - r, novoX));
        // Sozinha, a bola também não passa do topo nem da borda de baixo.
        // Só um bloco consegue empurrá-la para fora (e aí ela cai).
        float limiteBaixo = Math.max(pista.bottom - r, bola.getY());
        novoY = Math.max(pista.top + r, Math.min(limiteBaixo, novoY));

        bola.setX(novoX);
        bola.setY(novoY);
    }

    // ---------- Entradas (chamadas pela GameActivity e pelo toque) ----------

    public void setInclinacao(float x, float y) {
        inclinacaoX = x;
        inclinacaoY = y;
    }

    // A seta conta como apertada se está apertada agora ou foi solta há menos de 60 ms
    private boolean teclaAtiva(int seta, long agora) {
        return teclaApertada[seta] || agora - teclaSoltaEm[seta] < TOLERANCIA_SOLTAR_MS;
    }

    private void registrarSeta(int seta, boolean apertada) {
        teclaApertada[seta] = apertada;
        if (!apertada) {
            teclaSoltaEm[seta] = System.currentTimeMillis();
        }
    }

    // Recebe uma tecla apertada ou solta. Devolve true se for uma tecla do jogo.
    public boolean tecla(int keyCode, boolean apertada) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:  registrarSeta(ESQUERDA, apertada); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: registrarSeta(DIREITA, apertada);  return true;
            case KeyEvent.KEYCODE_DPAD_UP:    registrarSeta(CIMA, apertada);     return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:  registrarSeta(BAIXO, apertada);    return true;
            case KeyEvent.KEYCODE_SPACE:
                if (apertada) {
                    tocou();
                }
                return true;
            default:
                return false;
        }
    }

    // Tocar na tela faz a bola pular
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            tocou();
        }
        return true; // consumimos o toque
    }

    // Toque (ou barra de espaço): pula durante o jogo, ou recomeça depois de cair
    private void tocou() {
        if (bola == null) return;
        if (estado == FIM) {
            pedidoReiniciar = true;
        } else if (estado == JOGANDO) {
            if (bola.pular()) {
                sons.pulo();
            }
        }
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

        // blocos: só aparecem dentro da pista (os que estão "nascendo" lá em cima ficam escondidos)
        canvas.save();
        canvas.clipRect(pista);
        for (Onda onda : ondas) {
            for (Bloco bloco : onda.getBlocos()) {
                if (bloco.getTipo() == Bloco.ALTO) {
                    bloco.desenhar(canvas, paintAltoTopo, paintAltoLateral);
                } else {
                    bloco.desenhar(canvas, paintBaixoTopo, paintBaixoLateral);
                }
            }
        }
        canvas.restore();

        // a bola por último, para ficar por cima dos blocos quando pula
        bola.desenhar(canvas);

        desenharPlacar(canvas);
        if (estado == JOGANDO && tempoAvisoFase > 0) {
            desenharAvisoFase(canvas);
        }
        if (estado == FIM) {
            desenharFim(canvas);
        }
    }

    // Placar no topo: fase, ondas da fase, pontos e barra de progresso
    private void desenharPlacar(Canvas canvas) {
        float yTexto = pista.top * 0.55f;

        paintTextoSuave.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(getContext().getString(R.string.hud_fase, fase),
                pista.left, yTexto, paintTextoSuave);

        paintTexto.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(getContext().getString(R.string.hud_wave, ondasNaFase, ondasParaPassar()),
                pista.centerX(), yTexto, paintTexto);

        paintDestaque.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(getContext().getString(R.string.hud_pontos, pontos),
                pista.right, yTexto, paintDestaque);

        // barra de progresso da fase
        float yBarra = pista.top * 0.72f;
        float alturaBarra = pista.top * 0.08f;
        float progresso = (float) ondasNaFase / ondasParaPassar();
        canvas.drawRect(pista.left, yBarra, pista.right, yBarra + alturaBarra, paintPista);
        canvas.drawRect(pista.left, yBarra, pista.left + pista.width() * progresso,
                yBarra + alturaBarra, paintDestaque);
    }

    // "FASE 2!" no meio da tela, sumindo aos poucos no final
    private void desenharAvisoFase(Canvas canvas) {
        float opacidade = Math.min(1f, tempoAvisoFase / 0.5f);
        paintAviso.setAlpha((int) (255 * opacidade));
        canvas.drawText(getContext().getString(R.string.aviso_fase, fase),
                pista.centerX(), pista.top + pista.height() * 0.35f, paintAviso);
        paintAviso.setAlpha(255);
    }

    // Tela escura por cima do jogo, com o resultado
    private void desenharFim(Canvas canvas) {
        canvas.drawRect(0, 0, larguraTela, alturaTela, paintCobertura);
        float centroX = larguraTela / 2f;
        float y = alturaTela * 0.42f;

        canvas.drawText(getContext().getString(R.string.fim_titulo), centroX, y, paintAviso);

        paintTexto.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(getContext().getString(R.string.fim_resumo, pontos, fase),
                centroX, y + larguraTela * 0.12f, paintTexto);

        paintTextoSuave.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(getContext().getString(R.string.fim_toque),
                centroX, y + larguraTela * 0.22f, paintTextoSuave);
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
