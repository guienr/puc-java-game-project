package com.roguelike.controller;

import com.roguelike.model.Base;
import com.roguelike.model.ContextoBatalha;
import com.roguelike.model.Inimigo;
import com.roguelike.model.Jogador;

import java.util.function.Consumer;
import java.util.function.Supplier;

// Regras de uma luta entre o herói e um inimigo. Não monta nenhuma tela:
// avisa a Main pelos callbacks (aoVencer, aoPerder, aoAtualizarUI).
public class Batalha implements ContextoBatalha {

    // posição do último inimigo na fila (Boss 3 - Fase 2)
    private static final int ULTIMO_INIMIGO = 9;
    // progresso mínimo (inimigos derrotados) para liberar as habilidades 3 e 4
    private static final int PROGRESSO_HAB3 = 2; // depois do Boss 1
    private static final int PROGRESSO_HAB4 = 5; // depois do Boss 2

    private static final String SEM_MP = "[!] MP insuficiente para usar esta habilidade!";

    private Jogador j;
    private Inimigo i;
    private int progresso;

    private int turno = 1;
    private String mensagem;

    private Consumer<String> aoVencer; // recebe o item ganho (null se não ganhou)
    private Runnable aoPerder;
    private Runnable aoAtualizarUI;

    public Batalha(Jogador jogador, Inimigo inimigo, int progresso,
                   Consumer<String> aoVencer, Runnable aoPerder, Runnable aoAtualizarUI) {
        this.j = jogador;
        this.i = inimigo;
        this.progresso = progresso;
        this.aoVencer = aoVencer;
        this.aoPerder = aoPerder;
        this.aoAtualizarUI = aoAtualizarUI;
        this.mensagem = "Batalha contra " + i.getNome() + " iniciada!";
        j.aoIniciarLuta();
    }

    // ================= Ações do jogador (chamadas pela Main) =================

    public void atacar() {
        j.aoIniciarAcao();
        int atk = j.getATK();
        rodada(() -> golpe(atk));
    }

    public void usarHabilidade(int opcao) {
        j.aoIniciarAcao();

        if (opcao == 3 && progresso < PROGRESSO_HAB3) {
            acaoSemTurno("[!] Habilidade 3 bloqueada! Derrote o Boss 1 para desbloquear.");
            return;
        }
        if (opcao == 4 && progresso < PROGRESSO_HAB4) {
            acaoSemTurno("[!] Habilidade 4 bloqueada! Derrote o Boss 2 para desbloquear.");
            return;
        }

        // Polimorfismo: cada classe (Guerreiro, Ladino, Mago) sabe executar suas habilidades
        j.usarHabilidade(opcao, this);
    }

    public void usarItem(int opcao) {
        j.aoIniciarAcao();

        if (opcao == 1) {
            if (!j.verificaPocHP()) {
                acaoSemTurno("[!] Não possui Poções de HP!");
            } else if (j.getHP() >= j.getHPMax()) {
                acaoSemTurno("[!] Não é possível usar a Poção de HP pois a vida já está cheia!");
            } else {
                rodada(() -> {
                    j.usaPocHP();
                    return j.getNome() + " usou Poção de HP e curou " + Jogador.CURA_POCAO_HP + " de HP!";
                });
            }
        } else if (opcao == 2) {
            if (!j.verificaPocMP()) {
                acaoSemTurno("[!] Não possui Poções de MP!");
            } else if (j.getMP() >= j.getMPMax()) {
                acaoSemTurno("[!] Não é possível usar a Poção de MP pois a mana já está cheia!");
            } else {
                rodada(() -> {
                    j.usaPocMP();
                    return j.getNome() + " usou Poção de MP e recuperou " + Jogador.MP_POCAO_MP + " de MP!";
                });
            }
        } else if (opcao == 3) {
            if (!j.verificaBomba()) {
                acaoSemTurno("[!] Não possui Bombas!");
            } else {
                // A Bomba atordoa: causa dano fixo e o inimigo perde o turno (não revida)
                j.usaBomba();
                j.consumirAcaoExtra();
                i.receberDano(Jogador.DANO_BOMBA);
                terminarTurno(j.getNome() + " usou Bomba!\n" + i.getNome() + " recebeu "
                        + Jogador.DANO_BOMBA + " de dano e perdeu o turno!");
            }
        }
    }

