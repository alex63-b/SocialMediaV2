package DomainTests.ValidatorTests;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserValidatorTest {
    @Test
    void test_validate() {
        Validator<User> validator = new UserValidator();
        User idError = new User(-34L,"John Smith","a@b.c","aa","aa");
        assertThrows(ValidationException.class,() -> validator.validate(idError));
        User nameError = new User(34L,"","a@b.c","a","b");
        assertThrows(ValidationException.class,() -> validator.validate(nameError));
        User usernameError = new User(34L,"John Smith","a@b.c","","b");
        assertThrows(ValidationException.class,() -> validator.validate(usernameError));
        User passwordError = new User(34L,"John Smith","a@b.c","a","");
        assertThrows(ValidationException.class,() -> validator.validate(passwordError));
        User perfect = new User(34L,"John Smith","a@b.c","a","b");
        validator.validate(perfect);
    }
    @Test
    void test_chainedConditions(){
        Validator<User> validator = new UserValidator();
        Validator<User> strictValidator = new UserValidator().andThen((user) -> {
            if(!user.getName().matches("[a-zA-Z]+")){
                throw new ValidationException("The name must contain only letters!");
            }
        });
        User nameError = new User(34L,"X-Kee","bro","a","b");
        validator.validate(nameError);
        assertThrows(ValidationException.class,() -> strictValidator.validate(nameError));
    }
}