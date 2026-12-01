package RepositoryTests.DTO;

import Repository.DTO.DTOFriendRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DTOFriendRequestTest {
    @Test
    void testInit(){
        DTOFriendRequest dtoFriendRequest = new DTOFriendRequest(1L,"John Doe","Macaroni", LocalDateTime.now());
        assertEquals(1L,dtoFriendRequest.getUserId());
        assertEquals("John Doe",dtoFriendRequest.getUserFirstName());
        assertEquals("Macaroni",dtoFriendRequest.getUserLastName());
        assertTrue(LocalDateTime.now().isAfter(dtoFriendRequest.getFriendRequestDate().minusMinutes(1)));
        assertTrue(LocalDateTime.now().isBefore(dtoFriendRequest.getFriendRequestDate().plusMinutes(1)));
    }
}