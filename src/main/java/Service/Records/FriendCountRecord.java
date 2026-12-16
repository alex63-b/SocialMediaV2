package Service.Records;

/**
 * Stores a user's name and friend count for report results.
 *
 * @param firstName the user's first name
 * @param lastName the user's last name
 * @param friendCount the user's friend count
 */
public record FriendCountRecord(String firstName, String lastName, Long friendCount){
}
