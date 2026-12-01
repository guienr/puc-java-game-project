package com.roguelike.model;

import java.util.List;

public class Ladino extends Jogador {

    // Estados do Ataque Duplo (pode ser usado uma vez por luta)
    private static final int ATAQUE_DUPLO_DISPONIVEL = -1;
    private static final int ATAQUE_DUPLO_USADO = 0;
    private static final int ATAQUE_DUPLO_ATIVO = 1; // a próxima ação é extra (o inimigo não revida)

    private int ataqueDuplo = ATAQUE_DUPLO_DISPONIVEL;
    private int turnoGolpeSujo = -10; // turno em que o Golpe Sujo foi usado pela última vez

    public Ladino(String nome) {
        super(nome, 70, 25, 16, 9);
    }

    @Override public String getNomeClasse() { return "Ladino"; }
    @Override public String getArquivoToken() { return "token_heroi_ladino.png"; }
    @Override public String getArquivoPortrait() { return "portrait_heroi_ladino.png"; }

    @Override
    public String[] getNomesHabilidades() {
        return new String[]{"Ataque Duplo (5 MP)", "Golpe Sujo (6 MP)", "Roubo de Vida (8 MP)", "Atq Furtivo (14 MP)"};
    }

    @Override
    public String getResumoHabilidades() {
        return " Hab 1: Ataque Duplo (2 ações) | Hab 2: Golpe Sujo (1.5x + Pula turno inimigo) \n" +
               " Hab 3: Roubo de Vida (Dano + Cura) | Hab 4: Ataque Furtivo (3x) ";
    }

    @Override
    public void usarHabilidade(int opcao, ContextoBatalha b) {
        Inimigo i = b.getInimigo();
        int atk = getATK();
        switch (opcao) {
            case 1 -> { // Ataque Duplo: a próxima ação não sofre contra-ataque
                if (!b.temMP(5)) return;
                if (ataqueDuplo != ATAQUE_DUPLO_DISPONIVEL) {
                    b.acaoSemTurno("[!] Habilidade indisponível no momento!");
                    return;
                }
                ataqueDuplo = ATAQUE_DUPLO_ATIVO;
                perdeMP(5);
                b.acaoSemTurno("Ataque Duplo ativado! " + getNome() + " possui duas ações neste turno.");
            }
            case 2 -> { // Golpe Sujo: 1.5x de dano e o inimigo perde o turno
                if (!b.temMP(6)) return;
                if (b.getTurno() == turnoGolpeSujo + 1) {
                    b.acaoSemTurno("[!] Golpe Sujo não pode ser usado dois turnos seguidos!");
                    return;
                }
                int dano = (int) (atk * 1.5);
                i.receberDano(dano);
                perdeMP(6);
                turnoGolpeSujo = b.getTurno();
                consumirAcaoExtra();
                b.terminarTurno(i.getNome() + " recebeu " + dano + " de dano e perdeu o turno!");
            }
            case 3 -> { // Roubo de Vida
                if (!b.temMP(8)) return;
                b.rodada(() -> {
                    perdeMP(8);
                    curar(atk);
                    return getNome() + " curou " + atk + " de HP e " + b.golpe(atk);
                });
            }
            case 4 -> { // Ataque Furtivo: 3x de dano
                if (!b.temMP(14)) return;
                b.rodada(() -> {
                    perdeMP(14);
                    return b.golpe(atk * 3);
                });
            }
        }
    }

    @Override
    public void aoIniciarLuta() {
        ataqueDuplo = ATAQUE_DUPLO_DISPONIVEL;
        turnoGolpeSujo = -10;
    }

    @Override
    public boolean temAcaoExtra() {
        return ataqueDuplo == ATAQUE_DUPLO_ATIVO;
    }

    @Override
    public void consumirAcaoExtra() {
        if (ataqueDuplo == ATAQUE_DUPLO_ATIVO) {
            ataqueDuplo = ATAQUE_DUPLO_USADO;
        }
    }

    @Override
    public List<PowerUp> getPowerUpsDaClasse() {
        return List.of(
            new PowerUp("L1", "Reflexos Sobrenaturais", "+8 Velocidade e +3 ATK", p -> {
                p.melhoraSPD(8);
                p.melhoraATK(3);
            }),
            new PowerUp("L2", "Assassino Letal", "+7 ATK e +20 MP Máx", p -> {
                p.melhoraATK(7);
                p.melhoraMPM(20);
                p.recuperarMP(20);
            }),
            new PowerUp("L3", "Passos do Fantasma", "+5 Velocidade e +35 HP Máx", p -> {
                p.melhoraSPD(5);
                p.melhoraHPM(35);
                p.curar(35);
            })
        );
    }
}
