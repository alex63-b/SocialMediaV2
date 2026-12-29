package Repository.ConcreteRepositories.DB;

import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.PageableValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.RepositoryException;
import Repository.Helpers.DBLoginParameters;
import Repository.DTO.DTOMessageSender;
import util.paging.Page;
import util.paging.Pageable;

import java.security.InvalidParameterException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.IntStream;

public class MessageDBRepository implements Repository<Long, Message> {
    private final String url;
    private final String user;
    private final String password;
    private final Validator<Message> messageValidator;
    private final Repository<Long, User> userRepository;
    private final Validator<Pageable> pageableValidator = new PageableValidator();
    public MessageDBRepository(Validator<Message> validator, Repository<Long, User> userRepository, DBLoginParameters loginParameters){
        this.messageValidator = validator;
        this.userRepository = userRepository;
        this.url = loginParameters.url();
        this.user = loginParameters.user();
        this.password = loginParameters.password();
    }
    private Message getTopSmallMessage(ResultSet resultSet){
        try {
            Long id = resultSet.getLong(1);

            Long idUser1 = resultSet.getLong(2);
            String nameUser1 = resultSet.getString(3);
            String firstNameUser1 = resultSet.getString(4);
            String usernameUser1 = resultSet.getString(5);
            String passwordUser1 = resultSet.getString(6);

            User user1 = new User(idUser1,nameUser1,firstNameUser1,usernameUser1,passwordUser1);

            Long idUser2 = resultSet.getLong(7);
            String nameUser2 = resultSet.getString(8);
            String firstNameUser2 = resultSet.getString(9);
            String usernameUser2 = resultSet.getString(10);
            String passwordUser2 = resultSet.getString(11);

            User user2 = new User(idUser2,nameUser2,firstNameUser2,usernameUser2,passwordUser2);

            String text = resultSet.getString(12);
            LocalDateTime date = resultSet.getTimestamp(13).toLocalDateTime();
            Long replyTo = resultSet.getLong(14);

            return new Message(id, user1, new ArrayList<>(List.of(user2)), text, date, replyTo);
        }
        catch (SQLException e){
            throw new RepositoryException("The column names couldn't be found!",e.getCause());
        }
    }
    private Message getTopMessage(ResultSet resultSet, int toUserCount){
        Message message = getTopSmallMessage(resultSet);
        IntStream.range(1, toUserCount).forEach((index) -> {
            try {
                resultSet.next();

                Long idUser2 = resultSet.getLong(7);
                String nameUser2 = resultSet.getString(8);
                String firstNameUser2 = resultSet.getString(9);
                String usernameUser2 = resultSet.getString(10);
                String passwordUser2 = resultSet.getString(11);

                User newUser = new User(idUser2,nameUser2,firstNameUser2,usernameUser2,passwordUser2);

                message.getTo().add(newUser);
            }
            catch (SQLException e){
                throw new RepositoryException("The column names couldn't be found!",e.getCause());
            }
        });
        return message;
    }
    private DTOMessageSender getTopMessageDTO(ResultSet resultSet){
        try {
            Long id = resultSet.getLong(1);
            String nameSender = resultSet.getString(2);
            String firstNameSender = resultSet.getString(3);
            String text = resultSet.getString(4);
            LocalDateTime date = resultSet.getTimestamp(5).toLocalDateTime();
            String reply = resultSet.getString(6);

            return new DTOMessageSender(id,nameSender,firstNameSender,text,date,reply);
        }
        catch (SQLException e){
            throw new RepositoryException("The column names couldn't be found!",e.getCause());
        }
    }
    /**
     * This function returns the wanted page based on the data from the pageable object(page number and page size)
     *
     * @param pageable an object which remembers the page count and the page size;
     * @return A page object, which contains the objects from the repository that are in the desired page.
     */
    public Page<DTOMessageSender> conversationOnPage(Long userId, Long friendId, Pageable pageable) {
        if(pageable == null){
            throw new RepositoryException("The pageable object can't be null!",new InvalidParameterException());
        }
        if(userId == null){
            throw new RepositoryException("The sender ID can't be null!",new IllegalArgumentException());
        }
        if(friendId == null){
            throw new RepositoryException("The receiver ID can't be null!",new IllegalArgumentException());
        }
        pageableValidator.validate(pageable);
        String sql = "SELECT M.id,U1.first_name,U1.last_name,M.text,M.date,M2.text FROM messages M " +
                "INNER JOIN message_recipients MR ON M.id = MR.message_id " +
                "INNER JOIN users U1 ON M.from_id=U1.id " +
                "LEFT JOIN messages M2 ON M2.id=M.reply_to WHERE (M.from_id=? AND MR.to_id=?) OR (M.from_id=? AND MR.to_id=?) ORDER BY M.date LIMIT ? OFFSET ?";
        String sql2 = "SELECT COUNT(*) FROM messages M INNER JOIN message_recipients MR ON M.id = MR.message_id " +
                "WHERE (M.from_id=? AND MR.to_id=?) OR (M.from_id=? AND MR.to_id=?)";
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1,userId);
            preparedStatement.setLong(2,friendId);

