# Board Game Engine

Projeto da disciplina **Linguagem de Programação Orientada a Objetos (LPOO)** — UPE, 2026.2.

Engine em Java para jogos de tabuleiro executados no terminal. Os jogos **não ficam escritos no código**: cada um é descrito por um arquivo de configuração JSON, e a engine monta e executa a partida a partir dele. Um novo jogo que use regras já existentes é criado apenas com um novo arquivo, sem alterar nem recompilar a engine.

## Jogos incluídos

Os arquivos ficam na pasta `games/`:

| Arquivo | Jogo | Tabuleiro | Jogadores (símbolos) | Posicionamento | Vitória |
|---|---|---|---|---|---|
| `jogo_da_velha.json` | Jogo da Velha | 3 × 3 | 2 (`X`, `O`) | `EMPTY_POSITION` | alinhar 3 |
| `connect_four.json` | Connect Four | 6 × 7 | 2 (`R`, `Y`) | `GRAVITY` | alinhar 4 |
| `jogo_da_idosa.json` | Jogo da Idosa | 6 × 6 | 3 (`X`, `O`, `A`) | `EMPTY_POSITION` | alinhar 4 |

## Como compilar e executar

**Pré-requisitos:** JDK 17 ou superior e Maven. O Gson (2.10.1) é baixado automaticamente pelo Maven.

```bash
git clone https://github.com/Gabriel4014/BoardGameEngine.git
cd <pasta-do-repositorio>
git checkout check2

mvn compile exec:java -Dexec.mainClass=app.Main
```

O programa lista os arquivos `.json` da pasta `games/` e pede para você escolher o jogo. Também é possível informar o arquivo direto:

```bash
mvn compile exec:java -Dexec.mainClass=app.Main -Dexec.args="games/connect_four.json"
```

> Execute sempre a partir da **raiz do projeto**: o caminho `games/` é relativo ao diretório de onde o programa é iniciado.

**No IntelliJ IDEA:** abra a pasta do projeto, deixe o IntelliJ importar o `pom.xml` como projeto Maven e execute a classe `app.Main` (o diretório de trabalho deve ser a raiz do projeto).

## Estrutura do projeto

```
.
├── pom.xml
├── games/                      # configurações dos jogos (JSON)
│   ├── connect_four.json
│   ├── jogo_da_idosa.json
│   └── jogo_da_velha.json
└── src/main/java/
    ├── app/                    # Main
    ├── config/                 # GameConfig, GameLoader, GameFactory
    ├── core/                   # Board, Game, Piece, Player, Position
    ├── exceptions/             # InvalidConfigurationException, InvalidMoveException,
    │                           # InvalidPositionException
    ├── rules/                  # PlacementRule, EmptyPositionPlacementRule,
    │                           # GravityPlacementRule, WinCondition, AlignmentWinCondition
    └── turns/                  # Turn, TurnManager
```

| Pacote | Responsabilidade |
|---|---|
| `app` | Ponto de entrada: escolhe o arquivo de configuração, carrega e executa o jogo. Erros de configuração são exibidos como mensagem, sem stack trace. |
| `config` | Transforma o JSON em um `Game` pronto: `GameLoader` lê e valida, `GameConfig` guarda os dados, `GameFactory` instancia as classes certas. |
| `core` | Elementos do jogo: tabuleiro, peças, jogadores, posições e o laço da partida (`Game`). |
| `rules` | Regras intercambiáveis, definidas por interfaces: onde/como uma peça pode ser colocada (`PlacementRule`) e quando alguém vence (`WinCondition`). |
| `turns` | Controle de turnos (`TurnManager`) e representação de um turno (`Turn`). |
| `exceptions` | Exceções do domínio. `InvalidPositionException` especializa `InvalidMoveException`. |

## Arquitetura

O fluxo completo, do arquivo ao jogo em execução:

```
games/*.json → GameLoader (lê e valida) → GameConfig → GameFactory (monta) → Game.run()
```

Decisões principais:

- **Regras como interfaces (Strategy).** O `Game` declara seus campos como `PlacementRule` e `WinCondition` e não conhece as implementações concretas. Cada regra implementa o mesmo contrato, e o comportamento muda conforme o objeto injetado.
- **Injeção de dependências.** O `Game` recebe `Board`, jogadores, `TurnManager` e as regras pelo construtor, e não cria nada sozinho.
- **Configuração separada da engine.** `GameFactory` é o único lugar que conhece os nomes usados no JSON (`EMPTY_POSITION`, `GRAVITY`, `ALIGNMENT`) e a classe de cada um.
- **Vitória por alinhamento generalizada.** `AlignmentWinCondition` conta, a partir da última jogada, quantas peças iguais existem nas quatro direções (horizontal, vertical e as duas diagonais). Funciona para qualquer tamanho de tabuleiro e qualquer quantidade de peças a alinhar.
- **Encapsulamento.** A grade do `Board` é privada: o estado só muda por `placePiece`, depois que a regra de posicionamento validou a jogada.
- **Validação e exceções.** O `GameLoader` valida o arquivo antes de montar o jogo e lança `InvalidConfigurationException` com mensagem legível. Durante a partida, jogadas inválidas lançam `InvalidMoveException` (ou `InvalidPositionException`), tratadas no `Game` com nova tentativa.

