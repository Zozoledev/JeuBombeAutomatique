package util.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractListanableModel implements ListanableModel {
    private final List<ModelListener> listeners = new ArrayList<>();

    @Override
    public void addListener(ModelListener l) {
        listeners.add(l);

    }

    @Override
    public void removeListener(ModelListener l) {
        listeners.remove(l);
    }

    protected void fireChangement(){
        // copie : un écouteur peut se désabonner pendant la notification
        for(ModelListener l : new ArrayList<>(listeners)){
            l.modelUpdate(this);
        }
    }
}
