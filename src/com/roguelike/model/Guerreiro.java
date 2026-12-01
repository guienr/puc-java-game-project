package com.roguelike.model;

import java.util.List;

public class Guerreiro extends Jogador {

    // Grito de Guerra: vale 5 ao ativar, cai 1 por turno. Em 4 o bônus entra, em 0 ele sai.
    private int contadorGrito = -1;

    public Guerreiro(String nome) {
        super(nome, 150, 20, 11, 5);
    }

    @Override public String getNomeClasse() { return "Guerreiro"; }
    @Override public String getArquivoToken() { return "token_heroi_guerreiro.png"; }
    @Override public String getArquivoPortrait() { return "portrait_heroi_guerreiro.png"; }

    @Override
    public String[] getNomesHabilidades() {
        return new String[]{"Golpe Pesado (5 MP)", "Defesa Ferro (6 MP)", "Grito Guerra (8 MP)", "Inv Final (15 MP)"};
    }

    @Override
    public String getResumoHabilidades() {
        return " Hab 1: Golpe Pesado (1.5x) | Hab 2: Defesa de Ferro (Metade dano + Contra-ataque) \n" +
               " Hab 3: Grito de Guerra (+5 ATK) | Hab 4: Investida Final (2.5x) ";
    }

    @Override
    public void usarHabilidade(int opcao, ContextoBatalha b) {
        Inimigo i = b.getInimigo();
        int atk = getATK();
        switch (opcao) {
            case 1 -> { // Golpe Pesado
                if (!b.temMP(5)) return;
                b.rodada(() -> {
                    perdeMP(5);
                    return b.golpe((int) (atk * 1.5));
                });
            }
            case 2 -> { // Defesa de Ferro: recebe dano reduzido e contra-ataca
                if (!b.temMP(6)) return;
                int danoNormal = b.danoDoInimigo();
                int danoRecebido = i.atkEspecial(b.getTurno()) ? i.getATK() / 2 : i.getATK() / 4;
                receberDano(danoRecebido);
                String defesa = getNome() + " defendeu " + (danoNormal - danoRecebido)
                        + " de dano e recebeu " + danoRecebido + " de dano!";
                if (!Vivo()) {
                    b.acaoSemTurno(defesa);
                    return;
                }
                perdeMP(6);
                b.terminarTurno(defesa + "\n" + b.golpe(atk));
            }
            case 3 -> { // Grito de Guerra: +5 ATK por 3 turnos
                if (!b.temMP(8)) return;
                if (contadorGrito > 0) {
                    b.acaoSemTurno("[!] Habilidade indisponível no momento!");
                    return;
                }
                contadorGrito = 5;
                perdeMP(8);
                b.terminarTurno("Grito de Guerra ativado! O ATK foi aumentado em +5 por 3 turnos.\n" + b.inimigoAtaca());
            }
            case 4 -> { // Investida Final: 2.5x de dano e cura o valor do ATK
                if (!b.temMP(15)) return;
                b.rodada(() -> {
                    perdeMP(15);
                    curar(atk);
                    return b.golpe((int) (atk * 2.5)) + "\n" + getNome() + " curou " + atk + " de HP!";
                });
            }
        }
    }

    @Override
    public void aoIniciarLuta() {
        contadorGrito = -1;
    }

    // Aplica (ou remove) o bônus do Grito de Guerra no começo de cada ação.
    @Override
    public void aoIniciarAcao() {
        if (contadorGrito == 4) {
            melhoraATK(5);
            contadorGrito--;
        }
        if (contadorGrito == 0) {
            melhoraATK(-5);
            contadorGrito--;
        }
    }

    @Override
    public void aoTerminarTurno() {
        contadorGrito--;
    }

    // Se a luta acabar com o Grito de Guerra ativo, remove o bônus temporário.
    @Override
    public void aoVencerLuta() {
        if (contadorGrito >= 0 && contadorGrito < 4) {
            melhoraATK(-5);
        }
    }

    @Override
    public List<PowerUp> getPowerUpsDaClasse() {
        return List.of(
            new PowerUp("G1", "Titã de Aço", "+50 HP Máx, +4 ATK e Cura Total", p -> {
                p.melhoraHPM(50);
                p.melhoraATK(4);
                p.curar(9999);
            }),
            new PowerUp("G2", "Sangue Fervendo", "+6 ATK e +5 Velocidade", p -> {
                p.melhoraATK(6);
                p.melhoraSPD(5);
            }),
            new PowerUp("G3", "Investida Brutal", "+14 ATK e -5 MP Máx", p -> {
                // -5 mantém o MP máx base (20) em 15, o custo da Investida Final
                p.melhoraATK(14);
                p.melhoraMPM(-5);
                p.perdeMP(5);
            })
        );
    }
}
