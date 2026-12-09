package app;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import core.Game;
import exceptions.InvalidConfigurationException;
import ui.ConsoleView;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

/**
 * Ponto de entrada da aplicação Board Game Engine.
 * Permite executar um arquivo de configuração JSON passado por argumento
 * ou escolher interativamente um jogo na pasta {@code games/}.
 */
public class Main {

    private static final Path GAMES_DIR = Paths.get("games");

    public static void main(String[] args) {
        // Garante saída em UTF-8 para reduzir problemas de acentuação em terminais (especialmente no Windows)
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            Path configPath = resolveConfigPath(args, scanner);
            if (configPath == null) {
                return;
            }

            GameLoader loader = new GameLoader();
            GameConfig config = loader.load(configPath);

            Game game = GameFactory.create(config, new ConsoleView(System.out, scanner));
            game.run();

        } catch (InvalidConfigurationException e) {
            // Exibe mensagem amigável sem expor stack trace ao usuário
            System.err.println("Erro de configuração: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro inesperado durante a execução: " + e.getMessage());
        }
    }

    private static Path resolveConfigPath(String[] args, Scanner scanner) throws IOException, InvalidConfigurationException {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return Paths.get(args[0].trim());
        }

        if (!Files.exists(GAMES_DIR) || !Files.isDirectory(GAMES_DIR)) {
            throw new InvalidConfigurationException("Diretório '" + GAMES_DIR + "' não encontrado.");
        }

        List<Path> jsonFiles;
        try (Stream<Path> stream = Files.list(GAMES_DIR)) {
            jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()))
                    .toList();
        }

        if (jsonFiles.isEmpty()) {
            throw new InvalidConfigurationException("Nenhum arquivo .json encontrado em '" + GAMES_DIR + "'.");
        }

        System.out.println("=== BOARD GAME ENGINE ===");
        System.out.println("Escolha um jogo disponível:");
        for (int i = 0; i < jsonFiles.size(); i++) {
            System.out.println((i + 1) + ") " + jsonFiles.get(i).getFileName());
        }
        System.out.println("0) Sair");

        while (true) {
            System.out.print("Opção: ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice == 0) {
                    System.out.println("Encerrando...");
                    return null;
                }
                if (choice >= 1 && choice <= jsonFiles.size()) {
                    return jsonFiles.get(choice - 1);
                }
                System.out.println("Opção inválida. Digite um número entre 0 e " + jsonFiles.size() + ".");
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite apenas um número inteiro.");
            }
        }
    }
}