package view;



import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.GameBoard;
import model.board.Position;
import model.engine.GameEngine;
import model.entities.PlayerActor;
import model.observer.MatrixListener;
import model.stats.StatHolder;
import model.stats.StatRegistry;
import model.stats.Variable;
import util.observer.ModelListener;

import javax.lang.model.type.NullType;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class TerminalView implements ModelListener {

    private final int GRowSize;
    private final int GColumnSize;
    private final GameBoard gameBoard;
    private final List<StatHolder> stat;
    private final GameEngine gameEngine;
    private final List<PlayerActor> playerActors;
    private final boolean playerView;

    public TerminalView(GameBoard gameBoard, GameEngine gameEngine, List<PlayerActor> playerActors, boolean playerView){

        this.GRowSize = gameBoard.getRowSize();
        this.GColumnSize = gameBoard.getColumnSize();
        this.gameBoard = gameBoard;
        this.stat = new ArrayList<>();
        gameBoard.addListener(this);
        this.gameEngine = gameEngine;
        gameEngine.executeRound();
        this.playerActors = playerActors;
        for(PlayerActor pa : playerActors){

            stat.add((StatHolder) pa);
        }
        this.playerView = playerView;


    }

    private void returnStat(int id){

        for(StatHolder statHolder : this.stat){
            System.out.printf("%-8.8s |", statHolder.getStat(id));

        }
        System.out.printf("\n");

    }

    private void viewPlayer(){

        if(this.playerActors != null && this.playerView) {
            for (int i = 0; i < this.playerActors.size(); i++) {
                PlayerActor playerActor = this.playerActors.get(i);
                if (playerActor.getStat(Variable.ENERGY.ordinal()) > 0) {
                    System.out.printf("-----------------------------------------------\n");
                    System.out.printf("VIEW PLAYER %d \nEnergie : %d \nBombe : %d\nArrow : %d\nMines : %d\n", i, playerActor.getStat(Variable.ENERGY.ordinal()), playerActor.getStat(Variable.AMOUNTOFBOMBS.ordinal()), playerActor.getStat(Variable.AMOUNTOFARROW.ordinal()), playerActor.getStat(Variable.AMOUNTOFMINES.ordinal()));
                    System.out.printf("-----------------------------------------------\n");

                    GameBoard gameBoard1 = this.playerActors.get(i).getProxy();
                    for (int x = 0; x < this.GRowSize; x++) {
                        for (int y = 0; y < this.GColumnSize; y++) {
                            Position position = new Position(x, y);
                            BoardElement boardElement = gameBoard1.getElementAt(position);
                            if (boardElement == null) {
                                System.out.printf(Sprite.getSprite().get(NullType.class));
                            } else {
                                if (Sprite.getSprite().containsKey(boardElement.getClass())) {
                                    System.out.printf(Sprite.getSprite().get(boardElement.getClass()));
                                } else {
                                    System.out.printf("PLACE HOLDER " + boardElement.getClass());
                                }

                            }

                        }
                        System.out.printf("\n");
                    }

                }
                System.out.printf("-----------------------------------------------\n");
            }
        }
    }

    @Override
    public void modelUpdate(Object source) {

        System.out.print("\033[H\033[2J");
        System.out.print("\033c");
        System.out.flush();

        if(this.stat.size() > 0){
            System.out.printf("\033[4m%-20.20s\033[0m |", "Statistique");
            for(int i = 0; i < this.stat.size(); i++){
                String text = "Player " + i;
                System.out.printf("%-8.8s |", text);
            }
            System.out.printf("\n");
            System.out.printf("%-21.21s|", "Energie : ") ;
            returnStat(Variable.ENERGY.ordinal());
            System.out.printf("%-21.21s|", "Damage :");
            returnStat(Variable.DAMAGE.ordinal());
            System.out.printf("%-21.21s|" ,"Action cost :");
            returnStat(Variable.ACTIONCOST.ordinal());
            System.out.printf("%-21.21s|" , "Amount of bombs :");
            returnStat(Variable.AMOUNTOFBOMBS.ordinal());
            System.out.printf("%-21.21s|" , "Amount of Mine : ");
            returnStat(Variable.AMOUNTOFMINES.ordinal());
            System.out.printf("%-21.21s|" , "Amount of arrow : ");
            returnStat(Variable.AMOUNTOFARROW.ordinal());
            System.out.printf("%-21.21s|" , "Shoot range : ");
            returnStat(Variable.SHOOTRANGE.ordinal());
            System.out.printf("%-21.21s|" , "Amount Of shield : ");
            returnStat(Variable.AMOUNTOFSHIELDS.ordinal());



        }

        for(int i = 0; i < this.GRowSize; i++){
            for(int j = 0; j < this.GColumnSize; j++) {
                Position position = new Position(i, j);
                BoardElement boardElement = this.gameBoard.getElementAt(position);
                if (boardElement == null) {
                    System.out.printf(Sprite.getSprite().get(NullType.class));
                } else {
                    if (Sprite.getSprite().containsKey(boardElement.getClass())) {
                        System.out.printf(Sprite.getSprite().get(boardElement.getClass()));
                    } else {
                        System.out.printf("PLACE HOLDER " + boardElement.getClass());
                    }

                }
            }
            System.out.printf("\n");

        }
        viewPlayer();

    }

//    javac -d out_test $(find livraison/src -name "*.java")
//    java -cp out_test Launcher
}
