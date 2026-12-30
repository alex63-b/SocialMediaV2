package ServiceTests.MessageServices;

import Domain.Objects.Friendship;
import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.AbstractRepositories.PagingRepository;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.Exceptions.RepositoryException;
import Service.Factories.PageServiceFactory;
import Service.MessageServices.PageMessageService;
import Repository.DTO.DTOMessageSender;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class PageMessageServiceTest {
    @Mock private static PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository = Mockito.mock(FriendshipDBRepository.class);;
    @Mock private static MessageDBRepository messageRepository = Mockito.mock(MessageDBRepository.class);

    private static final User user1 = new User(1L,"John Doe","johndoe@gmail.com","john","doe123");
    private static final User user2 = new User(2L,"Phil Smith","philsmith@gmail.com","phil","smith456");
    private static final User user3 = new User(3L,"Luke Scott","lukescott@gmail.com","luke","scott789");

    private static final Friendship friendship1 = new Friendship(user1,user3, LocalDateTime.now());
    private static final Friendship friendship2 = new Friendship(user3,user2, LocalDateTime.now());

    private static final Message oldMessage = new Message(2L,user2,List.of(user3),"I'll go shopping",LocalDateTime.now());

    private static final DTOMessageSender DTO_MESSAGE_SENDER_1 = new DTOMessageSender(1L,user1.getFirstName(),user1.getName(),"I'll go shopping",LocalDateTime.parse("2024-07-13T15:02:22"),"I want cake");
    private static final DTOMessageSender DTO_MESSAGE_SENDER_2 = new DTOMessageSender(3L,user2.getFirstName(),user2.getName(),"I'll go shopping",LocalDateTime.parse("2025-07-13T15:02:22"),"I want cake");
    private static final DTOMessageSender DTO_MESSAGE_SENDER_3 = new DTOMessageSender(2L,user3.getFirstName(),user3.getName(),"I'll go shopping",LocalDateTime.parse("2025-07-13T15:02:22"),"I want cake");

    private static final String db_config_path = "test_data/Resources/db_test.properties";

    private static ExecutorService executorService;

    private static void setUpFriendshipMocks(){
        when(friendshipRepository.findElement(new OrderedPair<>(1L,3L))).thenReturn(Optional.of(friendship1));
        when(friendshipRepository.findElement(new OrderedPair<>(1L,2L))).thenReturn(Optional.empty());
        when(friendshipRepository.findElement(new OrderedPair<>(3L,2L))).thenReturn(Optional.of(friendship2));
    }

    private static void setUpMessageMocks(){
        when(messageRepository.findElement(2L)).thenReturn(Optional.of(oldMessage));
        when(messageRepository.convertMessage(2L)).thenReturn(Optional.of(DTO_MESSAGE_SENDER_2));

        when(messageRepository.convertMessage(5L)).thenReturn(Optional.empty());
        when(messageRepository.convertMessage(-2L)).thenThrow(RepositoryException.class);
        when(messageRepository.convertMessage(null)).thenThrow(RepositoryException.class);

        when(messageRepository.conversationOnPage(any(Long.class),any(Long.class),any(Pageable.class))).thenReturn(new Page<>(
                List.of(DTO_MESSAGE_SENDER_1, DTO_MESSAGE_SENDER_3),2
        ));
    }

    @BeforeAll
    public static void setUpMocks(){
        executorService = Executors.newFixedThreadPool(1);
        setUpFriendshipMocks();
        setUpMessageMocks();
    }

    @AfterAll
    public static void shutdownExecutor(){
        executorService.shutdown();
    }

    private PageMessageService initService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(db_config_path);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        return serviceFactory.createMessageService(messageRepository,friendshipRepository,executorService);
    }

    @Test
    void sendMessageToNonFriend() {
        PageMessageService messageService = initService();
        CompletionException ex =
                assertThrows(CompletionException.class,() -> messageService.sendMessage("Look at this reel!",user1, List.of(user1,user2),null).join());
        assertInstanceOf(ValidationException.class,ex.getCause());
        //assertThrows(ValidationException.class,() -> messageService.sendMessage("Look at this reel!",user1, List.of(user1,user2),null));
    }

    @Test
    void sendEmptyMessage(){
        PageMessageService messageService = initService();
        CompletionException ex = assertThrows(CompletionException.class,() -> messageService.sendMessage("",user1, List.of(user1,user3), null).join());
        assertInstanceOf(ValidationException.class,ex.getCause());
    }

    @Test
    void sendReplyFirst(){
        PageMessageService messageService = initService();
        CompletionException ex = assertThrows(CompletionException.class,() -> messageService.sendMessage("Look at this reel!",user1, List.of(user1,user3), 2L).join());
        assertInstanceOf(ValidationException.class,ex.getCause());
    }

    @Test
    void showConversation(){
        PageMessageService messageService = initService();
        Page<DTOMessageSender> messagePage = messageService.showConversation(user1.getId(),user3.getId(),0);

        assertEquals(2,messagePage.getTotalNumberOfElements());

        List<DTOMessageSender> messageList = (List<DTOMessageSender>) messagePage.getElementsOnPage();

        assertEquals(user1.getFirstName(),messageList.getFirst().senderFirstName());
        assertEquals(LocalDateTime.parse("2024-07-13T15:02:22"),messageList.getFirst().date());

        assertEquals(user3.getFirstName(),messageList.getLast().senderFirstName());
        assertEquals(LocalDateTime.parse("2025-07-13T15:02:22"),messageList.getLast().date());
    }

    @Test
    void convertMessage(){
        PageMessageService messageService = initService();

        assertThrows(ValidationException.class,() -> messageService.getMessageDTO(5L));
        assertThrows(ValidationException.class,() -> messageService.getMessageDTO(-2L));
        assertThrows(ValidationException.class,() -> messageService.getMessageDTO(null));

        DTOMessageSender messageSender = messageService.getMessageDTO(oldMessage.getId());

        assertEquals(3L,messageSender.id());
        assertEquals(user2.getName(),messageSender.senderLastName());
        assertEquals(user2.getFirstName(),messageSender.senderFirstName());
        assertEquals(DTO_MESSAGE_SENDER_2.date(),messageSender.date());
        assertEquals(oldMessage.getText(),messageSender.message());
        assertEquals(DTO_MESSAGE_SENDER_2.replyTo(),messageSender.replyTo());
    }
}