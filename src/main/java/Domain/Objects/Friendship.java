package Domain.Objects;

import util.datatypes.OrderedPair;
import util.utils;

import java.time.LocalDateTime;

/**
 * This class represents a friendship between two users, identified by their IDs and associated with a start date.
 */
public class Friendship extends Entity<OrderedPair<Long>> {
    private final User friend1;
    private final User friend2;
    private final LocalDateTime date;

    /**
     * This function creates a friendship between two users with the specified start date.
     * @param friend1 the first user in the friendship;
     * @param friend2 the second user in the friendship;
     * @param date the date and time when the friendship started;
     */
    public Friendship(User friend1, User friend2, LocalDateTime date) {
        super(new OrderedPair<>(friend1.getId(),friend2.getId()));
        this.date = date;
        if(friend1.getId() > friend2.getId()){
            this.friend2 = friend1;
            this.friend1 = friend2;
        }
        else{
            this.friend1 = friend1;
            this.friend2 = friend2;
        }
    }

    /**
     * This function returns a string representation of the friendship.
     * @return a description of the two users and when their friendship started;
     */
    @Override
    public String toString(){
        return "Friendship between " + friend1.getName() + "(ID " + friend1.getId() + ") and " + friend2.getName() + "(ID " + friend2.getId() + ") started on the date "
                + utils.getNiceDateTime(date) + ";";
    }

    /**
     * This function returns the first user in the friendship.
     * @return the first user in the friendship;
     */
    public User getFriend1() {
        return friend1;
    }

    /**
     * This function returns the second user in the friendship.
     * @return the second user in the friendship;
     */
    public User getFriend2() {
        return friend2;
    }

    /**
     * This function returns the date and time when the friendship started.
     * @return the friendship's start date and time;
     */
    public LocalDateTime getDate() {
        return date;
    }
}
