package view;

import model.board.GameBoard;
import model.engine.GameEngine;
import model.entities.PlayerActor;
import util.observer.ModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Fenêtre principale : le jeu dans son intégralité (y compris les mines et bombes privées), la
 * liste des combattants avec leur énergie et leurs munitions, et le bouton « Suivant ».
 * Les autres fenêtres, une par joueur, sont des {@link PlayerFrame}.
 */
public class GraphicalView extends JFrame implements ModelListener {

    private final GameBoard board;
    private final List<PlayerActor> players;
    private final GameEngine engine;

    private final JButton next = new JButton("Tour suivant");
    private final JLabel status = new JLabel();

    public GraphicalView(GameBoard board, List<PlayerActor> players, GameEngine engine) {
        super("Jeu de Strategy tour par tour");

        this.board = board;
        this.players = List.copyOf(players);
        this.engine = engine;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(new BoardPanel(board, this.players), BorderLayout.CENTER);
        add(createFighterTable(), BorderLayout.EAST);

        board.addListener(this);
        updateStatus();
        pack();

        setMinimumSize(new Dimension(650, 450));
        setLocationRelativeTo(null);
    }

    private JPanel createHeader(){
        next.addActionListener(e -> {engine.executeRound();updateStatus();}); // click joue un tour
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.add(next, BorderLayout.WEST);
        header.add(status, BorderLayout.CENTER);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        return header; 
    }
 

    private JScrollPane createFighterTable(){
        FighterTableModel model = new FighterTableModel(board, players);
        JTable table = new JTable(model);
        table.setDefaultRenderer(Object.class, model.createPlayerRenderer());
        table.setDefaultRenderer(Integer.class, model.createPlayerRenderer());
        table.setRowHeight(24);
        table.setEnabled(false);
        int[] widths = {80, 62, 62, 52, 58, 58, 72};
        for(int i = 0; i < widths.length; i++){
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(450, 200));
        return scroll;
    }


    @Override
    public void modelUpdate(Object source){
        updateStatus();
    }

    private void updateStatus(){
        int alive = 0;
        PlayerActor lastAlive = null;
        for (PlayerActor player : players){
            if (board.getPositionOf(player) != null){
                alive++;
                lastAlive = player;
            }
        }
        next.setEnabled(!engine.isOver()); //fin de partie quand le moteur dit : plus rien à faire jouer
        if (engine.isOver()){
            status.setText("Partie terminée – " + (lastAlive == null? "plus personne en vie" : "gagnant : Joueur " + (players.indexOf(lastAlive) + 1)));
        }
        else{
            status.setText(alive + " joueurs en vie");
        }
    }
}