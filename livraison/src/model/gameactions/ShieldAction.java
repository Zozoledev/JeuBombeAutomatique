package model.gameactions;

import java.util.Objects;

import model.stats.StatHolder;
import model.stats.Variable;

/**
 * Active le bouclier de l'acteur : SHIELDED passe à 1.
 *
 * Tant que SHIELDED > 0, DamageAction n'inflige aucun dégât à l'acteur.
 * Le bouclier est retiré au début du tour suivant de l'acteur (voir AbstractGameActor.makeAction),
 * il protège donc pendant un tour complet.
 */
public class ShieldAction implements GameAction {

    private static final String NULL_ACTOR_MESSAGE = "The actor must not be null";

    private final StatHolder actor;

    /**
     * Construit l’élément correspondant.
     * @param actor l'acteur concerné
     */
    public ShieldAction(StatHolder actor) {
        this.actor = Objects.requireNonNull(actor, NULL_ACTOR_MESSAGE);
    }

    /** Valide si l'acteur peut porter un bouclier et n'en a pas déjà un actif. */
    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {
        int shielded = Variable.SHIELDED.ordinal();

        return actor.hasStat(shielded) && actor.getStat(shielded) <= 0;
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if (!isValid()) {
            return;
        }

        int shielded = Variable.SHIELDED.ordinal();
        actor.modifyStat(shielded, 1 - actor.getStat(shielded));
    }
}
