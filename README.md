# puc-java-game-project

Um jogo **RPG Roguelike de combate por turnos** desenvolvido em **Java Orientado a Objetos**, utilizando a engine **FXGL** (JavaFX Game Library) e gerenciamento de dependências via **Maven**.

## 📖 Visão Geral

O jogador escolhe entre três classes de heróis jogáveis (**Guerreiro**, **Mago** e **Ladino**) e enfrenta ondas progressivas de inimigos e chefes (*Bosses*), com mecânicas de evolução, gerenciamento de Vida/Mana e sistema de Power-Ups.

## ✨ Funcionalidades Principais

### ⚔️ Sistema de Combate por Turnos

Menu interativo com 4 opções de ação por turno, barras dinâmicas de Vida e Mana, além de exibição visual de *Tokens* e *Portraits* para heróis e inimigos.

### 🧙 Classes Jogáveis

| Classe    | Identificador      |
|-----------|--------------------|
| Guerreiro | `heroi_guerreiro`  |
| Mago      | `heroi_mago`       |
| Ladino    | `heroi_ladino`     |

### 👹 Bestiário e Chefes (Bosses)

- **Minions:** Zumbi, A Silhueta (v1/v2), Torchic, Combusken e Blaziken.
- **Bosses:** O Anulado, A Silhueta (v1/v2) e Lorde Bigode (com transformação para Fase 2).

### 🔋 Sistema de Power-Ups

Melhorias e bônus aplicáveis aos atributos do personagem durante a progressão.

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (Orientação a Objetos)
- **Game Engine:** [FXGL](https://github.com/AlmasB/FXGL) (JavaFX Game Library)
- **Build e Dependências:** [Apache Maven](https://maven.apache.org/) (`pom.xml`)
- **IDE:** Eclipse (configurado com `.project` e `.classpath`)

## 📁 Estrutura do Projeto

```text
Jogo/
├── pom.xml                                      # Configuração Maven e dependências FXGL
├── resources/
│   └── assets/
│       └── textures/                            # Sprites, backgrounds, tokens e portraits
└── src/
    └── com/
        └── roguelike/
            ├── Main.java                        # Inicialização da aplicação FXGL, UI e loop de cenas
            ├── controller/
            │   └── Batalha.java                 # Regras de negócio e lógica do combate por turnos
            ├── entity/
            │   ├── FabricaEntidades.java        # Factory Pattern para criação de entidades FXGL
            │   ├── PersonagemComponent.java     # Componente de dados acoplado às entidades
            │   └── TipoEntidade.java            # Enumeração dos tipos de entidade em cena
            └── model/
                ├── Base.java                    # Classe base abstrata/mãe de atributos comuns
                ├── Jogador.java                 # Modelo e atributos específicos do Herói
                ├── Inimigo.java                 # Modelo e atributos específicos dos Vilões/Bosses
                └── PowerUp.java                 # Lógica de buffs e melhorias
```

## 🚀 Como Executar o Projeto

### Pré-requisitos

- **JDK 17+** instalado e configurado no `PATH`
- **Apache Maven** (ou suporte Maven integrado à sua IDE, como Eclipse ou IntelliJ IDEA)

### Via terminal (Maven)

1. Clone o repositório e acesse a pasta raiz do projeto:

   ```bash
   cd Jogo
   ```

2. Compile e execute o jogo via plugin do JavaFX/Maven:

   ```bash
   mvn clean compile exec:java -Dexec.mainClass="com.roguelike.Main"
   ```

### Via Eclipse IDE

1. Vá em **File > Import... > Maven > Existing Maven Projects**.
2. Selecione a pasta `Jogo/` contendo o arquivo `pom.xml`.
3. Aguarde o download das dependências do Maven/FXGL.
4. Clique com o botão direito em `Main.java` (`src/com/roguelike/Main.java`) e selecione **Run As > Java Application**.

## 🏗️ Arquitetura e Padrões Aplicados

- **MVC (Model-View-Controller):** separação clara entre modelos de dados (`model`), controle de regras de combate (`controller`) e renderização gráfica (`Main` / FXGL).
- **Entity-Component (ECS):** uso de `FabricaEntidades` e `PersonagemComponent` para integrar os modelos Java orientados a objetos ao motor gráfico da FXGL.
- **Herança e Polimorfismo:** `Jogador` e `Inimigo` estendem a classe `Base`, compartilhando atributos vitais e comportamentos de combate.