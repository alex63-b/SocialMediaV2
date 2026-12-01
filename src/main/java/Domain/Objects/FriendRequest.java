package Domain.Objects;

import java.time.LocalDateTime;

/**
 * Represents a friend request sent by one user to another.
 */
public class FriendRequest extends Entity<Long>{
    private final Long from;
    private final Long to;
    private FriendRequestStates status;
    private final LocalDateTime date;
    /**
     * Creates a friend request.
     *
     * @param id the identifier of the friend request
     * @param from the identifier of the sending user
     * @param to the identifier of the receiving user
     * @param status the current friend-request state
     * @param date the date and time when the request was created
     */
    public FriendRequest(Long id, Long from, Long to, FriendRequestStates status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the identifier of the receiving user.
     *
     * @return the receiving user's identifier
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the identifier of the sending user.
     *
     * @return the sending user's identifier
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the current state of this friend request.
     *
     * @return the friend-request state
     */
    public FriendRequestStates getStatus() {
        return status;
    }

    /**
     * Returns the date and time when this friend request was created.
     *
     * @return the creation date and time
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Marks this friend request as rejected.
     */
    public void reject(){
        status = FriendRequestStates.REJECTED;
    }

    /**
     * Marks this friend request as approved.
     */
    public void approve(){
        status = FriendRequestStates.APPROVED;
    }
}
