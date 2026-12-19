package DomainTests.ValidatorTests;

import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.MessageValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageValidatorTest {
    private final static Validator<User> userValidator = new UserValidator();
    private final static Validator<Message> messageValidator = new MessageValidator(userValidator);

    private final static User valid1 = new User(1L,"John Doe","Macaroni","jdoohen","ja-hooty");
    private final static User valid2 = new User(2L,"Luke Scott","Pumpkin","scott123","password");

    private final static User invalid1 = new User(-3L,"","","","");
    private final static User invalid2 = new User(null,null,null,null,null);
    @Test
    void validateId() {
        Message messageIdError1 = new Message(null,valid1, List.of(valid2),"placeholder", LocalDateTime.MIN, null);
        Message messageIdError2 = new Message(-99L,valid1, List.of(valid2),"placeholder", LocalDateTime.MIN, null);

        assertThrows(ValidationException.class,() -> messageValidator.validate(messageIdError1));
        assertThrows(ValidationException.class,() -> messageValidator.validate(messageIdError2));


    }
    @Test
    void validateFrom(){
        Message fromError1 = new Message(1L,invalid1,List.of(valid1),"placeholder",LocalDateTime.MIN,null);
        Message fromError2 = new Message(2L,invalid2,List.of(valid1),"placeholder",LocalDateTime.MIN,null);

        assertThrows(ValidationException.class,() -> messageValidator.validate(fromError1));
        assertThrows(ValidationException.class,() -> messageValidator.validate(fromError2));
    }

    @Test
    void validateTo(){
        Message toError1 = new Message(1L,valid1,List.of(invalid1),"placeholder",LocalDateTime.MIN,null);
        Message toError2 = new Message(2L,valid2,List.of(valid1,invalid2),"placeholder",LocalDateTime.MIN,null);
        Message toError3 = new Message(2L,valid2,List.of(),"def",LocalDateTime.MAX,null);

        assertThrows(ValidationException.class,() -> messageValidator.validate(toError1));
        assertThrows(ValidationException.class,() -> messageValidator.validate(toError2));
        assertThrows(ValidationException.class,() -> messageValidator.validate(toError3));
    }

    @Test
    void validateText(){
        Message textError1 = new Message(1L,valid1,List.of(valid1,valid2),null,LocalDateTime.MIN,null);

        assertThrows(ValidationException.class,() -> messageValidator.validate(textError1));
    }

    @Test
    void validateDate(){
        Message dateError1 = new Message(1L,valid1,List.of(valid1,valid2),"abc",null,null);
        Message dateError2 = new Message(2L,valid2,List.of(valid1),"def",LocalDateTime.MAX,null);

        assertThrows(ValidationException.class,() -> messageValidator.validate(dateError1));
        assertThrows(ValidationException.class,() -> messageValidator.validate(dateError2));

    }

    @Test
    void validateReply(){
        Message replyError = new Message(1L,valid1,List.of(valid1,valid2),"abc",LocalDateTime.MIN,-1L);

        assertThrows(ValidationException.class,() -> messageValidator.validate(replyError));
    }
}