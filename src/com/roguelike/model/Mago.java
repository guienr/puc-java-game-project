package com.roguelike.model;

import java.util.List;

public class Mago extends Jogador {

    public Mago(String nome) {
        super(nome, 65, 60, 14, 6);
    }

    @Override public String getNomeClasse() { return "Mago"; }
    @Override public String getArquivoToken() { return "token_heroi_mago.png"; }
    @Override public String getArquivoPortrait() { return "portrait_heroi_mago.png"; }

    @Override
    public String[] getNomesHabilidades() {
        return new String[]{"Bola de Fogo (8 MP)", "Cura Básica (10 MP)", "Dreno Alma (0 MP)", "Meteoro (20 MP)"};
    }

    @Override
    public String getResumoHabilidades() {
        return " Hab 1: Bola de Fogo (2x) | Hab 2: Cura Básica (+20 HP) \n" +
               " Hab 3: Dreno de Alma (0.5x + 15 MP) | Hab 4: Meteoro (3x) ";
    }

    @Override
    public void usarHabilidade(int opcao, ContextoBatalha b) {
        int atk = getATK();
        switch (opcao) {
            case 1 -> { // Bola de Fogo: 2x de dano
                if (!b.temMP(8)) return;
                b.rodada(() -> {
                    perdeMP(8);
                    return b.golpe(atk * 2);
                });
            }
            case 2 -> { // Cura Básica: +20 HP
                if (!b.temMP(10)) return;
                if (getHP() >= getHPMax()) {
                    b.acaoSemTurno("[!] Não é possível usar Cura Básica pois a vida já está cheia!");
                    return;
                }
                b.rodada(() -> {
                    perdeMP(10);
                    curar(20);
                    return getNome() + " curou 20 de HP!";
                });
            }
            case 3 -> // Dreno de Alma: 0.5x de dano e +15 MP (não custa MP)
                b.rodada(() -> {
                    recuperarMP(15);
                    return getNome() + " recuperou 15 de MP e " + b.golpe((int) (atk * 0.5));
                });
            case 4 -> { // Meteoro: 3x de dano
                if (!b.temMP(20)) return;
                b.rodada(() -> {
                    perdeMP(20);
                    return b.golpe(atk * 3);
                });
            }
        }
    }

    @Override
    public List<PowerUp> getPowerUpsDaClasse() {
        return List.of(
            new PowerUp("M1", "Foco Arcano Absoluto", "+45 MP Máx e Restaura Todo MP", p -> {
                p.melhoraMPM(45);
                p.recuperarMP(9999);
            }),
            new PowerUp("M2", "Sobrecarga Elemental", "+8 ATK e -15 HP Máx", p -> {
                p.melhoraATK(8);
                p.melhoraHPM(-15);
                if (p.getHP() > p.getHPMax()) {
                    p.receberDano(p.getHP() - p.getHPMax());
                }
            }),
            new PowerUp("M3", "Bênção Mana-Vida", "+30 HP Máx, +30 MP Máx e +3 ATK", p -> {
                p.melhoraHPM(30);
                p.curar(30);
                p.melhoraMPM(30);
                p.recuperarMP(30);
                p.melhoraATK(3);
            })
        );
    }
}
