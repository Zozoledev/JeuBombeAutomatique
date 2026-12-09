import view.GameSetup;
import view.TerminalView;

import java.util.Random;
import java.util.Scanner;

public class AllLauncher {
    public static final int ROWS = 12;
    public static final int COLUMNS = 15;
    public static final int PLAYERS = 4;
    public static final int WALLS = 20;
    public static final int POTIONS = 5;
    public static final boolean RANDOM_ORDER = false;
    public static final boolean PLAYER_WINDOWS = true;
    public static final boolean VIEW_TERMINAL = true;
    public static final boolean VIEW_GRAPHIC = true;

    public static void main(String[] args){
        GameSetup.Game game = GameSetup.createRandom(ROWS, COLUMNS, PLAYERS, WALLS, POTIONS, RANDOM_ORDER, new Random());
        if(VIEW_TERMINAL){
            Thread t = new Thread(() -> {
                TerminalView terminalView = new TerminalView(game.board(), game.engine(), game.players(), PLAYER_WINDOWS);
            });
            t.start();
        }
        if(VIEW_GRAPHIC){
            LaucherGraphic.begin(game);
        }
        Scanner scanner = new Scanner(System.in);
        while(!game.engine().isOver()){
            String texte = scanner.nextLine();
            if(texte.isBlank()){
                game.engine().executeRound();
            }
            if(game.engine().isOver()){
                break;
            }

        }
        scanner.close();






    }
}
