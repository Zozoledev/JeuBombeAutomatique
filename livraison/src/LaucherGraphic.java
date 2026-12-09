import java.util.Random;
import java.util.List;
 
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import model.entities.PlayerActor;
import view.*;
 

public class LaucherGraphic{

    private static final int ROWS = AllLauncher.ROWS;
    private static final int COLUMNS = AllLauncher.COLUMNS;
    private static final int PLAYERS = AllLauncher.PLAYERS;
    private static final int WALLS = AllLauncher.WALLS;
    private static final int POTIONS = AllLauncher.POTIONS;
    private static final boolean RANDOM_ORDER = AllLauncher.RANDOM_ORDER;
    private static final boolean PLAYER_WINDOWS = AllLauncher.PLAYER_WINDOWS;
 
    public static void begin(GameSetup.Game game){
        SwingUtilities.invokeLater(() -> {start(game);});
    }
 
    private static void start(GameSetup.Game game){

            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // on garde l'apparence par défaut
            }

            Thread view = new Thread(() -> {
                new GraphicalView(game.board(), game.players(), game.engine()).setVisible(true);
            });
            view.start();


            if(PLAYER_WINDOWS){
                List<PlayerActor> players = game.players();
                for (int i = 0; i < players.size(); i++) {
                    int finalI = i;
                    Thread t = new Thread(() -> {
                    PlayerFrame frame = new PlayerFrame(game.viewOf(players.get(finalI)), players.get(finalI), players);
                    frame.setLocation(40 + finalI * 36, 60 + finalI * 36);
                    frame.setVisible(true);
                    });
                    t.start();
                }
            }



    }
}

/**
 * compilation : javac -d build $(find src -name "*.java")
 * execution : java -cp build LaucherGraphic
 */