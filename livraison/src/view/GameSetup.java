package view;

import java.util.*;
import java.util.function.Function;
import model.board.*;
import model.engine.*;
import model.entities.*;
import model.generators.*;
import model.orders.*;
import model.session.SessionManager;
import model.stats.StatRegistry;

public class GameSetup{

    private static final int PLAYER_PHASE_INDEX = 0;

    public static final class Game {
        private final EditableGameBoard board;
        private final List<PlayerActor> players;
        private final SessionManager sessions;
        private final GameEngine engine;

        public Game(EditableGameBoard board, List<PlayerActor> players, SessionManager sessions, GameEngine engine) {
            this.board = board;
            this.players = players;
            this.sessions = sessions;
            this.engine = engine;
        }

        public EditableGameBoard board(){
            return board;
        }

        public List<PlayerActor> players(){
            return players;
        }

        public SessionManager sessions(){
            return sessions;
        }

        public GameEngine engine() {
            return engine;
        }

        public GameBoard viewOf(PlayerActor player){
            GameBoard view = sessions.getProxy(player);
            if (view == null) {
                throw new IllegalArgumentException("ce joueuer n'est plus en jeu");
            }
            return view;
        }
    }

    private GameSetup(){
    }


    public static Game createRandom(int rows, int columns, int playerCount, int wallCount, int potionCount, boolean randomOrder, Random random){
        Objects.requireNonNull(random, "le random generator ne doit pas etre null");
        return assemble(rows, columns, playerCount, randomOrder, random,players -> new RandomBoardGenerator(players, wallCount, potionCount, new Random(random.nextLong())));
    }

    public static Game createFromDefaultLevel(int playerCount, boolean randomOrder, Random random) {
        Objects.requireNonNull(random, "The random generator must not be null");
        List<String> level = FixedBoardGenerator.DEFAULT_LEVEL;
        return assemble(level.size(), level.get(0).length(), playerCount, randomOrder, random,
                players -> new FixedBoardGenerator(players, level));
    }

    static int defaultLevelMaxPlayers(){
        int spots = 0;
        for(String row : FixedBoardGenerator.DEFAULT_LEVEL){
            for(char c : row.toCharArray()){
                if(c == FixedBoardGenerator.PLAYER){
                    spots++;
                }
            }
        }
        return spots;
    }

    static int freeCells(int rows, int columns, int playerCount) {
        return Math.max(0, rows * columns - playerCount);
    }

    private static Game assemble(int rows, int columns, int playerCount, boolean randomOrder, Random random, Function<List<PlayerActor>, BoardGenerator> generatorFor) {
        if(playerCount < 1){
            throw new IllegalArgumentException("Il faut au moins un joueur.");
        }
        EditableGameBoard board = new DoubleMapBoard(rows, columns);
        SessionManager sessions = new SessionManager(board);
        OrderMaker<PlayerActor> playerOrder = randomOrder ? new RandomOrder<PlayerActor>(new ArrayList<>(), new Random(random.nextLong())) : new FixedOrder<PlayerActor>(new ArrayList<>());
        OrderedGamePhase<PlayerActor> playerPhase = new OrderedGamePhase<>(PlayerActor.class, board, 0, playerOrder);
        OrderedGamePhase<Bomb> bombPhase = new OrderedGamePhase<>(Bomb.class, board, 0, new FixedOrder<Bomb>(new ArrayList<>()));
        GameEngine engine = new GameEngine(List.<GamePhase<?>>of(playerPhase, bombPhase), PLAYER_PHASE_INDEX);
        List<PlayerActor> players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            players.add(PlayerActor.createPlayer(StatRegistry.MAIN_REGISTRY, board, new RandomActionProvider(new Random(random.nextLong()))));
        }
        generatorFor.apply(players).generate(board);
        return new Game(board, List.copyOf(players), sessions, engine);
    }
}
