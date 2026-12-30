package Domain.Objects;

import java.util.HashSet;

/**
 * This class represents a user with a name, first name, ID, and a set of friends.
 */
public class User extends SimpleUser{
    private final String username;
    private final String password;

    /**
     * This function creates a user with the specified ID, name, and first name.
     * @param id the user's ID;
     * @param name the user's name;
     * @param firstName the user's first name;
     */
    public User(Long id, String name, String firstName, String username, String password){
        super(id,name,firstName);
        this.username = username;
        this.password = password;
    }

    /**
     * This function checks whether another user has the same name and first name.
     * @param user2 the user to compare with;
     * @return {@code true} if both users have the same name and first name,
     *         {@code false} otherwise;
     */
    public boolean equalsEveryField(User user2){
        return super.equalsEveryField(user2) && username.equals(user2.getUsername()) && password.equals(user2.getPassword());
    }

    /**
     * This function returns the user's username.
     * @return the user's username;
     */
    public String getUsername() {
        return username;
    }

    /**
     * This function returns the user's password.
     * @return the user's password;
     */
    public String getPassword() {
        return password;
    }
}