## Formato do arquivo de configuração

Exemplo (`games/jogo_da_velha.json`):

```json
{
  "game": "Jogo da Velha",
  "board": { "rows": 3, "columns": 3 },
  "players": { "count": 2, "symbols": ["X", "O"] },
  "rules": {
    "placement": "EMPTY_POSITION",
    "winCondition": { "type": "ALIGNMENT", "quantity": 3 }
  }
}
```

| Campo | Tipo | Regra |
|---|---|---|
| `game` | texto | obrigatório; nome exibido ao iniciar a partida |
| `board.rows`, `board.columns` | inteiro | obrigatórios, maiores que zero |
| `players.count` | inteiro | mínimo 2 |
| `players.symbols` | lista de textos | mesma quantidade de `count`; nenhum vazio. Usa-se o primeiro caractere de cada símbolo |
| `rules.placement` | texto | `EMPTY_POSITION` ou `GRAVITY` |
| `rules.winCondition.type` | texto | `ALIGNMENT` |
| `rules.winCondition.quantity` | inteiro | maior que zero; quantidade de peças iguais seguidas para vencer |

**Regras de posicionamento disponíveis**

- `EMPTY_POSITION`: o jogador informa linha e coluna; a posição precisa estar dentro do tabuleiro e vazia.
- `GRAVITY`: o jogador informa só a coluna, e a peça ocupa a posição livre mais baixa dela. Se a coluna estiver cheia, a jogada é recusada.

**Fim da partida:** vence quem satisfizer a condição de vitória; se o tabuleiro ficar cheio sem vencedor, a partida termina em empate.

**Erro de configuração** (exemplo com um tipo de vitória inexistente):

```
Erro ao carregar o jogo:
Regra de vitória 'SUPER_WIN' não reconhecida.
```

## Criando um novo jogo

**Só com configuração (sem alterar código).** Se o jogo usa apenas as regras já existentes, crie um novo `.json` em `games/` e ele aparece no menu. O `jogo_da_idosa.json` é um exemplo: 3 jogadores, tabuleiro 6 × 6, posicionamento livre e alinhamento de 4. Alterar `rows`, `columns`, `count`, `symbols` ou `quantity` muda a partida de verdade.

**Com uma regra nova.** Se o jogo precisa de um comportamento que a engine ainda não tem:

1. Crie uma classe em `rules/` que implemente `PlacementRule` ou `WinCondition`.
2. Registre o nome da regra no `GameFactory` (no conjunto de nomes conhecidos e no `switch` que cria a instância).
3. Use esse nome no JSON.

Nenhuma outra classe da engine precisa mudar.

## Diagrama de classes

### Checkpoint 2

![Diagrama de classes — Checkpoint 2](docs/diagrama-classes-checkpoint2.png)

<!-- Checkpoint 1:
![Diagrama de classes — Checkpoint 1](docs/diagrama-classes-checkpoint1.png)
-->

## Do Checkpoint 1 ao Checkpoint 2

| Branch | Conteúdo |
|---|---|
| `master` (tag `v1.0-checkpoint1`) | Checkpoint 1: o primeiro jogo (jogo da velha) |
| `check2` | Checkpoint 2: a engine configurável por JSON |

| Aspecto | Checkpoint 1 | Checkpoint 2 |
|---|---|---|
| Definição do jogo | `Main` cria `new Game("JogoDaVelha", "Connect3", "freePlacement", "X-O", 3, 3, 2)` com os parâmetros no código | Arquivo JSON em `games/`, carregado e validado em tempo de execução |
| Jogadores | Símbolos fixos `{'X', 'O'}` dentro do `Game` | Símbolos e quantidade vindos do JSON; o `Player` guarda seu símbolo |
| Regras | Classes concretas `PlacementRules` e `WinningRules` (herdando de `Rules`), uma implementação só | Interfaces `PlacementRule` e `WinCondition`, com implementações intercambiáveis |
| Condição de vitória | Verificava linha, coluna ou diagonal **inteira** do tabuleiro | Conta peças iguais seguidas a partir da última jogada (qualquer tamanho e quantidade) |
| Encapsulamento | `Board.grid` era `public` | `Board.grid` é `private` |
| Posições | Linha e coluna soltas como `int` | Classe `Position` |
| Erros | Sem exceções próprias | `InvalidConfigurationException`, `InvalidMoveException`, `InvalidPositionException` |
| Build | Sem gerenciador de dependências | Maven (`pom.xml`) com Gson, código em `src/main/java` |
| Jogos | 1 (jogo da velha) | 3 jogos pela mesma engine |

## Limitações conhecidas

- O `TurnManager` alterna os jogadores em ordem circular; a ordem dos turnos não é configurável pelo JSON.
- Existe uma condição de vitória (`ALIGNMENT`) e duas regras de posicionamento (`EMPTY_POSITION`, `GRAVITY`). Ainda não há regras de movimentação nem de captura.
- Em `players.symbols`, só o primeiro caractere de cada símbolo é usado, e símbolos repetidos não são rejeitados.
- Não há testes automatizados.
