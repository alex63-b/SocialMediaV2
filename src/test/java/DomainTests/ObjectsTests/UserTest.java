package DomainTests.ObjectsTests;
import Domain.Objects.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void test_init(){
        User new_user = new User(1L,"lol","a@b.c","ll","psw");
        assertEquals("a@b.c", new_user.getFirstName());
        assertEquals("lol",new_user.getName());
        assertEquals("ll",new_user.getUsername());
        assertEquals("psw",new_user.getPassword());
        assertEquals(1L,new_user.getId());
    }
    @Test
    void test_toString(){
        User new_user = new User(2L,"John Doe","Macaroni","john","doe123");
        assertEquals("2. The user John Doe Macaroni;",new_user.toString());
    }
    @Test
    void testEqualsEveryField(){
        User new_user = new User(2L,"John Doe","johndoe@gmail.com","john","doe123");
        User friend = new User(2L,"Luke Castellan","hermes@gmail.com","luke","kronos");
        User friend2 = new User(2L,"Luke Castellan","herme@gmail.com","luke","kronos");
        User friend3 = new User(2L,"Luke Castella","hermes@gmail.com","luke","kronos");
        User friend4 = new User(2L,"Luke Castella","hermes@gmail.com","luk","kronos");
        User friend5 = new User(2L,"Luke Castella","hermes@gmail.com","luke","krono");
        assertTrue(new_user.equalsEveryField(new_user));
        assertFalse(new_user.equalsEveryField(friend));
        assertFalse(friend.equalsEveryField(friend2));
        assertFalse(friend3.equalsEveryField(friend));
        assertFalse(friend3.equalsEveryField(friend4));
        assertFalse(friend3.equalsEveryField(friend5));
    }
}