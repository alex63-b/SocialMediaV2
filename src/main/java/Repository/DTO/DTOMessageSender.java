package Repository.DTO;

import java.time.LocalDateTime;

public record DTOMessageSender(Long id, String senderFirstName, String senderLastName, String message, LocalDateTime date, String replyTo) {
}
