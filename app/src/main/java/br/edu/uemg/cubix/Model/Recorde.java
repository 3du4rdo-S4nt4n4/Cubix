package br.edu.uemg.cubix.Model;

/**
 * Um recorde do ranking: quem jogou, quantos pontos fez,
 * até qual fase chegou e quando.
 */
public class Recorde {

    private long id;
    private String nome;
    private int pontos;
    private int fase;
    private long data; // momento em que o recorde foi feito (System.currentTimeMillis)

    public Recorde() {
    }

    public Recorde(String nome, int pontos, int fase, long data) {
        this.nome = nome;
        this.pontos = pontos;
        this.fase = fase;
        this.data = data;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getPontos() { return pontos; }
    public void setPontos(int pontos) { this.pontos = pontos; }

    public int getFase() { return fase; }
    public void setFase(int fase) { this.fase = fase; }

    public long getData() { return data; }
    public void setData(long data) { this.data = data; }
}
