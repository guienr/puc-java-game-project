package com.roguelike.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Herói controlado pelo jogador. Cada classe (Guerreiro, Ladino, Mago) é uma subclasse
// que define seus atributos, habilidades e power-ups especiais.
public abstract class Jogador extends Base {
    // Códigos usados na tela de seleção
    public static final int GUERREIRO = 1;
    public static final int LADINO = 2;
    public static final int MAGO = 3;

    public static final int CURA_POCAO_HP = 40;
    public static final int MP_POCAO_MP = 25;
    public static final int DANO_BOMBA = 25;

    private int pocaohp = 0;
    private int pocaomp = 0;
    private int bomba = 0;

    private Random random = new Random();
    private List<String> powerUpsAdquiridos = new ArrayList<>();
    private int bossesDerrotados = 0;

    public Jogador(String nome, int hp, int mp, int atk, int spd) {
        super(nome, hp, mp, atk, spd);
    }

    // Cria o herói da classe escolhida na tela de seleção.
    public static Jogador criar(int classe, String nome) {
        if (classe == GUERREIRO) return new Guerreiro(nome);
        if (classe == LADINO) return new Ladino(nome);
        return new Mago(nome);
    }

    // ================= Definidos por cada classe =================

    public abstract String getNomeClasse();
    public abstract String getArquivoToken();
    public abstract String getArquivoPortrait();

    // Nomes curtos (com custo de MP) mostrados no menu de habilidades.
    public abstract String[] getNomesHabilidades();

    // Resumo das 4 habilidades mostrado na tela de seleção.
    public abstract String getResumoHabilidades();

    // Os 3 power-ups especiais da classe.
    public abstract List<PowerUp> getPowerUpsDaClasse();

    // Executa a habilidade (1 a 4) usando as regras da batalha.
    public abstract void usarHabilidade(int opcao, ContextoBatalha batalha);

    // ================= Ganchos da batalha (por padrão não fazem nada) =================

    // Chamado quando uma nova luta começa: zera os estados das habilidades.
    public void aoIniciarLuta() {}

    // Chamado antes de cada ação do jogador.
    public void aoIniciarAcao() {}

    // Chamado quando uma ação gasta o turno.
    public void aoTerminarTurno() {}

    // Chamado quando o inimigo é derrotado.
    public void aoVencerLuta() {}

    // true se a próxima ação é extra (o jogador age primeiro e o inimigo não revida).
    public boolean temAcaoExtra() { return false; }

    public void consumirAcaoExtra() {}

    // ================= Inventário =================

    public void ganhaPocHP() { this.pocaohp++; }
    public void ganhaPocMP() { this.pocaomp++; }
    public void ganhaBomba() { this.bomba++; }

    public String ganharItemAleatorio() {
        int sorteio = random.nextInt(3);
        if (sorteio == 0) {
            ganhaPocHP();
            return "Poção de HP";
        } else if (sorteio == 1) {
            ganhaPocMP();
            return "Poção de MP";
        } else {
            ganhaBomba();
            return "Bomba";
        }
    }

    public boolean verificaPocHP() { return this.pocaohp > 0; }
    public void usaPocHP() { this.curar(CURA_POCAO_HP); this.pocaohp--; }

    public boolean verificaPocMP() { return this.pocaomp > 0; }
    public void usaPocMP() { this.recuperarMP(MP_POCAO_MP); this.pocaomp--; }

    public boolean verificaBomba() { return this.bomba > 0; }
    public void usaBomba() { this.bomba--; }

    public int getPocaoHP() { return pocaohp; }
    public int getPocaoMP() { return pocaomp; }
    public int getBomba() { return bomba; }

    // ================= Progresso =================

    public boolean jaPossuiPowerUp(String id) {
        return powerUpsAdquiridos.contains(id);
    }

    public void registrarPowerUp(String id) {
        powerUpsAdquiridos.add(id);
    }

    public int getBossesDerrotados() {
        return bossesDerrotados;
    }

    public void incrementarBossesDerrotados() {
        this.bossesDerrotados++;
    }
}
