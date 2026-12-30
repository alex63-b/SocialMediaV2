package ServiceTests.Factories;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Repository.AbstractRepositories.*;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.FileRepositoryFactory;
import Repository.Observer.ObservableUserRepository;
import Service.Factories.ConsoleServiceFactory;
import Service.Factories.PageServiceFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.BasicFriendshipService;
import TestHelpers.ReloadHelper;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Service.Factories.ServiceFactory;
import Service.FriendshipServices.ConsoleFriendshipService;
import Service.FriendshipServices.PageFriendshipService;
import Service.UserServices.BasicUserService;
import Service.UserServices.ConsoleUserService;
import Service.UserServices.PageUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ServiceFactoryTest {
    private static final String user_path = "test_data/Users/user_data.csv";
    private static final String friendship_path = "test_data/Friendships/friendship_data.csv";
    private static final String config_path = "test_data/Resources/test_config.properties";
    private static final String db_config_path = "test_data/Resources/db_test.properties";

    private final static String url = "jdbc:postgresql://localhost:5432/SMTestDB";
    private final static String user = "postgres";
    private final static String password = "postgres";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
        ReloadHelper.reloadDB(3);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
        ReloadHelper.reloadDB(3);
    }
    @Test
    void createUserService() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);

        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        MemoryRepository<Long, User> fileRepo = factory.createUserRepository(userValidator);

        ServiceFactory<Repository<Long,User>, Repository<OrderedPair<Long>,Friendship>> serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        BasicUserService userService = serviceFactory.createUserService(fileRepo);

        assertEquals(ConsoleUserService.class, userService.getClass());

        ConsoleUserService consoleUserService = (ConsoleUserService) userService;

        assertEquals("1. The user John Doe Macaroni;\n2. The user Phil Smith Coulson;\n3. The user Luke Scott Smithson;\n",consoleUserService.showAllUsers());

        Properties newProperties = propertyFactory.propertiesFromConfigFile(db_config_path);
        DBRepositoryFactory newFactory = DBRepositoryFactory.getDBRepositoryFactory();
        newFactory.setProperties(newProperties);

        UserDBRepository dbRepo = newFactory.createUserRepository(userValidator);

        ServiceFactory<UserDBRepository, PagingRepository<OrderedPair<Long>,Friendship>> pageServiceFactory = PageServiceFactory.getPageServiceFactory();
        pageServiceFactory.setProperties(newProperties);

        BasicUserService userService2 = pageServiceFactory.createUserService(dbRepo);

        assertEquals(PageUserService.class, userService2.getClass());
        assertEquals(3, userService2.searchByName("").size());
    }

    @Test
    void createFriendshipService() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);

        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        ObservableUserRepository userFileRepo = factory.createUserRepository(userValidator);

        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        Repository<OrderedPair<Long>,Friendship> fileRepo = factory.createFriendshipRepository(userFileRepo,friendshipValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        ConsoleFriendshipService friendshipService = serviceFactory.createFriendshipService(fileRepo,userFileRepo);

        assertEquals(ConsoleFriendshipService.class, friendshipService.getClass());

        assertEquals("Friendship between Phil Smith(ID 2) and Luke Scott(ID 3) started on the date 1 JULY 2024, at 21:03:24;\n" +
                "Friendship between John Doe(ID 1) and Luke Scott(ID 3) started on the date 13 DECEMBER 2025, at 17:02:22;\n",friendshipService.showAllFriendships());

        Properties newProperties = propertyFactory.propertiesFromConfigFile(db_config_path);
        DBRepositoryFactory newFactory = DBRepositoryFactory.getDBRepositoryFactory();
        newFactory.setProperties(newProperties);

        PagingRepository<Long,User> userDbRepo = newFactory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendshipDbRepo = newFactory.createFriendshipRepository(userDbRepo, friendshipValidator);

        PageServiceFactory pageServiceFactory = PageServiceFactory.getPageServiceFactory();
        pageServiceFactory.setProperties(newProperties);
        PageFriendshipService friendshipService2 = pageServiceFactory.createFriendshipService(friendshipDbRepo,userDbRepo);

        assertEquals(PageFriendshipService.class, friendshipService2.getClass());

        assertEquals(1,friendshipService2.communityCount());
    }

    @Test
    void createFriendRequestService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();

        Properties dbProperties = propertyFactory.propertiesFromConfigFile(db_config_path);
        DBRepositoryFactory dbFactory = DBRepositoryFactory.getDBRepositoryFactory();
        dbFactory.setProperties(dbProperties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();

        PagingRepository<Long,User> userDBRepository = dbFactory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendshipRepository = dbFactory.createFriendshipRepository(userDBRepository,friendshipValidator);
        FriendRequestDBRepository friendRequestRepository = dbFactory.createFriendRequestRepository(userDBRepository,friendRequestValidator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(dbProperties);

        BasicFriendshipService friendshipService = serviceFactory.createFriendshipService(friendshipRepository,userDBRepository);
        PageFriendRequestService friendRequestService = serviceFactory.createFriendRequestService(friendRequestRepository,friendshipRepository,userDBRepository,friendshipService);
        assertEquals(0,friendRequestService.showUserFriendRequests(1L,0).getTotalNumberOfElements());
        friendRequestService.sendFriendRequest(1L,2L);

        assertEquals(1, friendRequestService.showUserFriendRequests(2L,0).getTotalNumberOfElements());
        assertEquals(1L,friendRequestService.showUserFriendRequests(2L,0).getElementsOnPage().iterator().next().getUserId());
    }
}