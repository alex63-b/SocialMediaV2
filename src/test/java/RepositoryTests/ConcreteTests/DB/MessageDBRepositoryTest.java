package RepositoryTests.ConcreteTests.DB;

import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.MessageValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Helpers.DefaultFilters;
import Repository.DTO.DTOMessageSender;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MessageDBRepositoryTest {
    private final static String configPath = "test_data/Resources/db_test.properties";
    private final static Map<Long, User> userMap = Map.of(1L,new User(1L,"John Doe","johndoe@gmail.com","john","doe123"),
            2L, new User(2L,"Phil Smith","philsmith@gmail.com","philsad","smith456"),
            3L, new User(3L,"Luke Scott","lukescott@gmail.com","lukecage","scott789"));
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadMessageDB();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadMessageDB();
    }

    private MessageDBRepository initializeRepository(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(configPath));

        Validator<User> validator = new UserValidator();
        Repository<Long, User> userRepository = factory.createUserRepository(validator);

        Validator<Message> messageValidator = new MessageValidator(validator);
        return factory.createMessageRepository(messageValidator,userRepository);
    }

    @Test
    void size() {
        MessageDBRepository messageRepository = initializeRepository();

        assertEquals(3,messageRepository.size());

        messageRepository.addElement(new Message(4L,userMap.get(1L), List.of(userMap.get(2L),userMap.get(3L)),"hello there", LocalDateTime.now()));

        assertEquals(4,messageRepository.size());

        messageRepository.deleteElement(4L);

        assertEquals(3,messageRepository.size());
    }

    @Test
    void findAll() {
        MessageDBRepository messageRepository = initializeRepository();

        List<Message> messages = messageRepository.findAll(DefaultFilters::filterTrue);

        assertEquals(3,messages.size());

        assertEquals("hello user 2",messages.getFirst().getText());
        assertEquals(1,messages.getFirst().getTo().size());

        assertEquals("hello user 1",messages.get(1).getText());
        assertEquals(1,messages.get(1).getTo().size());

        assertEquals("this video is awesome!",messages.getLast().getText());
        assertEquals(2,messages.getLast().getTo().size());

        List<Message> filteredMessages = messageRepository.findAll(message -> message.getText().contains("hello"));

        assertEquals(2,filteredMessages.size());
        assertEquals("hello user 2",filteredMessages.getFirst().getText());
        assertEquals("hello user 1",filteredMessages.getLast().getText());
    }

    @Test
    void findElement() {
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> messageRepository.findElement(null));

        Optional<Message> questionMessage = messageRepository.findElement(2L);
        assertTrue(questionMessage.isPresent());
        assertTrue(messageRepository.findElement(9L).isEmpty());

        Message foundMessage = questionMessage.get();
        assertEquals(2L,foundMessage.getId());
        assertEquals("hello user 1",foundMessage.getText());
        assertEquals(2L,foundMessage.getFrom().getId());
        assertEquals(List.of(userMap.get(1L)),foundMessage.getTo());
        assertEquals(LocalDateTime.parse("2025-07-01T22:02:34"),foundMessage.getDate());
    }

    @Test
    void addElement() {
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class, () -> messageRepository.addElement(null));
        assertThrows(RepositoryException.class, () -> messageRepository.addElement(new Message(null,userMap.get(1L), List.of(userMap.get(2L)),"hello there", LocalDateTime.now())));

        assertTrue(messageRepository.findElement(4L).isEmpty());

        Optional<Message> addedMessage = messageRepository.addElement(new Message(12L,userMap.get(1L), List.of(userMap.get(2L)),"hello there", LocalDateTime.parse("2024-07-13T15:02:22")));
        assertTrue(addedMessage.isPresent());
        Message trueAddedMessage = addedMessage.get();

        assertEquals(4L,trueAddedMessage.getId());
        assertEquals("hello there",trueAddedMessage.getText());
        assertEquals(1L,trueAddedMessage.getFrom().getId());
        assertEquals(List.of(userMap.get(2L)),trueAddedMessage.getTo());
        assertEquals(LocalDateTime.parse("2024-07-13T15:02:22"),trueAddedMessage.getDate());

        Optional<Message> newMessage = messageRepository.findElement(4L);
        assertTrue(newMessage.isPresent());

        Message foundMessage = newMessage.get();

        assertEquals(4L,foundMessage.getId());
        assertEquals("hello there",foundMessage.getText());
        assertEquals(1L,foundMessage.getFrom().getId());
        assertEquals(List.of(userMap.get(2L)),foundMessage.getTo());
        assertEquals(LocalDateTime.parse("2024-07-13T15:02:22"),foundMessage.getDate());

        assertTrue(messageRepository.addElement(new Message(4L,userMap.get(1L), List.of(userMap.get(2L)),"hello there", LocalDateTime.parse("2024-07-13T15:02:22"))).isEmpty());
    }

    @Test
    void deleteElement() {
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> messageRepository.deleteElement(null));
        assertTrue(messageRepository.deleteElement(-9L).isEmpty());

        Optional<Message> deletedMessage = messageRepository.deleteElement(2L);
        assertTrue(messageRepository.findElement(2L).isEmpty());
        assertTrue(deletedMessage.isPresent());

        Message trueDeletedMessage = deletedMessage.get();
        assertEquals(2L,trueDeletedMessage.getId());
        assertEquals("hello user 1",trueDeletedMessage.getText());
        assertEquals(2L,trueDeletedMessage.getFrom().getId());
        assertEquals(List.of(userMap.get(1L)),trueDeletedMessage.getTo());
        assertEquals(LocalDateTime.parse("2025-07-01T22:02:34"),trueDeletedMessage.getDate());
    }

    @Test
    void modifyElement() {
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class, () -> messageRepository.modifyElement(null));
        assertThrows(ValidationException.class, () -> messageRepository.modifyElement(new Message(null,userMap.get(1L), List.of(userMap.get(2L)),"hello there", LocalDateTime.now())));

        assertTrue(messageRepository.modifyElement(new Message(9L,userMap.get(1L), List.of(userMap.get(2L)),"hello there", LocalDateTime.now())).isPresent());
        assertTrue(messageRepository.modifyElement(new Message(1L,userMap.get(1L), List.of(userMap.get(2L)),"hello man", LocalDateTime.parse("2025-07-01T22:02:34"))).isEmpty());

        Optional<Message> modifiedMessage = messageRepository.findElement(1L);
        assertTrue(modifiedMessage.isPresent());
        assertEquals(3,messageRepository.size());
        assertEquals("hello man",modifiedMessage.get().getText());
        assertEquals(LocalDateTime.parse("2025-07-01T22:02:34"),modifiedMessage.get().getDate());
    }

    @Test
    void conversationOnPage() {
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> messageRepository.conversationOnPage(null,2L, new Pageable(0,2)));
        assertThrows(RepositoryException.class,() -> messageRepository.conversationOnPage(1L,null, new Pageable(0,2)));
        assertThrows(RepositoryException.class,() -> messageRepository.conversationOnPage(1L,2L, null));

        Page<DTOMessageSender> messagePage1 = messageRepository.conversationOnPage(1L,2L, new Pageable(0,2));

        assertEquals(2,messagePage1.getTotalNumberOfElements());

        List<DTOMessageSender> messageList1 = (List<DTOMessageSender>) messagePage1.getElementsOnPage();

        assertEquals("hello user 1",messageList1.getFirst().message());
        assertEquals(LocalDateTime.parse("2025-07-01T22:02:34"),messageList1.getFirst().date());

        assertEquals("hello user 2",messageList1.getLast().message());
        assertEquals(LocalDateTime.parse("2025-09-13T17:08:22"),messageList1.getLast().date());

        Page<DTOMessageSender> messagePage2 = messageRepository.conversationOnPage(2L,3L, new Pageable(0,2));

        assertEquals(1,messagePage2.getTotalNumberOfElements());

        List<DTOMessageSender> messageList2 = (List<DTOMessageSender>) messagePage2.getElementsOnPage();

        assertEquals("this video is awesome!",messageList2.getFirst().message());
        assertEquals(LocalDateTime.parse("2025-11-20T19:03:24"),messageList2.getFirst().date());

        Page<DTOMessageSender> messagePage3 = messageRepository.conversationOnPage(2L,9L, new Pageable(0,2));

        assertEquals(0,messagePage3.getTotalNumberOfElements());
    }
    @Test
    void convertMessage(){
        MessageDBRepository messageRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> messageRepository.convertMessage(-2L));
        assertThrows(RepositoryException.class,() -> messageRepository.convertMessage(null));

        assertEquals(Optional.empty(),messageRepository.convertMessage(5L));

        Optional<DTOMessageSender> optionalMessageSender = messageRepository.convertMessage(2L);

        assertTrue(optionalMessageSender.isPresent());

        DTOMessageSender messageSender = optionalMessageSender.get();

        assertEquals(2L,messageSender.id());
        assertEquals("Phil Smith",messageSender.senderLastName());
        assertEquals("philsmith@gmail.com",messageSender.senderFirstName());
        assertEquals(LocalDateTime.parse("2025-07-01T22:02:34"),messageSender.date());
        assertEquals("hello user 1",messageSender.message());
        assertEquals("hello user 2",messageSender.replyTo());
    }
}