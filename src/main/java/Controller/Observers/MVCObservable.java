package Controller.Observers;

import Domain.Objects.Entity;
import Repository.Observer.FriendshipObserver;
import util.event.EntityChangeEvent;
import util.event.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for model components that notify MVC observers about updates.
 */
public class MVCObservable<E extends Event> {
    private final List<MVCObserver<E>> observers;
    /**
     * Creates an observable component with no registered observers.
     */
    protected MVCObservable(){
        observers = new ArrayList<>();
    }
    /**
     * This function registers an observer to receive repository updates.
     * @param new_observer the observer to register;
     */
    public void addObserver(MVCObserver<E> new_observer){
        observers.add(new_observer);
    }

    /**
     * This function removes an observer from the repository's notifications.
     * @param deleted_observer the observer to remove;
     */
    public void removeObserver(MVCObserver<E> deleted_observer){
        observers.remove(deleted_observer);
    }

    /**
     * This function notifies all registered observers about a repository update.
     */
    protected void notifyObservers(E event){
        observers.forEach((observer) -> observer.update(event));
    }
}
