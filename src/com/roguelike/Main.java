package com.roguelike;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;
import com.roguelike.controller.Batalha;
import com.roguelike.entity.FabricaEntidades;
import com.roguelike.entity.PersonagemComponent;
import com.roguelike.model.Inimigo;
import com.roguelike.model.Jogador;
import com.roguelike.model.PowerUp;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.List;

public class Main extends GameApplication {

    // ---------- Layout (baseado no Concept_Roguelike.png, 1920x1080 reduzido para 1280x720) ----------
    private static final int LARGURA = 1280;
    private static final int ALTURA = 720;

    private static final double HEROI_CX = 318;   // centro horizontal do token do herói
    private static final double VILAO_CX = 807;   // centro horizontal do token do vilão
    private static final double CHAO_Y = 385;     // linha do chão (pés dos tokens)

    private static final double BARRA_W = 227;
    private static final double BARRA_H = 24;
    private static final double BARRA_Y = 427;
    private static final double VIDA_X = 336;
    private static final double MANA_X = 608;

    private static final double CAIXA_Y = 460;
    private static final double CAIXA_H = 222;
    private static final double PORTRAIT_HEROI_X = 73;
    private static final double CAIXA_X = 338;
    private static final double CAIXA_W = 869;

    private static final double PORTRAIT_VILAO_X = 1043;
    private static final double PORTRAIT_VILAO_Y = 32;
    private static final double PORTRAIT_VILAO_TAM = 164;

    private static final Color COR_MOLDURA = Color.web("#c8d0da");

    // ---------- Estado ----------
    private Entity entidadeJogador;
    private Entity entidadeInimigo;
    private Batalha batalhaAtual;
    private int progresso = 0;

    // id, hp, atk, spd, boss, nome exibido, token, portrait, altura do token
    private final Object[][] filaInimigos = {
        {"m1",           30, 6,  4, 0, "Zumbi",                   "token_minion1_zumbi.png",         "portrait_minion1_zumbi.png",         270.0},
        {"boss1",        80, 10, 5, 1, "Anulado",                 "token_boss1_anulado.png",         "portrait_boss1_anulado.png",         340.0},
        {"m2",           40, 7,  5, 0, "Silhueta",                "token_minion2_asilhueta_v1.png",  "portrait_minion2_asilhueta_v1.png",  280.0},
        {"m3",           45, 8,  5, 0, "Silhueta Sombria",        "token_minion2_asilhueta_v2.png",  "portrait_minion2_asilhueta_v2.png",  280.0},
        {"boss2",       130, 13, 6, 1, "A Silhueta",              "token_boss2_asilhueta_v1.png",    "portrait_boss2_asilhueta_v1.png",    340.0},
        {"m4",           55, 9,  6, 0, "Torchic",                 "token_minion3_torchic.png",       "portrait_minion3_torchic.png",       170.0},
        {"m5",           60, 10, 6, 0, "Combusken",               "token_minion3_combusken.png",     "portrait_minion3_combusken.png",     240.0},
        {"m6",           70, 11, 8, 0, "Blaziken",                "token_minion3_blaziken.png",      "portrait_minion3_blaziken.png",      290.0},
        {"boss3",       60, 10, 7, 1, "Lorde Bigode",            "token_boss3_lordebigode.png",     "portrait_boss3_lordebigode.png",     340.0},
        {"boss3 2 fase",200, 20, 10, 1, "Mega Lorde Bigode",   "token_boss3_fase2.png",           "portrait_boss3_fase2.png",           380.0}
    };

