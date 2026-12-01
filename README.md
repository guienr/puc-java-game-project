# Roguelike FXGL

Jogo de batalha por turnos em Java (POO), feito com **FXGL 17.3** (JavaFX), **Maven** e **Java 21**.
O jogador escolhe uma classe, enfrenta 10 inimigos em sequência (4 deles chefes) e escolhe um power-up ao derrotar cada um dos 3 primeiros chefes.

## Requisitos

- **JDK 21** (ou mais novo).
- **Eclipse IDE for Java Developers** (já vem com suporte a Maven), ou o Maven instalado.
- Internet na primeira execução: o Maven baixa o FXGL e o JavaFX automaticamente.

## Como rodar

### No Eclipse

1. Extraia o `.zip` numa pasta.
2. **File → Import → Maven → Existing Maven Projects** → selecione a pasta extraída (a que tem o `pom.xml`) → **Finish**.
3. Botão direito no projeto → **Maven → Update Project** (Alt+F5) → marque **Force Update** → OK.
4. Abra `src/com/roguelike/Main.java` → botão direito → **Run As → Java Application**.

### Pela linha de comando (opcional)

```bash
mvn compile exec:java -Dexec.mainClass=com.roguelike.Main
```

## Como jogar

1. Digite o nome do personagem e escolha a classe.
2. Em cada turno, clique numa opção da caixa de comandos:
   - **Atacar**
   - **Habilidades** (4 por classe; a 3 e a 4 são desbloqueadas ao derrotar os chefes 1 e 2)
   - **Itens** (Poção de HP, Poção de MP, Bomba)
3. Em Habilidades e Itens, use `< Voltar` para voltar ao menu principal.
4. Quem tiver mais velocidade (SPD) age primeiro; em empate, o herói começa.
5. Vida e mana **não** se recuperam entre as lutas. Cada vitória dá 1 item aleatório.
6. Ao derrotar um chefe, escolha 1 entre 3 power-ups.

| Classe    | HP  | MP | ATK | SPD |
|-----------|-----|----|-----|-----|
| Guerreiro | 150 | 20 | 11  | 5   |
| Ladino    | 70  | 25 | 16  | 9   |
| Mago      | 65  | 60 | 14  | 6   |

| Classe    | Hab 1 | Hab 2 | Hab 3 (após Boss 1) | Hab 4 (após Boss 2) |
|-----------|-------|-------|---------------------|---------------------|
| Guerreiro | Golpe Pesado (5 MP): 1,5× ATK | Defesa de Ferro (6 MP): reduz o dano recebido e contra-ataca | Grito de Guerra (8 MP): +5 ATK por 3 turnos | Investida Final (15 MP): 2,5× ATK e cura ATK |
| Ladino    | Ataque Duplo (5 MP): a próxima ação não sofre contra-ataque (1× por luta) | Golpe Sujo (6 MP): 1,5× ATK e o inimigo perde o turno (não pode em turnos seguidos) | Roubo de Vida (8 MP): ATK de dano e cura ATK | Ataque Furtivo (14 MP): 3× ATK |
| Mago      | Bola de Fogo (8 MP): 2× ATK | Cura Básica (10 MP): +20 HP | Dreno de Alma (0 MP): 0,5× ATK e +15 MP | Meteoro (20 MP): 3× ATK |

## Estrutura do projeto

```
Jogo/
├─ pom.xml
├─ README.md
└─ src/
   ├─ assets/textures/        ← tokens, portraits e fundo (PNG)
   └─ com/roguelike/
      ├─ Main.java               ← telas (seleção, HUD, menus, vitória, power-up) e fila de inimigos
      ├─ controller/Batalha.java ← regras da luta (iniciativa, turnos, itens), sem interface
      ├─ model/                  ← Base, Jogador (abstrata) → Guerreiro, Ladino, Mago;
      │                            Inimigo, PowerUp, ContextoBatalha (interface)
      └─ entity/                 ← FabricaEntidades, PersonagemComponent, TipoEntidade
```

As imagens ficam em `src/assets` e o `pom.xml` copia essa pasta para o classpath (o FXGL procura em `/assets/textures`).

## Inimigos (`src/assets/textures`)

| # | Inimigo | HP | ATK | SPD | Chefe |
|---|---------|----|-----|-----|-------|
| 1 | Zumbi | 30 | 6 | 4 | não |
| 2 | Anulado | 80 | 10 | 5 | Boss 1 |
| 3 | Silhueta | 40 | 7 | 5 | não |
| 4 | Silhueta Sombria | 45 | 8 | 5 | não |
| 5 | A Silhueta | 130 | 13 | 6 | Boss 2 |
| 6 | Torchic | 55 | 9 | 6 | não |
| 7 | Combusken | 60 | 10 | 6 | não |
| 8 | Blaziken | 70 | 11 | 8 | não |
| 9 | Lorde Bigode | 60 | 10 | 7 | Boss 3 |
| 10 | Mega Lorde Bigode | 200 | 20 | 10 | chefe final |

Chefes causam dano dobrado a cada 3 turnos.

## Como mexer

**Trocar nome, imagem ou atributos de um inimigo:** edite a tabela `filaInimigos` no `Main.java`. Cada linha é:

```java
// id, hp, atk, spd, boss (0/1), nome exibido, token, portrait, altura do token
{"m1", 30, 6, 4, 0, "Zumbi", "token_minion1_zumbi.png", "portrait_minion1_zumbi.png", 270.0},
```

**Adicionar um inimigo:** coloque o token e o portrait em `src/assets/textures` e adicione uma linha na `filaInimigos`.

**Trocar atributos, habilidades ou power-ups de uma classe:** edite a subclasse em `model/` (`Guerreiro.java`, `Ladino.java` ou `Mago.java`). A tela de seleção lê os valores de lá.

**Criar uma classe nova:** crie uma subclasse de `Jogador`, implemente os métodos abstratos e adicione-a em `Jogador.criar(...)` e na lista de classes da tela de seleção (`Main.java`).

## Problemas comuns

| Sintoma | Solução |
|---|---|
| Erro de imagem não encontrada | Confira se existe `src/assets/textures` e rode **Maven → Update Project** com Force Update |
| Erros vermelhos no `Main` | Confira se o projeto foi importado como Maven (deve aparecer "Maven Dependencies") e se não existe um `module-info.java` |
| Alterou o `pom.xml` e nada mudou | Rode **Maven → Update Project** com Force Update |
| Erro `UnsupportedClassVersionError` | O Eclipse está usando um Java antigo; configure o JDK 21 em **Project → Properties → Java Build Path** |
