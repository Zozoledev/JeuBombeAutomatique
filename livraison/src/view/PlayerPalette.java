package view;

import java.awt.Color;

/**
 * Une couleur par joueur
 */
final class PlayerPalette {

    private static final Color[] COLORS = {
            new Color(50, 120, 245),
            new Color(220, 60, 60),
            new Color(40, 160, 90),
            new Color(240, 150, 30),
            new Color(150, 80, 200),
            new Color(0, 160, 170),
            new Color(230, 90, 160),
            new Color(140, 100, 60)
    };

    private PlayerPalette(){
    }

    static Color of(int index){
        return COLORS[Math.floorMod(index, COLORS.length)];
    }
}
