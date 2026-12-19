package Repository.DTO;

import java.time.LocalDateTime;

/**
 * Data-transfer object describing a pending friend request and its sender.
 */
public class DTOFriendRequestSender {
    private final Long userId;
    private final String userFirstName;
    private final String userLastName;
    private final LocalDateTime friendRequestDate;
    /**
     * Creates a friend-request view model.
     *
     * @param userId the sender identifier
     * @param userFirstName the sender's first name
     * @param userLastName the sender's last name
     * @param friendRequestDate the date and time of the request
     */
    public DTOFriendRequestSender(Long userId, String userFirstName, String userLastName, LocalDateTime friendRequestDate){
        this.userId = userId;
        this.userFirstName = userFirstName;
        this.userLastName = userLastName;
        this.friendRequestDate = friendRequestDate;
    }

    /**
     * Returns the sender identifier.
     *
     * @return the sender identifier
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Returns the sender's first name.
     *
     * @return the first name
     */
    public String getUserFirstName() {
        return userFirstName;
    }

    /**
     * Returns the sender's last name.
     *
     * @return the last name
     */
    public String getUserLastName() {
        return userLastName;
    }

    /**
     * Returns the date and time of the friend request.
     *
     * @return the request date and time
     */
    public LocalDateTime getFriendRequestDate() {
        return friendRequestDate;
    }
}
