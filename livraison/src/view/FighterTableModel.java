package view;

import java.awt.*;
import java.util.List;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.table.*;

import model.board.GameBoard;
import model.entities.PlayerActor;
import model.stats.Variable;
import util.observer.ModelListener;

/**
 * une ligne par joueur, énergie et munitions à jour.
 */
public class FighterTableModel extends AbstractTableModel implements ModelListener{

    private static final String[] COLUMNS = {"Joueur", "État", "Énergie", "Mines", "Bombes", "Flèches", "Boucliers"};
    private final GameBoard board;
    private final List<PlayerActor> players;

    public FighterTableModel(GameBoard board, List<PlayerActor> players){
        this.board = board;
        this.players = List.copyOf(players);
        board.addListener(this);
        for(PlayerActor player : this.players){
            player.addListener(this);
        }
    }

    @Override
    public int getRowCount(){
        return players.size();
    }

    @Override
    public int getColumnCount(){
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column){
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column){
        return column >= 2 ? Integer.class : String.class;
    }

    /** Un joueur est en jeu tant qu'il est sur le plateau. */
    private boolean isAlive(PlayerActor player){
        return board.getPositionOf(player) != null;
    }

    @Override
    public Object getValueAt(int row, int column){
        PlayerActor player = players.get(row);

        switch (column){
            case 0:
                return "Joueur " + (row + 1);
            case 1:
                return isAlive(player) ? "En jeu" : "Éliminé";
            case 2:
                return player.getStat(Variable.ENERGY.ordinal());
            case 3:
                return player.getStat(Variable.AMOUNTOFMINES.ordinal());
            case 4:
                return player.getStat(Variable.AMOUNTOFBOMBS.ordinal());
            case 5:
                return player.getStat(Variable.AMOUNTOFARROW.ordinal());
            case 6:
                return player.getStat(Variable.AMOUNTOFSHIELDS.ordinal());
            default:
                throw new IllegalArgumentException("Colonne Inconnue: " + column);
        }
    }

    @Override
    public void modelUpdate(Object source){
        fireTableDataChanged();
    }

    public TableCellRenderer createPlayerRenderer(){
        return new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent( table, value, selected, focus, row, column);
                if(column == 0){
                    label.setForeground(PlayerPalette.of(row));
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                }
                else{
                    label.setForeground(isAlive(players.get(row)) ? table.getForeground() : Color.GRAY);
                }
                return label;
            }
        };
    }
}
