package Controller.Observers;

import util.event.EntityChangeEvent;
import util.event.Event;

/**
 * Observer contract for components that refresh after model changes.
 */
public interface MVCObserver<E extends Event> {
    /**
     * This function handles a repository update notification.
     *
     * @param newEvent a new event that is handled by the update.
     */
    void update(E newEvent);
}