    // ---------- Elementos da interface ----------
    private Pane rootUI;
    private Text txtTurno;
    private Text txtMensagem;
    private Text txtNomeJogador;
    private Text txtVida;
    private Text txtMana;
    private Rectangle barraVida;
    private Rectangle barraMana;
    private Text txtNomeInimigo;
    private Text txtHpInimigo;
    private Rectangle barraVidaInimigo;
    private ImageView imgPortraitHeroi;
    private ImageView imgPortraitVilao;
    private Pane painelOpcoes;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(LARGURA);
        settings.setHeight(ALTURA);
        settings.setTitle("Roguelike FXGL");
        settings.setVersion("2.0");
    }

    @Override
    protected void initGame() {
        FXGL.getGameWorld().addEntityFactory(new FabricaEntidades());
        FXGL.getGameScene().setBackgroundColor(Color.web("#101010"));

        // fundo da batalha (fica atrás de tudo)
        FXGL.entityBuilder()
                .view(new ImageView(FXGL.getAssetLoader().loadImage("bg_batalha.png")))
                .zIndex(-1000)
                .buildAndAttach();
        mostrarEcraSelecaoPersonagem();
    }

    // ================= Seleção de personagem =================

    private void mostrarEcraSelecaoPersonagem() {
        VBox menuInicial = new VBox(15);
        menuInicial.setAlignment(Pos.CENTER);
        menuInicial.setPrefSize(LARGURA, ALTURA);
        menuInicial.setStyle("-fx-background-color: #181825; -fx-padding: 30;");

        Text titulo = criarTexto("BEM-VINDO AO ROGUELIKE!", 28, Color.GOLD);
        Text lblNome = criarTexto("Digite o nome do seu personagem:", 16, Color.WHITE);

        TextField inputNome = new TextField("Herói");
        inputNome.setMaxWidth(250);
        inputNome.setStyle("-fx-font-size: 14px;");

        Text lblClasse = criarTexto("Escolha a sua classe para iniciar:", 18, Color.LIGHTGRAY);

        menuInicial.getChildren().addAll(titulo, lblNome, inputNome, lblClasse);

        // um botão por classe; os atributos e habilidades vêm da própria classe
        for (int classe : new int[]{Jogador.GUERREIRO, Jogador.LADINO, Jogador.MAGO}) {
            Jogador modelo = Jogador.criar(classe, "");
            Button botao = criarBotaoClasse(
                    String.format(" (%d) %s | HP: %d | MP: %d | ATK: %d | SPD: %d \n", classe, modelo.getNomeClasse(),
                            modelo.getHPMax(), modelo.getMPMax(), modelo.getATK(), modelo.getVelocidade())
                            + modelo.getResumoHabilidades(),
                    () -> iniciarCampanha(inputNome.getText(), classe)
            );
            menuInicial.getChildren().add(linhaClasse(modelo, botao));
        }

        Text obs = criarTexto("OBS: As habilidades 3 e 4 são desbloqueadas ao derrotar o Boss 1 e Boss 2.", 13, Color.ORANGE);
        menuInicial.getChildren().add(obs);
        FXGL.addUINode(menuInicial);
    }

    // portrait da classe ao lado do botão de escolha
    private HBox linhaClasse(Jogador modelo, Button botao) {
        ImageView retrato = criarImagem(modelo.getArquivoPortrait(), 90, 90);
        Rectangle moldura = new Rectangle(90, 90, Color.TRANSPARENT);
        moldura.setStroke(COR_MOLDURA);
        moldura.setStrokeWidth(3);
        Pane caixa = new Pane(retrato, moldura);
        caixa.setPrefSize(90, 90);

        HBox linha = new HBox(15, caixa, botao);
        linha.setAlignment(Pos.CENTER);
        return linha;
    }

    // ================= Início da campanha =================

    private void iniciarCampanha(String nome, int classe) {
        FXGL.getGameScene().clearUINodes();
        String nomeFinal = (nome == null || nome.trim().isEmpty()) ? "Jogador" : nome.trim();

        entidadeJogador = FXGL.spawn("jogador", new SpawnData(0, 0)
                .put("nome", nomeFinal)
                .put("classe", classe)
                .put("cx", HEROI_CX)
                .put("base", CHAO_Y));

        construirHUDBatalha();
        iniciarProximaBatalha();
    }

    private void construirHUDBatalha() {
        rootUI = new Pane();
        rootUI.setPrefSize(LARGURA, ALTURA);
        rootUI.setPickOnBounds(false);

        // turno + mensagem da batalha (centro, entre os dois tokens)
        txtTurno = criarTexto("TURNO 1", 20, Color.GOLD);
        txtTurno.setWrappingWidth(230);
        txtTurno.setTextAlignment(TextAlignment.CENTER);
        txtTurno.setTranslateX(445);
        txtTurno.setTranslateY(60);

        txtMensagem = criarTexto("", 15, Color.WHITE);
        txtMensagem.setWrappingWidth(230);
        txtMensagem.setTextAlignment(TextAlignment.CENTER);
        txtMensagem.setTranslateX(445);
        txtMensagem.setTranslateY(110);

        // barras de vida e mana do herói
        txtVida = criarTexto("Vida: ??/??", 15, Color.WHITE);
        txtVida.setTranslateX(VIDA_X);
        txtVida.setTranslateY(BARRA_Y - 7);
        txtMana = criarTexto("Mana: ??/??", 15, Color.WHITE);
        txtMana.setTranslateX(MANA_X);
        txtMana.setTranslateY(BARRA_Y - 7);

        Rectangle fundoVida = criarRetangulo(VIDA_X, BARRA_Y, BARRA_W, BARRA_H, Color.web("#3b1414"));
        barraVida = criarRetangulo(VIDA_X, BARRA_Y, BARRA_W, BARRA_H, Color.web("#ff2f2f"));
        Rectangle fundoMana = criarRetangulo(MANA_X, BARRA_Y, BARRA_W, BARRA_H, Color.web("#10283b"));
        barraMana = criarRetangulo(MANA_X, BARRA_Y, BARRA_W, BARRA_H, Color.web("#38b6ff"));

        // portrait do herói + nome/ATK
        txtNomeJogador = criarTexto("", 16, Color.LIGHTBLUE);
        txtNomeJogador.setTranslateX(PORTRAIT_HEROI_X);
        txtNomeJogador.setTranslateY(CAIXA_Y - 8);
        imgPortraitHeroi = criarImagem(jogador().getArquivoPortrait(), CAIXA_H - 8, CAIXA_H - 8);
        imgPortraitHeroi.setTranslateX(PORTRAIT_HEROI_X + 4);
        imgPortraitHeroi.setTranslateY(CAIXA_Y + 4);
        Rectangle molduraHeroi = criarMoldura(PORTRAIT_HEROI_X, CAIXA_Y, CAIXA_H, CAIXA_H);
        molduraHeroi.setFill(Color.web("#101010"));

        // portrait do vilão + nome e vida
        imgPortraitVilao = criarImagem("portrait_minion1_zumbi.png", PORTRAIT_VILAO_TAM - 8, PORTRAIT_VILAO_TAM - 8);
        imgPortraitVilao.setTranslateX(PORTRAIT_VILAO_X + 4);
        imgPortraitVilao.setTranslateY(PORTRAIT_VILAO_Y + 4);
        Rectangle molduraVilao = criarMoldura(PORTRAIT_VILAO_X, PORTRAIT_VILAO_Y, PORTRAIT_VILAO_TAM, PORTRAIT_VILAO_TAM);
        molduraVilao.setFill(Color.web("#101010"));

        double yInfo = PORTRAIT_VILAO_Y + PORTRAIT_VILAO_TAM;
        txtNomeInimigo = criarTexto("", 16, Color.SALMON);
        txtNomeInimigo.setWrappingWidth(PORTRAIT_VILAO_TAM + 60);
        txtNomeInimigo.setTranslateX(PORTRAIT_VILAO_X);
        txtNomeInimigo.setTranslateY(yInfo + 24);
        Rectangle fundoVidaInimigo = criarRetangulo(PORTRAIT_VILAO_X, yInfo + 32, PORTRAIT_VILAO_TAM, 14, Color.web("#3b1414"));
        barraVidaInimigo = criarRetangulo(PORTRAIT_VILAO_X, yInfo + 32, PORTRAIT_VILAO_TAM, 14, Color.web("#ff2f2f"));
        txtHpInimigo = criarTexto("", 14, Color.WHITE);
        txtHpInimigo.setTranslateX(PORTRAIT_VILAO_X);
        txtHpInimigo.setTranslateY(yInfo + 66);

        // caixa de comandos (2x2 opções)
        Rectangle caixa = criarMoldura(CAIXA_X, CAIXA_Y, CAIXA_W, CAIXA_H);
        caixa.setFill(Color.web("#101010", 0.92));
        painelOpcoes = new Pane();
        painelOpcoes.setPrefSize(LARGURA, ALTURA);
        painelOpcoes.setPickOnBounds(false);

        rootUI.getChildren().addAll(
                txtTurno, txtMensagem,
                txtVida, txtMana, fundoVida, barraVida, fundoMana, barraMana,
                txtNomeJogador, molduraHeroi, imgPortraitHeroi,
                molduraVilao, imgPortraitVilao, txtNomeInimigo, fundoVidaInimigo, barraVidaInimigo, txtHpInimigo,
                caixa, painelOpcoes);
        FXGL.addUINode(rootUI);
    }

    private void iniciarProximaBatalha() {
        if (progresso >= filaInimigos.length) {
            mostrarRelatorioFinal(true);
            return;
        }

        Object[] dados = filaInimigos[progresso];

        entidadeInimigo = FXGL.spawn("inimigo", new SpawnData(0, 0)
                .put("nome", (String) dados[5])
                .put("hp", (int) dados[1])
                .put("atk", (int) dados[2])
                .put("spd", (int) dados[3])
                .put("boss", (int) dados[4])
                .put("token", (String) dados[6])
                .put("altura", (double) dados[8])
                .put("cx", VILAO_CX)
                .put("base", CHAO_Y));

        imgPortraitVilao.setImage(FXGL.getAssetLoader().loadImage((String) dados[7]));

        batalhaAtual = new Batalha(
                jogador(),
                inimigo(),
                progresso,
                this::aoVencerLuta,
                () -> mostrarRelatorioFinal(false),
                this::atualizarHUD
        );

        atualizarHUD();
        mostrarMenuPrincipal();
    }

    // Chamado pela Batalha quando o inimigo é derrotado (itemGanho é null no último inimigo).
    private void aoVencerLuta(String itemGanho) {
        String texto = (itemGanho == null) ? "Vitória!" : "Vitória!\nVocê ganhou 1x " + itemGanho + "!";
        FXGL.getDialogService().showMessageBox(texto, () -> {
            Jogador j = jogador();
            if (inimigo().isBoss() && j.getBossesDerrotados() < 3) {
                j.incrementarBossesDerrotados();
                mostrarTelaPowerUp();
            } else {
                avancarParaProximoInimigo();
            }
        });
    }

    private void avancarParaProximoInimigo() {
        entidadeInimigo.removeFromWorld();
        progresso++;
        iniciarProximaBatalha();
    }

    // ================= Tela de power-up (após cada chefe) =================

    private void mostrarTelaPowerUp() {
        Jogador j = jogador();
        List<PowerUp> opcoes = PowerUp.sortearOpcoes(j);

        StackPane overlay = new StackPane();
        overlay.setPrefSize(LARGURA, ALTURA);
        overlay.setStyle("-fx-background-color: rgba(25, 25, 25, 0.96);");

        Circle portalExterno = new Circle(45, Color.DODGERBLUE);
        Circle portalInterno = new Circle(25, Color.rgb(10, 20, 40));
        StackPane portal = new StackPane(portalExterno, portalInterno);

        Text titulo = criarTexto("Selecione uma habilidade", 26, Color.WHITE);

        HBox boxBotoes = new HBox(25);
        boxBotoes.setAlignment(Pos.CENTER);

        for (PowerUp pu : opcoes) {
            Button btn = new Button(pu.getNome() + "\n\n" + pu.getDescricao());
            btn.setPrefSize(220, 130);
            btn.setWrapText(true);
            btn.setTextAlignment(TextAlignment.CENTER);
            btn.setStyle(
                "-fx-background-color: #111111; " +
                "-fx-text-fill: #00d4ff; " +
                "-fx-font-family: 'Consolas'; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #0088ff; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 8px; " +
                "-fx-background-radius: 8px; " +
                "-fx-cursor: hand;"
            );

            btn.setOnAction(e -> {
                pu.aplicar(j);
                j.registrarPowerUp(pu.getId());
                FXGL.getGameScene().removeUINode(overlay);
                atualizarHUD();
                avancarParaProximoInimigo();
            });

            boxBotoes.getChildren().add(btn);
        }

        VBox layoutCentral = new VBox(35, portal, titulo, boxBotoes);
        layoutCentral.setAlignment(Pos.CENTER);
        overlay.getChildren().add(layoutCentral);

        FXGL.getGameScene().addUINode(overlay);
    }

    private void atualizarHUD() {
        Jogador j = jogador();
        Inimigo i = inimigo();

        txtTurno.setText("TURNO " + batalhaAtual.getTurno());
        txtMensagem.setText(batalhaAtual.getMensagem());

        txtNomeJogador.setText(String.format("%s | ATK: %d", j.getNome(), j.getATK()));
        txtVida.setText(String.format("Vida: %d/%d", j.getHP(), j.getHPMax()));
        txtMana.setText(String.format("Mana: %d/%d", j.getMP(), j.getMPMax()));
        barraVida.setWidth(BARRA_W * proporcao(j.getHP(), j.getHPMax()));
        barraMana.setWidth(BARRA_W * proporcao(j.getMP(), j.getMPMax()));

        txtNomeInimigo.setText(i.getNome());
        txtHpInimigo.setText(String.format("HP: %d/%d | ATK: %d", i.getHP(), i.getHPMax(), i.getATK()));
        barraVidaInimigo.setWidth(PORTRAIT_VILAO_TAM * proporcao(i.getHP(), i.getHPMax()));
    }

    private double proporcao(int atual, int max) {
        if (max <= 0) return 0;
        return Math.max(0, Math.min(1.0, atual / (double) max));
    }

    // ================= Menus de comando (estilo "> opção") =================

    private void mostrarMenuPrincipal() {
        mostrarOpcoes(
                new String[]{"Atacar", "Habilidades", "Itens"},
                new Runnable[]{
                        () -> batalhaAtual.atacar(),
                        this::mostrarMenuHabilidades,
                        this::mostrarMenuItens
                },
                false);
    }

    private void mostrarMenuHabilidades() {
        Jogador j = jogador();
        String[] habs = j.getNomesHabilidades();

        Runnable[] acoes = new Runnable[4];
        for (int i = 0; i < 4; i++) {
            final int opcao = i + 1;
            acoes[i] = () -> {
                batalhaAtual.usarHabilidade(opcao);
                mostrarMenuPrincipal();
            };
        }
        mostrarOpcoes(habs, acoes, true);
    }

    private void mostrarMenuItens() {
        Jogador j = jogador();
        String[] nomes = Batalha.getNomesItens(j);

        Runnable[] acoes = new Runnable[3];
        for (int i = 0; i < 3; i++) {
            final int item = i + 1;
            acoes[i] = () -> {
                batalhaAtual.usarItem(item);
                mostrarMenuPrincipal();
            };
        }
        mostrarOpcoes(nomes, acoes, true);
    }

    // Posições: opção 1 e 2 na coluna da esquerda, 3 e 4 na da direita (como no conceito)
    private void mostrarOpcoes(String[] textos, Runnable[] acoes, boolean comVoltar) {
        painelOpcoes.getChildren().clear();

        double[][] slots = {
                {CAIXA_X + 55, CAIXA_Y + 72},
                {CAIXA_X + 55, CAIXA_Y + 162},
                {CAIXA_X + 480, CAIXA_Y + 72},
                {CAIXA_X + 480, CAIXA_Y + 162}
        };

        for (int k = 0; k < textos.length && k < 4; k++) {
            painelOpcoes.getChildren().add(criarOpcao("> " + textos[k], slots[k][0], slots[k][1], 24, acoes[k]));
        }

        if (comVoltar) {
            Text voltar = criarOpcao("< Voltar", CAIXA_X + CAIXA_W - 120, CAIXA_Y + CAIXA_H - 14, 16, this::mostrarMenuPrincipal);
            painelOpcoes.getChildren().add(voltar);
        }
    }

    private Text criarOpcao(String texto, double x, double y, int tamanho, Runnable acao) {
        Text t = criarTexto(texto, tamanho, Color.WHITE);
        t.setTranslateX(x);
        t.setTranslateY(y);
        t.setCursor(Cursor.HAND);
        t.setPickOnBounds(true);
        t.setOnMouseEntered(e -> t.setFill(Color.GOLD));
        t.setOnMouseExited(e -> t.setFill(Color.WHITE));
        t.setOnMouseClicked(e -> acao.run());
        return t;
    }

    // ================= Fim de jogo =================

    private void mostrarRelatorioFinal(boolean zerou) {
        Jogador j = jogador();
        String nomeClasse = j.getNomeClasse().toUpperCase();

        String cabecalho = zerou
                ? "VOCÊ DERROTOU O ÚLTIMO CHEFE!\nParabéns, terminou o jogo!\n\n"
                : "DERROTA! GAME OVER\n\n";

        String relatorio = cabecalho +
                "Relatório de progressão do jogo:\n" +
                "Nome: " + j.getNome() + " | Classe: " + nomeClasse + "\n" +
                "HP MÁX: " + j.getHPMax() + " | MP MÁX: " + j.getMPMax() + "\n" +
                "ATK: " + j.getATK() + " | SPD: " + j.getVelocidade() + "\n" +
                "Poções HP: " + j.getPocaoHP() + " | Poções MP: " + j.getPocaoMP() + " | Bombas: " + j.getBomba() + "\n" +
                "Inimigos derrotados: " + progresso;

        FXGL.getDialogService().showMessageBox(relatorio, () -> FXGL.getGameController().exit());
    }

    // ================= Utilitários =================

    private Jogador jogador() {
        return entidadeJogador.getComponent(PersonagemComponent.class).getJogador();
    }

    private Inimigo inimigo() {
        return entidadeInimigo.getComponent(PersonagemComponent.class).getInimigo();
    }

    private ImageView criarImagem(String arquivo, double largura, double altura) {
        ImageView v = new ImageView(FXGL.getAssetLoader().loadImage(arquivo));
        v.setFitWidth(largura);
        v.setFitHeight(altura);
        v.setPreserveRatio(false);
        v.setSmooth(true);
        return v;
    }

    private Rectangle criarMoldura(double x, double y, double w, double h) {
        Rectangle r = new Rectangle(w, h, Color.TRANSPARENT);
        r.setStroke(COR_MOLDURA);
        r.setStrokeWidth(4);
        r.setTranslateX(x);
        r.setTranslateY(y);
        r.setMouseTransparent(true);
        return r;
    }

    private Rectangle criarRetangulo(double x, double y, double w, double h, Color cor) {
        Rectangle r = new Rectangle(w, h, cor);
        r.setTranslateX(x);
        r.setTranslateY(y);
        return r;
    }

    private Text criarTexto(String conteudo, int tamanho, Color cor) {
        Text t = new Text(conteudo);
        t.setFont(Font.font("Consolas", FontWeight.BOLD, tamanho));
        t.setFill(cor);
        return t;
    }

    private Button criarBotaoClasse(String texto, Runnable acao) {
        Button btn = new Button(texto);
        btn.setPrefWidth(680);
        btn.setStyle("-fx-background-color: #313244; -fx-text-fill: white; -fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-padding: 10;");
        btn.setOnAction(e -> acao.run());
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
