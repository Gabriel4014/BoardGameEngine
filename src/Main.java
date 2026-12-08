public class Main {

    public static void main() {

        Game jogoDaVelha = new Game(
            "JogoDaVelha",
            "Align",
                "freePlacement",
                "X-O",
                3,
                3,
                2
        );

        jogoDaVelha.run();

    }

}