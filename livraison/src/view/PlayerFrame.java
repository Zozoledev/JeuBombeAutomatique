package view;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

import model.board.GameBoard;
import model.entities.PlayerActor;
import model.stats.Variable;
import util.observer.ModelListener;

/**
 * Fenêtre d'un joueur : la grille telle que CE joueur la voit.
 */
public class PlayerFrame extends JFrame implements ModelListener{

    private final GameBoard view;
    private final PlayerActor player;
    private final int nb;
    private final JLabel header = new JLabel();

    public PlayerFrame(GameBoard view, PlayerActor player, List<PlayerActor> players){
        super("Vue du joueur " + (players.indexOf(player) + 1));
        this.view = view;
        this.player = player;
        this.nb = players.indexOf(player) +1;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout( new BorderLayout());

        header.setOpaque(true);
        header.setForeground(Color.WHITE);
        header.setBackground(PlayerPalette.of(nb - 1));
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(header, BorderLayout.NORTH);
        add(new BoardPanel(view,players), BorderLayout.CENTER);

        player.addListener(this);
        view.addListener(this);
         addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosed(WindowEvent e) {
                player.removeListener(PlayerFrame.this);
                view.removeListener(PlayerFrame.this);
            }
        });
        updateHeader();
        setPreferredSize(new Dimension(480,480));
        pack();
    }

    @Override
    public void modelUpdate(Object source){
        updateHeader();
    }

    private void updateHeader(){
        if(view.getPositionOf(player) == null){
            header.setText("Joueur " + nb + " : éliminé");
            return;
        }
        header.setText("Joueur " + nb
                + " – énergie " + player.getStat(Variable.ENERGY.ordinal())
                + " | mines " + player.getStat(Variable.AMOUNTOFMINES.ordinal())
                + " | bombes " + player.getStat(Variable.AMOUNTOFBOMBS.ordinal())
                + " | flèches " + player.getStat(Variable.AMOUNTOFARROW.ordinal())
                + " | boucliers " + player.getStat(Variable.AMOUNTOFSHIELDS.ordinal()));
    }
}