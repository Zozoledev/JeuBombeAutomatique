package view;

import model.engine.ActionMaker;
import model.entities.AbstractEntity;

import model.entities.*;

import javax.lang.model.type.NullType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sprite {
    private static Map<Class, String> sprite = null;

    private Sprite(){

    }

    public static Map<Class, String> getSprite(){
        if(sprite == null){
            sprite = new HashMap<>();
            sprite.put(Bomb.class, "\uD83D\uDCA3");
            sprite.put(Wall.class, "\uD83E\uDDF1");
            sprite.put(EnergyPotion.class, "\u2764\uFE0F");
            sprite.put(NullType.class, "\uD83C\uDF3F");
            sprite.put(Mine.class, "\uD83E\uDDE8");
            sprite.put(PlayerActor.class, "\uD83D\uDC64");

        }
        return sprite;
    }


}


