package Repository.DTO;

import java.time.LocalDateTime;

/**
 * Data-transfer object describing a friendship and its friend.
 */
public class DTOFriendship {
    private final Long friendId;
    private final String friendFirstName;
    private final String friendLastName;
    private final LocalDateTime friendshipDate;
    /**
     * Creates a friendship view model.
     *
     * @param friendId the friend's identifier
     * @param friendFirstName the friend's first name
     * @param friendLastName the friend's last name
     * @param friendshipDate the date and time the friendship was created
     */
    public DTOFriendship(Long friendId, String friendFirstName, String friendLastName, LocalDateTime friendshipDate){
        this.friendId = friendId;
        this.friendFirstName = friendFirstName;
        this.friendLastName = friendLastName;
        this.friendshipDate = friendshipDate;
    }

    /**
     * Returns the friend's identifier.
     *
     * @return the friend identifier
     */
    public Long getFriendId() {
        return friendId;
    }

    /**
     * Returns the friend's first name.
     *
     * @return the first name
     */
    public String getFriendFirstName() {
        return friendFirstName;
    }

    /**
     * Returns the friend's last name.
     *
     * @return the last name
     */
    public String getFriendLastName() {
        return friendLastName;
    }

    /**
     * Returns the date and time the friendship was created.
     *
     * @return the friendship date and time
     */
    public LocalDateTime getFriendshipDate() {
        return friendshipDate;
    }
}
