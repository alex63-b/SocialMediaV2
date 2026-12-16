package Service.Records;

import java.time.LocalDateTime;

/**
 * Stores two users and the date and state of their friendship or friend request.
 *
 * @param firstNameUser1 the first user's first name
 * @param nameUser1 the first user's last name
 * @param firstNameUser2 the second user's first name
 * @param nameUser2 the second user's last name
 * @param state the friendship or friend-request state
 * @param date the date associated with the record
 */
public record FriendDateRecord(String firstNameUser1, String nameUser1, String firstNameUser2, String nameUser2, String state, LocalDateTime date) {
}
