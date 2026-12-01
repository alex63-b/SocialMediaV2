package Controller.Observers;

/**
 * Observer contract for components that refresh after model changes.
 */
public interface MVCObserver {
    /**
     * This function handles a repository update notification.
     */
    void update();
}
