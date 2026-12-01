package RepositoryTests.DTO;

import Repository.DTO.DTOFriendRequest;
import Repository.DTO.DTOFriendship;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DTOFriendshipTest {
    @Test
    void testInit(){
        DTOFriendship dtoFriendship= new DTOFriendship(1L,"John Doe","Macaroni", LocalDateTime.now());
        assertEquals(1L,dtoFriendship.getFriendId());
        assertEquals("John Doe",dtoFriendship.getFriendFirstName());
        assertEquals("Macaroni",dtoFriendship.getFriendLastName());
        assertTrue(LocalDateTime.now().isAfter(dtoFriendship.getFriendshipDate().minusMinutes(1)));
        assertTrue(LocalDateTime.now().isBefore(dtoFriendship.getFriendshipDate().plusMinutes(1)));
    }
}