package Domain.Objects;

import java.time.LocalDateTime;
import java.util.List;

public class Message extends Entity<Long> {
    private final User from;
    private final List<User> to;
    private final String text;
    private final LocalDateTime date;
    private final Long reply;
    /**
     * This function creates an entity with the specified identifier.
     *
     * @param id the identifier to assign to the entity;
     */
    public Message(Long id, User from, List<User> to, String text, LocalDateTime date, Long reply) {
        super(id);
        this.from = from;
        this.to = to;
        this.text = text;
        this.date = date;
        this.reply = reply;
    }
    public Message(Long id, User from, List<User> to, String text, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.text = text;
        this.date = date;
        this.reply = null;
    }

    public User getFrom(){
        return from;
    }

    public List<User> getTo(){
        return to;
    }

    public String getText(){
        return text;
    }

    public LocalDateTime getDate(){
        return date;
    }

    public Long getReply(){
        return reply;
    }
}
