# Board Game Engine (LPOO - 2026.2)

Engine genérica e extensível para jogos de tabuleiro desenvolvida em Java, orientada a objetos e configurável por arquivos JSON[cite: 1, 2, 13, 19].

## Arquitetura e organização dos pacotes
* `app`: ponto de entrada (`Main`) e seleção/carregamento de jogos via terminal ou argumento de linha de comando[cite: 19, 20].
* `config`: leitura, validação e instanciação dos componentes a partir do JSON (`GameConfig`, `GameLoader`, `GameFactory`)[cite: 19, 22, 23, 24].
* `core`: entidades e orquestração da partida (`Game`, `Board`, `Player`, `Piece`, `Position`)[cite: 19, 25, 31, 33, 34, 35].
* `rules`: abstrações e implementações polimórficas de regras (`PlacementRule`, `EmptyPositionPlacementRule`, `GravityPlacementRule`, `WinCondition`, `AlignmentWinCondition`)[cite: 19, 26, 27, 28, 29, 30].
* `turns`: controle de turnos e jogador ativo (`TurnManager`, `Turn`)[cite: 19, 32].
* `exceptions`: exceções de domínio para configurações, jogadas e posições inválidas[cite: 19, 21].

## Como executar

### 1. Compilando com Maven
Na raiz do projeto (`BoardGameEngine`), execute[cite: 19]:
```bash
mvn clean compile
