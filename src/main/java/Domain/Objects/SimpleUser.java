package Domain.Objects;

public class SimpleUser extends Entity<Long>{
    private final String name;
    private final String firstName;

    /**
     * This function creates a user with the specified ID, name, and first name.
     * @param id the user's ID;
     * @param name the user's name;
     * @param firstName the user's first name;
     */
    public SimpleUser(Long id, String name, String firstName){
        super(id);
        this.name = name;
        this.firstName = firstName;
    }

    /**
     * This function checks whether another user has the same name and first name.
     * @param user2 the user to compare with;
     * @return {@code true} if both users have the same name and first name,
     *         {@code false} otherwise;
     */
    public boolean equalsEveryField(SimpleUser user2){
        return name.equals(user2.name) && firstName.equals(user2.getFirstName());
    }

    /**
     * This function returns the user's name.
     * @return the user's name;
     */
    public String getName() {
        return name;
    }

    /**
     * This function returns the user's first name.
     * @return the user's first name;
     */
    public String getFirstName() {
        return firstName;
    }

    @Override
    public String toString(){
        return id + ". The user " + name + " " + firstName + ";";
    }
}
