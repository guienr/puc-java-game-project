package com.roguelike.model;

import java.util.function.Supplier;

// O que uma habilidade pode fazer durante a luta. A Batalha implementa esta interface,
// assim as classes do herói usam as regras do combate sem depender do controller.
public interface ContextoBatalha {
    Inimigo getInimigo();
    int getTurno();

    // Retorna false (e mostra o aviso) se o jogador não tiver MP suficiente.
    boolean temMP(int custo);

    // Dano que o inimigo causa neste turno (dobrado no turno especial dos chefes).
    int danoDoInimigo();

    // O jogador causa dano ao inimigo; devolve o texto para a mensagem.
    String golpe(int dano);

    // O inimigo ataca o jogador; devolve o texto para a mensagem.
    String inimigoAtaca();

    // Rodada padrão: quem tiver mais velocidade age primeiro.
    // acaoJogador aplica o efeito da ação e devolve o texto que descreve o que aconteceu.
    void rodada(Supplier<String> acaoJogador);

    // Fim de uma ação que conta como turno (o turno avança).
    void terminarTurno(String texto);

    // Fim de uma ação que não gasta o turno: aviso, ação extra ou golpe final.
    void acaoSemTurno(String texto);
}