    // ================= Regras da rodada (ContextoBatalha) =================

    // Rodada padrão: quem tiver mais velocidade age primeiro (empate favorece o jogador).
    // Com uma ação extra (Ataque Duplo do Ladino), o jogador age primeiro e o inimigo não revida.
    @Override
    public void rodada(Supplier<String> acaoJogador) {
        boolean acaoExtra = j.temAcaoExtra();

        if (acaoExtra || j.getVelocidade() >= i.getVelocidade()) {
            String textoJogador = acaoJogador.get();
            if (!i.Vivo()) {
                acaoSemTurno(textoJogador);
            } else if (acaoExtra) {
                j.consumirAcaoExtra();
                acaoSemTurno(textoJogador + " (Ação extra consumida)");
            } else {
                terminarTurno(textoJogador + "\n" + inimigoAtaca());
            }
        } else {
            String textoInimigo = inimigoAtaca();
            if (!j.Vivo()) {
                acaoSemTurno(textoInimigo);
            } else {
                terminarTurno(textoInimigo + "\n" + acaoJogador.get());
            }
        }
    }

    @Override
    public boolean temMP(int custo) {
        if (j.getMP() >= custo) return true;
        acaoSemTurno(SEM_MP);
        return false;
    }

    // Chefes dão dano dobrado a cada 3 turnos.
    @Override
    public int danoDoInimigo() {
        return i.atkEspecial(turno) ? i.getATK() * 2 : i.getATK();
    }

    @Override
    public String inimigoAtaca() {
        int dano = danoDoInimigo();
        j.receberDano(dano);
        return textoDano(j, dano);
    }

    @Override
    public String golpe(int dano) {
        i.receberDano(dano);
        return textoDano(i, dano);
    }

    private String textoDano(Base alvo, int dano) {
        return alvo.getNome() + " recebeu " + dano + " de dano!";
    }

    @Override
    public void terminarTurno(String texto) {
        mensagem = texto;
        j.aoTerminarTurno();
        turno++;
        verificarFimDaLuta();
    }

    @Override
    public void acaoSemTurno(String texto) {
        mensagem = texto;
        verificarFimDaLuta();
    }

    private void verificarFimDaLuta() {
        if (!i.Vivo()) {
            j.aoVencerLuta();
            // Não ganha item ao derrotar o último inimigo (Boss 3 - Fase 2)
            String itemGanho = (progresso >= ULTIMO_INIMIGO) ? null : j.ganharItemAleatorio();
            mensagem += "\n" + i.getNome() + " foi derrotado!";
            aoAtualizarUI.run();
            aoVencer.accept(itemGanho);
        } else if (!j.Vivo()) {
            aoAtualizarUI.run();
            aoPerder.run();
        } else {
            aoAtualizarUI.run();
        }
    }

    // ================= Consultas =================

    @Override public Inimigo getInimigo() { return i; }
    @Override public int getTurno() { return turno; }
    public String getMensagem() { return mensagem; }

    public static String[] getNomesItens(Jogador j) {
        return new String[]{
            "Poção HP (+" + Jogador.CURA_POCAO_HP + " HP) [" + j.getPocaoHP() + "]",
            "Poção MP (+" + Jogador.MP_POCAO_MP + " MP) [" + j.getPocaoMP() + "]",
            "Bomba (" + Jogador.DANO_BOMBA + " Dano) [" + j.getBomba() + "]"
        };
    }
}
