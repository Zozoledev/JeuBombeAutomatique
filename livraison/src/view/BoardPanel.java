package view;

import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.JPanel;

import model.board.*;
import model.entities.*;
import model.stats.*;
import util.observer.*;

/**
 * Dessine une grille de jeu et se redessine à chaque changement du plateau qu'on lui donne.
 * Le même composant sert pour la vue complètet pour la vue d'un joueur
 */
public class BoardPanel extends JPanel implements ModelListener{

    private static final int PREFERRED_CELL = 38;
    private static final Color BACKGROUND = new Color(60, 60, 65);
    private static final Color GRASS_LIGHT = new Color(225, 235, 215);
    private static final Color GRASS_DARK = new Color(215,225,200);
    private static final Color SHIELD = new Color(90, 200, 255);
    private static final String EMOJI = "Segoe UI Emoji";
    private static final String UNKNOWN = "?";
    private final GameBoard board;
    private final List<PlayerActor> players;

    public BoardPanel(GameBoard board, List<PlayerActor> players){
        this.board = Objects.requireNonNull(board, "Le borad ne peut etre null");
        this.players = List.copyOf(Objects.requireNonNull(players,"players ne peut etre null"));
        setBackground(BACKGROUND);
        board.addListener(this);
    }

    @Override
    public Dimension getPreferredSize(){
        return new Dimension(board.getColumnSize() * PREFERRED_CELL, board.getRowSize() * PREFERRED_CELL);
    }

