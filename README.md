# Board Game Engine

Motor de jogos de tabuleiro em **Java** orientado a objetos e dirigido por configuração (**JSON**). A engine desacopla o loop da partida das regras específicas de cada jogo, permitindo criar novos jogos apenas adicionando arquivos `.json` ou registrando novas regras polimórficas.

---

## Como o Projeto Funciona

O fluxo de execução da aplicação segue quatro etapas principais:

1. **Entrada e Seleção (`Main`):** ao iniciar, o programa verifica se o caminho de um arquivo `.json` foi passado por argumento na linha de comando. Caso contrário, lista os arquivos `.json` disponíveis na pasta `games/` em um menu interativo no terminal.
2. **Leitura e Validação (`GameLoader` & `GameConfig`):** o arquivo escolhido é lido em `UTF-8` e desserializado com **Gson** para `GameConfig`. Antes de iniciar qualquer partida, o `GameLoader` valida a sintaxe do JSON, as dimensões do tabuleiro, a quantidade e unicidade dos símbolos dos jogadores e a coerência das regras configuradas.
3. **Montagem Polimórfica (`GameFactory`):** a fábrica instancia o `Board`, os objetos `Player`, o `TurnManager` e resolve dinamicamente as implementações de `PlacementRule` e `WinCondition` a partir dos identificadores definidos no JSON (como `EMPTY_POSITION`, `GRAVITY` e `ALIGNMENT`).
4. **Loop da Partida (`Game`):** a classe `Game` gerencia os turnos sem conhecer regras concretas de nenhum jogo específico:
    * Exibe o estado atual do tabuleiro e o jogador da vez.
    * Delega a leitura e validação da jogada à `PlacementRule` ativa (`requiresRowInput()` e `resolveMove(...)`).
    * Posiciona a peça no `Board` e consulta `WinCondition.isGameWon(...)` ou `Board.isFull()` para encerrar com vitória ou empate.

---

## Estrutura do Projeto

O projeto segue o layout padrão Maven (`src/main/java`), separado por responsabilidade:

```text
BoardGameEngine/
├── games/                  # Configurações .json dos jogos disponíveis
├── pom.xml                 # Configuração Maven, Java 21, UTF-8 e dependência Gson
├── README.md
└── src/
    └── main/
        └── java/
            ├── app/
            │   └── Main.java                         # Ponto de entrada e menu de seleção
            ├── config/
            │   ├── GameConfig.java                   # Modelo de dados do JSON
            │   ├── GameFactory.java                  # Fábrica polimórfica de regras e partida
            │   └── GameLoader.java                   # Leitura e validação de configuração
            ├── core/
            │   ├── Board.java                        # Grade do tabuleiro e renderização
            │   ├── Game.java                         # Orquestrador do ciclo de vida da partida
            │   ├── Piece.java                        # Peça com símbolo e dono
            │   ├── Player.java                       # Identidade imutável do jogador
            │   └── Position.java                     # Coordenada imutável (linha, coluna)
            ├── exceptions/
            │   ├── InvalidConfigurationException.java # Erros de arquivo/JSON inválido
            │   ├── InvalidMoveException.java          # Jogadas bloqueadas pelas regras
            │   └── InvalidPositionException.java      # Coordenadas fora dos limites
            ├── rules/
            │   ├── AlignmentWinCondition.java         # Vitória por alinhamento consecutivo
            │   ├── EmptyPositionPlacementRule.java    # Posicionamento livre em casa vazia
            │   ├── GravityPlacementRule.java          # Queda por gravidade na coluna
            │   ├── PlacementRule.java                 # Interface de regra de posicionamento
            │   └── WinCondition.java                  # Interface de condição de vitória
            └── turns/
                ├── Turn.java                          # Registro do turno atual e jogador ativo
                └── TurnManager.java                   # Controle cíclico dos turnos
```

---

## Compilação com Maven

O projeto utiliza o **Apache Maven** como ferramenta de build e gerenciamento de dependências, centralizado no arquivo `pom.xml` na raiz do repositório. Durante o processo de compilação, o Maven realiza as seguintes etapas:

* **Gerenciamento de dependências:** resolve e baixa automaticamente a biblioteca **Gson** (`com.google.code.gson:gson`), eliminando a necessidade de incluir arquivos `.jar` manualmente no repositório.
* **Padronização do ambiente (`Java 21` e `UTF-8`):** garante que o compilador (`javac`) utilize a release **Java 21** (`<maven.compiler.release>21</maven.compiler.release>`) e a codificação **UTF-8** (`<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>`), preservando a acentuação das mensagens em português em diferentes sistemas operacionais.
* **Ciclo de build e empacotamento:** compila os arquivos-fonte de `src/main/java` para bytecode (`.class`) no diretório isolado `target/classes/`, valida a integridade das referências entre os pacotes (`app`, `config`, `core`, `exceptions`, `rules`, `turns`) e permite a execução padronizada via `exec-maven-plugin` (`app.Main`).