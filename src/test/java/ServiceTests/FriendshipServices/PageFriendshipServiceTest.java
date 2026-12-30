package ServiceTests.FriendshipServices;

import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingRepository;
import Repository.DTO.DTOFriend;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Service.Factories.PageServiceFactory;
import Service.FriendshipServices.PageFriendshipService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PageFriendshipServiceTest {
    private final static String dbConfig = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(2);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(2);
    }
    private PageFriendshipService initializeService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(dbConfig);
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        PagingRepository<Long,User> user_repo = factory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);
        return serviceFactory.createFriendshipService(friendship_repo,user_repo);
    }

    @Test
    void findOnPage() {
        PageFriendshipService friendService = initializeService();

        assertThrows(IllegalArgumentException.class,() -> friendService.findOnPage(-3));

        List<Friendship> page1 = (List<Friendship>) friendService.findOnPage(0).getElementsOnPage();
        assertEquals(2,page1.size());

        assertEquals("John Doe",page1.getFirst().getFriend1().getName());
        assertEquals("Luke Scott",page1.getFirst().getFriend2().getName());

        assertEquals("Phil Smith",page1.getLast().getFriend1().getName());
        assertEquals("Luke Scott",page1.getLast().getFriend2().getName());

        List<Friendship> page2 = (List<Friendship>) friendService.findOnPage(1).getElementsOnPage();
        assertEquals(0,page2.size());
    }

    @Test
    void getUserFriendships() {
        PageFriendshipService friendService = initializeService();

        assertThrows(IllegalArgumentException.class,() -> friendService.getUserFriendships(1L,-1));

        List<DTOFriend> page1 = (List<DTOFriend>) friendService.getUserFriendships(1L,0).getElementsOnPage();
        assertEquals(1,page1.size());
        assertEquals("Luke Scott",page1.getLast().getFriendLastName());

        List<DTOFriend> page2 = (List<DTOFriend>) friendService.getUserFriendships(2L,0).getElementsOnPage();
        assertEquals(1,page2.size());
        assertEquals("Luke Scott",page2.getFirst().getFriendLastName());

        assertThrows(RepositoryException.class,() -> friendService.getUserFriendships(-1L,0));
    }

    @Test
    void getFriendDTO(){
        PageFriendshipService friendService = initializeService();

        assertThrows(ValidationException.class,() -> friendService.getFriendDTO(1L,null));
        assertThrows(ValidationException.class,() -> friendService.getFriendDTO(1L,2L));

        DTOFriend dtoFriend = friendService.getFriendDTO(1L,3L);

        assertEquals("John Doe",dtoFriend.getFriendLastName());
        assertEquals(1L,dtoFriend.getFriendId());
        assertEquals(LocalDateTime.parse("2025-12-13T17:02:22"),dtoFriend.getFriendshipDate());
    }
}