    @Override
    public Dimension getMinimumSize(){
        return new Dimension(board.getColumnSize() * 12, board.getRowSize() * 12);
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g); //Efface le Pannel
        Graphics2D g2 = (Graphics2D) g.create(); //Copie du contexte graphic
        try{ //anticrénelage
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintBoard(g2); //dessin
        }
        finally{
            g2.dispose(); // libère la copie
        }
    }

    private void paintBoard(Graphics2D g2){
        int rows = board.getRowSize();
        int col = board.getColumnSize();
        int cell = Math.max(1, Math.min(getWidth() / col, getHeight() / rows));
        int oX = (getWidth() - cell * col) / 2;
        int oY = (getHeight() - cell * rows) / 2;
        for(int y = 0; y < rows; y++){
            for( int x = 0; x < col; x++){
                int px = oX + x * cell;
                int py = oY + y * cell;
                g2.setColor((x+y)%2 == 0 ? GRASS_LIGHT : GRASS_DARK);
                g2.fillRect(px, py, cell, cell);
                BoardElement ele = board.getElementAt(new Position(y,x));
                if(ele != null){
                    paintElement(g2, ele, px, py, cell);
                }
            }
        }
    }

    private void paintElement(Graphics2D g2, BoardElement ele, int px, int py, int cell){
        if(ele instanceof AbstractGameActor){
            paintPlayer(g2, ele, px, py, cell);
        }
        else if(ele instanceof Wall){
            paintWall(g2, px, py, cell);
        }
        else{
            paintSprite(g2, ele, px, py, cell);
            if(ele instanceof Bomb){
                paintCountdown(g2, (Bomb) ele, px, py, cell);
            }
        }
        paintHiddenMarker(g2, ele, px, py, cell);
    }
    
    private void paintPlayer(Graphics2D g2, BoardElement player, int px, int py, int cell){
        int index = players.indexOf(player);
        int marg = Math.max(2,cell/8);
        int diam = cell - 2* marg;
        g2.setColor(PlayerPalette.of(index));
        g2.fillOval(px + marg, py + marg, diam, diam);
        if(isShield(player)){
            g2.setColor(SHIELD);
            g2.setStroke(new BasicStroke(Math.max(2f, cell / 10f)));
            g2.drawOval(px + 1, py + 1, cell - 3, cell - 3);
        }
        g2.setColor(Color.white);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, cell/2)));
        drawCenter(g2, index >= 0 ? String.valueOf(index + 1) : UNKNOWN, px, py, cell, cell);
        paintEnergy(g2, player, px, py, cell);
    }

    private boolean isShield(BoardElement ele){
        if(!(ele instanceof StatHolder)){
            return false;
        }
        StatHolder holder = (StatHolder) ele;
        int shield = Variable.SHIELDED.ordinal();
        return holder.hasStat(shield) && holder.getStat(shield) > 0;
    }

    private void paintEnergy(Graphics2D g2, BoardElement ele, int px, int py, int cell) {
        if(!(ele instanceof StatHolder)){
            return;
        }
        StatHolder holder = (StatHolder) ele;
        int energy = Variable.ENERGY.ordinal();
        if(!holder.hasStat(energy) || cell < 20){
            return;
        }
        double ratio = (double) holder.getStat(energy) / StatRegistry.MAIN_REGISTRY.getValue(Variable.ENERGY);
        ratio = Math.max(0, Math.min(1, ratio));
        int barWidth = cell - 6;
        int barHeight = Math.max(3, cell / 12);
        int barY = py + cell - barHeight - 1;
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRect(px + 3, barY, barWidth, barHeight);
        g2.setColor(ratio > 0.5 ? new Color(60, 190, 90) : ratio > 0.25 ? new Color(240, 170, 40) : new Color(220, 60, 60));
        g2.fillRect(px + 3, barY, (int) Math.round(barWidth * ratio), barHeight);
    }

    private void paintWall(Graphics2D g2, int px, int py, int cell){
        g2.setColor(new Color(150, 100, 70));
        g2.fillRect(px, py, cell, cell);
        g2.setColor( new Color(95,60,45));
        g2.setStroke(new BasicStroke(1f));
        int rowHeight = cell / 3;
        for(int row = 0; row < 3; row++){
            int y = py + row * rowHeight;
            int shift = (row % 2 == 0) ? cell / 2 : cell / 4;
            g2.drawLine(px, y, px + cell, y);
            g2.drawLine(px + shift, y, px + shift, y + rowHeight);
        }
        g2.drawRect(px, py, cell -1, cell -1);
    }

    private void paintSprite(Graphics2D g2, BoardElement ele, int px, int py, int cell){
        String sprite = Sprite.getSprite().get(ele.getClass());
        if( ele instanceof EnergyPotion){
            g2.setColor(new Color(240, 0, 0));
        }
        else{
            g2.setColor(Color.BLACK);
        }
        g2.setFont(new Font(EMOJI, Font.PLAIN, Math.max(10, cell * 6 / 10)));
        drawCenter(g2, sprite != null ? sprite : UNKNOWN, px, py, cell, cell);
    }

    private void paintCountdown(Graphics2D g2, Bomb bomb, int px, int py, int cell){
        int size = Math.max(10, cell * 4 / 10);
        int bx = px + cell - size - 1;
        int by = py + cell - size - 1;
        g2.setColor(new Color(200, 40, 40));
        g2.fillOval(bx, by, size, size);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, size * 7 / 10)));
        drawCenter(g2, String.valueOf(bomb.getRemainingTurns()), bx, by, size, size);
    
    }

    private void paintHiddenMarker(Graphics2D g2, BoardElement ele, int px, int py, int cell){
        Set<BoardElement> owners = ele.getOwners();
        if(owners == null || owners.isEmpty()){
            return;
        }
        BoardElement owner = owners.iterator().next();
        g2.setColor(PlayerPalette.of(players.indexOf(owner)));
        g2.setStroke(new BasicStroke(Math.max(2f, cell / 14f)));
        g2.drawRect(px + 1, py + 1, cell - 3, cell - 3);
    }


    private void drawCenter(Graphics2D g2, String text, int x, int y, int width, int height) {
        FontMetrics metrics = g2.getFontMetrics();
        int tx = x + (width - metrics.stringWidth(text)) / 2;
        int ty = y + (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(text, tx, ty);
    }

    @Override
    public void modelUpdate(Object source) {
        repaint();
    }
}