package model.board;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface BoardGenerator {

    void generate(EditableGameBoard board);
}