            preparedStatement.setLong(3,friendId);
            preparedStatement.setLong(4,userId);

            preparedStatement.setInt(5,pageable.getPageSize());
            preparedStatement.setInt(6,pageable.getPageNumber() * pageable.getPageSize());
            ResultSet resultSet = preparedStatement.executeQuery();

            List<DTOMessageSender> messages = new ArrayList<>();

            while(resultSet.next()){
                DTOMessageSender newMessage = getTopMessageDTO(resultSet);
                messages.add(newMessage);
            }

            PreparedStatement countStatement = connection.prepareStatement(sql2);

            countStatement.setLong(1,userId);
            countStatement.setLong(2,friendId);

            countStatement.setLong(3,friendId);
            countStatement.setLong(4,userId);

            ResultSet resultSetCount = countStatement.executeQuery();
            int totalCount = 0;
            if(resultSetCount.next()){
                totalCount = resultSetCount.getInt(1);
            }
            return new Page<>(messages,totalCount);
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the database couldn't be formed!",e.getCause());
        }
    }

    /**
     * This function returns the number of entities in the repository.
     *
     * @return the number of stored entities;
     */
    @Override
    public int size() {
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement countStatement = connection.prepareStatement("SELECT COUNT(*) FROM messages");
            ResultSet countSet = countStatement.executeQuery();

            if(countSet.next()){
                return countSet.getInt(1);
            }
            return 0;
        }
        catch (SQLException e){
            throw new RepositoryException("SQL findAll error: " + e.getMessage(),e.getCause());
        }
    }

    /**
     * This function returns a list of the entities in the repository that are accepted by the filter.
     *
     * @param filter a predicate which acts as a filter for the entities;
     * @return A list of the filtered entities in the repository.
     */
    @Override
    public List<Message> findAll(Predicate<Message> filter) {
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement countStatement = connection.prepareStatement("SELECT M.id,COUNT(*) FROM messages M INNER JOIN message_recipients MR ON M.id = MR.message_id GROUP BY M.id ORDER BY id");
            ResultSet countSet = countStatement.executeQuery();

            Map<Long,Integer> countMap = new HashMap<>();
            while(countSet.next()){
                countMap.put(countSet.getLong(1),countSet.getInt(2));
            }

            PreparedStatement statement = connection.prepareStatement("SELECT M.id,U1.id,U1.last_name,U1.first_name,U1.username,U1.password," +
                    "U2.id,U2.last_name,U2.first_name,U2.username,U2.password,M.text,M.date,M.reply_to FROM messages M " +
                    "INNER JOIN message_recipients MR ON M.id = MR.message_id " +
                    "INNER JOIN users U1 ON M.from_id=U1.id " +
                    "INNER JOIN users U2 ON MR.to_id=U2.id ORDER BY M.id,MR.to_id");
            ResultSet set = statement.executeQuery();
            List<Message> messageList = new ArrayList<>();
            while(set.next()){
                Long messageId = set.getLong("id");
                Message newMessage = getTopMessage(set,countMap.get(messageId));
                if(filter.test(newMessage)) {
                    messageList.add(newMessage);
                }
            }
            return messageList;
        }
        catch (SQLException e){
            throw new RepositoryException("SQL findAll error: " + e.getMessage(),e.getCause());
        }
    }

    /**
     * This function finds an entity by its identifier.
     *
     * @param id the identifier of the entity to find;
     * @return the entity with the specified identifier, or Optional.empty() if it doesn't exist in the repository;
     * @throws RepositoryException if the ID is null;
     */
    @Override
    public Optional<Message> findElement(Long id) {
        if(id == null){
            throw new RepositoryException("The ID can't be null!",new IllegalArgumentException());
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement countStatement = connection.prepareStatement("SELECT COUNT(*) FROM messages M INNER JOIN message_recipients MR ON M.id = MR.message_id WHERE M.id=?");
            countStatement.setLong(1,id);
            ResultSet countSet = countStatement.executeQuery();

            int count = 0;
            while(countSet.next()){
                count = countSet.getInt(1);
            }
            if(count == 0){
                return Optional.empty();
            }

            PreparedStatement statement = connection.prepareStatement("SELECT M.id,U1.id,U1.last_name,U1.first_name,U1.username,U1.password," +
                    "U2.id,U2.last_name,U2.first_name,U2.username,U2.password,M.text,M.date,M.reply_to FROM messages M " +
                    "INNER JOIN message_recipients MR ON M.id = MR.message_id " +
                    "INNER JOIN users U1 ON M.from_id=U1.id " +
                    "INNER JOIN users U2 ON MR.to_id=U2.id WHERE M.id=? ORDER BY MR.to_id");
            statement.setLong(1,id);
            ResultSet set = statement.executeQuery();
            if(set.next()) {
                return Optional.of(getTopMessage(set, count));
            };
            return Optional.empty();
        }
        catch (SQLException e){
            throw new RepositoryException("SQL findAll error: " + e.getMessage(),e.getCause());
        }
    }

    /**
     * This function validates and adds an entity to the repository.
     *
     * @param new_element the entity to add;
     * @return Optional.empty() if an entity with the same identifier already exists, and it returns the entity if the add operation is successful;
     * @throws ValidationException if the entity does not satisfy its validation rules;
     * @throws RepositoryException if the entity is null, or its ID is null;
     */
    @Override
    public Optional<Message> addElement(Message new_element) {
        if(new_element == null){
            throw new RepositoryException("The new messsage can't be null!",new InvalidParameterException());
        }
        if(findElement(new_element.getId()).isPresent()){
            return Optional.empty();
        }
        if(new_element.getId() > 0) {
            messageValidator.validate(new_element);
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement;
            if(new_element.getReply() == null) {
                statement = connection.prepareStatement("INSERT INTO messages(from_id, text, date) VALUES (?,?,?) RETURNING id");
                statement.setLong(1, new_element.getFrom().getId());
                statement.setString(2, new_element.getText());
                statement.setTimestamp(3, Timestamp.valueOf(new_element.getDate()));
            }
            else {
                statement = connection.prepareStatement("INSERT INTO messages(from_id, text, date, reply_to) VALUES (?,?,?,?) RETURNING id");
                statement.setLong(1, new_element.getFrom().getId());
                statement.setString(2, new_element.getText());
                statement.setTimestamp(3, Timestamp.valueOf(new_element.getDate()));
                statement.setLong(4, new_element.getReply());
            }

            try {
                ResultSet resultSet = statement.executeQuery();
                if(resultSet.next()){
                    long messageId = resultSet.getLong(1);
                    new_element.getTo().forEach((user) -> {
                        try {
                            PreparedStatement messageRecipient = connection.prepareStatement("INSERT INTO message_recipients(message_id, to_id)  VALUES (?,?)");

                            messageRecipient.setLong(1,messageId);
                            messageRecipient.setLong(2,user.getId());

                            messageRecipient.executeUpdate();
                        }
                        catch (SQLException e) {
                            throw new RepositoryException(e.getMessage(),e);
                        }
                    });
                    new_element.setId(messageId);
                    return Optional.of(new_element);
                }
                return Optional.empty();
            }
            catch (SQLException e) {
                throw new RepositoryException(e.getMessage(),e.getCause());
            }
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the message database couldn't be formed!",e.getCause());
        }
    }

    /**
     * This function removes an entity from the repository by its identifier.
     *
     * @param id the identifier of the entity to remove;
     * @return Optional.empty() if no entity with the specified identifier exists, or the deleted element if the identifier exists;
     */
    @Override
    public Optional<Message> deleteElement(Long id) {
        if(id == null){
            throw new RepositoryException("The ID for delete can't be null!",new InvalidParameterException());
        }
        Optional<Message> foundMessage = findElement(id);
        if(foundMessage.isEmpty()){
            return Optional.empty();
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("DELETE FROM messages WHERE id=?");
            statement.setLong(1,id);
            statement.executeUpdate();
            return foundMessage;
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the user database couldn't be formed!",e.getCause());
        }
    }

    /**
     * This function validates and replaces an existing entity.
     *
     * @param new_element the entity containing the replacement data;
     * @return the given element if the element's id doesn't exist in the repository, and it returns Optional.empty() on success;
     * @throws RepositoryException if the entity is null;
     * @throws ValidationException if the entity does not satisfy its validation rules;
     */
    @Override
    public Optional<Message> modifyElement(Message new_element) {
        if (new_element == null) {
            throw new RepositoryException("The new message can't be null!", new InvalidParameterException());
        }
        messageValidator.validate(new_element);
        Optional<Message> oldMessage = findElement(new_element.getId());

        if (oldMessage.isEmpty()) {
            return Optional.of(new_element);
        }
        else if (oldMessage.get().getFrom().equals(new_element.getFrom()) && oldMessage.get().getTo().equals(new_element.getTo())){
            try (Connection connection = DriverManager.getConnection(url, user, password)) {
                PreparedStatement statement = connection.prepareStatement("UPDATE messages SET text=?,date=? WHERE id=?");
                statement.setString(1, new_element.getText());
                statement.setTimestamp(2, Timestamp.valueOf(new_element.getDate()));
                statement.setLong(3, new_element.getId());
                try {
                    statement.executeUpdate();
                    return Optional.empty();
                }
                catch (SQLException e) {
                    throw new RepositoryException(e.getMessage(), e);
                }
            }
            catch (SQLException e) {
                throw new RepositoryException("The connection to the message database couldn't be formed!", e.getCause());
            }
        }
        else{
            throw new RepositoryException("The message can't change users!", new IllegalArgumentException());
        }
    }
    public Optional<DTOMessageSender> convertMessage(Long messageId){
        if(messageId == null){
            throw new RepositoryException("The message ID can't be null!",new IllegalArgumentException());
        }
        if(messageId < 0){
            throw new RepositoryException("The message ID can't be negative",new IllegalArgumentException());
        }
        String sql = "SELECT M.id,U1.first_name,U1.last_name,M.text,M.date,M2.text FROM messages M " +
                "INNER JOIN message_recipients MR ON M.id = MR.message_id " +
                "INNER JOIN users U1 ON M.from_id=U1.id " +
                "LEFT JOIN messages M2 ON M2.id=M.reply_to WHERE M.id=?;";
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setLong(1,messageId);

            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                return Optional.of(getTopMessageDTO(resultSet));
            }
            return Optional.empty();
        }
        catch (SQLException e) {
            throw new RepositoryException("The connection to the message database couldn't be formed!", e.getCause());
        }
    }
}
