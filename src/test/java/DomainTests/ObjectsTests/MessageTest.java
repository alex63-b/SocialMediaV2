package DomainTests.ObjectsTests;

import Domain.Objects.Message;
import Domain.Objects.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    @Test
    void testInit(){
        User user1 = new User(1L,"John Doe","Macaroni","johndoe","macaroni123");
        User user2 = new User(2L, "Phil Smith","Smithson","philcoulson","smith123");
        Message message1 = new Message(1L, user1, List.of(user1,user2),"hello world", LocalDateTime.MAX);

        assertEquals(1L,message1.getId());
        assertEquals(user1,message1.getFrom());
        assertEquals(List.of(user1,user2),message1.getTo());
        assertEquals("hello world",message1.getText());
        assertEquals(LocalDateTime.MAX,message1.getDate());
        assertNull(message1.getReply());

        Message message2 = new Message(2L, user2, List.of(user1,user2),"hello world 2", LocalDateTime.MAX, 1L);
        assertEquals(1L,message2.getReply());
    }
}