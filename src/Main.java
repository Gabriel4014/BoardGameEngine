public class Main {

    public static void main() {

        Game jogoDaVelha = new Game(
            "JogoDaVelha",
            "Connect3",
                "freePlacement",
                "X-O",
                3,
                3,
                2
        );

        jogoDaVelha.initialize();
        jogoDaVelha.run();

    }

}