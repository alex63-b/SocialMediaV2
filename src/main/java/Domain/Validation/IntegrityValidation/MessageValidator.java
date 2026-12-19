package Domain.Validation.IntegrityValidation;

import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class MessageValidator implements Validator<Message> {
    private final Validator<User> userValidator;
    public MessageValidator(Validator<User> userValidator){
        this.userValidator = userValidator;
    }

    private void validateId(Long id){
        if(id == null){
            throw new ValidationException("The ID of the message can't be empty!");
        }
        if(id <= 0){
            throw new ValidationException("The ID of the message can't be less than 1!");
        }
    }

    private void validateFrom(User user){
        if(user == null){
            throw new ValidationException("The message can't be sent from the null user!");
        }
        userValidator.validate(user);
    }
    private void validateTo(List<User> userList){
        if(userList == null || userList.isEmpty()){
            throw new ValidationException("The list of people that receive the message can't be empty!");
        }
        for(User u : userList){
            if(u == null){
                throw new ValidationException("None of the users that receive the message can be null!");
            }
            userValidator.validate(u);
        }
    }
    private void validateText(String text){
        if(text == null){
            throw new ValidationException("The message text can't be empty!");
        }
    }
    private void validateDate(LocalDateTime date){
        if(date == null){
            throw new ValidationException("The message date can't be empty!");
        }
        if(date.isAfter(LocalDateTime.now())){
            throw new ValidationException("The message can't be sent in the future!");
        }
    }
    private void validateReply(Long reply){
        if(reply != null && reply <= 0L){
            throw new ValidationException("The message reply id can't be negative or 0!");
        }
    }
    /**
     * This function checks whether an object satisfies its validation rules.
     *
     * @param entity the object to validate;
     * @throws ValidationException if the object does not satisfy its validation rules;
     */
    @Override
    public void validate(Message entity) throws ValidationException {
        StringBuilder errors = new StringBuilder();
        try{
            validateId(entity.getId());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        try{
            validateFrom(entity.getFrom());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        try{
            validateTo(entity.getTo());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        try{
            validateText(entity.getText());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        try{
            validateDate(entity.getDate());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        try{
            validateReply(entity.getReply());
        }
        catch (ValidationException exception){
            errors.append(exception.getMessage());
            errors.append("\n");
        }
        if(!errors.isEmpty()){
            throw new ValidationException(errors.toString());
        }
    }
}
