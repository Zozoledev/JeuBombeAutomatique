package view;

import model.entities.*;
import org.junit.jupiter.api.Test;

import javax.lang.model.type.NullType;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SpriteTest {

    @Test
    void TestgetSprite() {
        Map<Class, String> sprite = Sprite.getSprite();
        assertEquals(sprite.get(Bomb.class), "\uD83D\uDCA3");
        assertEquals(sprite.get(Wall.class), "\uD83E\uDDF1");
        assertEquals(sprite.get(EnergyPotion.class), "\uD83E\uDDEA");


    }
}