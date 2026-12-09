package model.stats;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface StatHolder {

     int getStat(int id);
     void modifyStat(int id, int value);
     boolean hasStat(int id);

}
