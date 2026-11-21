package com.roguelike.entity;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.EntityFactory;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.Spawns;
import com.roguelike.model.Base;
import com.roguelike.model.Inimigo;
import com.roguelike.model.Jogador;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

public class FabricaEntidades implements EntityFactory {

    private static final double ALTURA_HEROI = 310;

    @Spawns("jogador")
    public Entity newJogador(SpawnData data) {
        String nome = data.get("nome");
        int classe = data.get("classe");

        Jogador jogador;
        String token;

        if (classe == 1) {
            jogador = new Jogador(nome, 150, 20, 11, 4, 1);
            token = "token_heroi_guerreiro.png";
        } else if (classe == 2) {
            jogador = new Jogador(nome, 70, 25, 16, 9, 2);
            token = "token_heroi_ladino.png";
        } else {
            jogador = new Jogador(nome, 65, 60, 14, 6, 3);
            token = "token_heroi_mago.png";
        }

        return montar(data, TipoEntidade.JOGADOR, jogador, token, ALTURA_HEROI);
    }

    @Spawns("inimigo")
    public Entity newInimigo(SpawnData data) {
        String nome = data.get("nome");
        int hp = data.get("hp");
        int atk = data.get("atk");
        int spd = data.get("spd");
        int boss = data.get("boss");
        String token = data.get("token");
        double altura = data.get("altura");

        Inimigo inimigo = new Inimigo(nome, hp, atk, spd, boss);
        return montar(data, TipoEntidade.INIMIGO, inimigo, token, altura);
    }

    // Monta a entidade com o desenho (token) em pé sobre uma sombra no chão.
    // cx = centro horizontal do token, base = linha do chão (onde ficam os pés)
    private Entity montar(SpawnData data, TipoEntidade tipo, Base personagem, String arquivoToken, double altura) {
        double cx = data.get("cx");
        double base = data.get("base");

        Image img = FXGL.getAssetLoader().loadImage(arquivoToken);
        ImageView desenho = new ImageView(img);
        desenho.setPreserveRatio(true);
        desenho.setFitHeight(altura);
        desenho.setSmooth(true);

        double largura = altura * img.getWidth() / img.getHeight();

        // sombra no chão (centro nos pés do token)
        Ellipse sombra = new Ellipse(largura / 2, altura, Math.max(largura * 0.6, 70), 14);
        sombra.setFill(Color.web("#ffffff", 0.08));

        return FXGL.entityBuilder(data)
                .at(cx - largura / 2, base - altura)
                .type(tipo)
                .view(new Group(sombra, desenho))
                .with(new PersonagemComponent(personagem))
                .build();
    }
}
