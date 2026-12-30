package RepositoryTests.DTO;

import Repository.DTO.DTOFriend;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DTOFriendTest {
    @Test
    void testInit(){
        DTOFriend dtoFriend = new DTOFriend(1L,"John Doe","Macaroni", LocalDateTime.now());
        assertEquals(1L, dtoFriend.getFriendId());
        assertEquals("John Doe", dtoFriend.getFriendFirstName());
        assertEquals("Macaroni", dtoFriend.getFriendLastName());
        assertTrue(LocalDateTime.now().isAfter(dtoFriend.getFriendshipDate().minusMinutes(1)));
        assertTrue(LocalDateTime.now().isBefore(dtoFriend.getFriendshipDate().plusMinutes(1)));
    }
}