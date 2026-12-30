package RepositoryTests.DTO;

import Repository.DTO.DTOFriendRequestSender;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DTOFriendRequestSenderTest {
    @Test
    void testInit(){
        DTOFriendRequestSender dtoFriendRequestSender = new DTOFriendRequestSender(1L,"John Doe","Macaroni", LocalDateTime.now());
        assertEquals(1L, dtoFriendRequestSender.getUserId());
        assertEquals("John Doe", dtoFriendRequestSender.getUserFirstName());
        assertEquals("Macaroni", dtoFriendRequestSender.getUserLastName());
        assertTrue(LocalDateTime.now().isAfter(dtoFriendRequestSender.getFriendRequestDate().minusMinutes(1)));
        assertTrue(LocalDateTime.now().isBefore(dtoFriendRequestSender.getFriendRequestDate().plusMinutes(1)));
    }
}