package app;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import core.Game;
import exceptions.InvalidConfigurationException;

import java.io.File;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    //classe Main, bem, meio autoexplicativo ne man
    private static final String GAMES_FOLDER = "games";

    public static void main(String[] args) {
        String configPath = (args.length > 0) ? args[0] : selectConfigFile();

        if (configPath == null) {
            return;
        }

        try {
            GameLoader loader = new GameLoader();
            GameConfig config = loader.load(configPath);

            Game game = GameFactory.create(config);
            game.run();

        } catch (InvalidConfigurationException e) {
            System.out.println("Erro ao carregar o jogo:");
            System.out.println(e.getMessage());
        }
    }

    // Lista os arquivos .json da pasta games/ e deixa o usuário escolher,
    // conforme o exemplo de interface do enunciado ("Selecione o jogo: 1 - Jogo A / 2 - Jogo B")
    private static String selectConfigFile() {
        File folder = new File(GAMES_FOLDER);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null || files.length == 0) {
            System.out.println("Nenhum arquivo de configuração encontrado em '" + GAMES_FOLDER + "'.");
            return null;
        }

        Arrays.sort(files);

        System.out.println("================================");
        System.out.println("BOARD ENGINE");
        System.out.println("================================");
        System.out.println("Selecione o jogo:");
        for (int i = 0; i < files.length; i++) {
            System.out.println((i + 1) + " - " + files[i].getName());
        }

        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice < 1 || choice > files.length) {
            System.out.print("Opção: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
            } else {
                scanner.next(); // descarta entrada inválida
                System.out.println("-> Digite um número válido.");
            }
        }

        return files[choice - 1].getPath();
    }
}
