package ServiceTests.FriendshipServices;

import Domain.Objects.Friendship;
import Repository.Observer.ObservableUserRepository;
import Repository.Factory.FileRepositoryFactory;
import Service.Factories.ConsoleServiceFactory;
import TestHelpers.ReloadHelper;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Service.FriendshipServices.BasicFriendshipService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.datatypes.Pair;
import util.factory.PropertyFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class BasicFriendshipServiceTest {
    private static final String big_file_config_path = "test_data/Resources/big_file_config.properties";
    private static final String file_config_path = "test_data/Resources/test_config.properties";
    @BeforeEach
    void setUp() {
        ReloadHelper.reloadFile();
    }

    @AfterEach
    void tearDown() {
        ReloadHelper.reloadFile();
    }
    private Pair<BasicFriendshipService,Repository<OrderedPair<Long>,Friendship>> initService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(file_config_path);

        FileRepositoryFactory repositoryFactory = FileRepositoryFactory.getFileRepositoryFactory();
        repositoryFactory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = repositoryFactory.createFriendshipRepository(user_repo,friendshipValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        BasicFriendshipService service = serviceFactory.createFriendshipService(friendship_repo,user_repo);

        return new Pair<>(service,friendship_repo);
    }
    @Test
    void testAddFriendship() {
        var initPair = initService();
        BasicFriendshipService service = initPair.getFirst();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = initPair.getSecond();

        assertThrows(ValidationException.class,() -> service.addFriendship(1L,3L));
        assertThrows(ValidationException.class,() -> service.addFriendship(3L,1L));
        assertThrows(ValidationException.class,() -> service.addFriendship(-1L,-3L));

        service.addFriendship(1L,2L);

        assertEquals(3,friendship_repo.size());
        if(friendship_repo.findElement(new OrderedPair<>(1L,2L)).isPresent()) {
            assertEquals(1L, friendship_repo.findElement(new OrderedPair<>(1L, 2L)).get().getFriend1().getId());
            assertEquals(2L, friendship_repo.findElement(new OrderedPair<>(1L, 2L)).get().getFriend2().getId());
            LocalDateTime date = LocalDateTime.now().minusMinutes(1);
            assertTrue(date.isBefore(friendship_repo.findElement(new OrderedPair<>(1L, 2L)).get().getDate()));
            assertTrue(LocalDateTime.now().isAfter(friendship_repo.findElement(new OrderedPair<>(1L, 2L)).get().getDate()));
        }
        else{
            fail();
        }
    }
    @Test
    void testUpdateFriendship(){
        var initPair = initService();
        BasicFriendshipService service = initPair.getFirst();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = initPair.getSecond();

        assertThrows(ValidationException.class,() -> service.updateFriendship(1L,2L,"2026-07-13T21:03:24"));
        assertThrows(ValidationException.class,() -> service.updateFriendship(1L,2L,"22313"));

        service.updateFriendship(1L,3L,"2026-07-13T21:03:24");

        if(friendship_repo.findElement(new OrderedPair<>(1L,3L)).isPresent()){
            assertEquals("2026-07-13T21:03:24",friendship_repo.findElement(new OrderedPair<>(1L,3L)).get().getDate().toString());
        }
        else{
            fail();
        }
    }

    @Test
    void testDeleteFriendship() {
        var initPair = initService();
        BasicFriendshipService service = initPair.getFirst();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = initPair.getSecond();

        assertThrows(ValidationException.class,() -> service.deleteFriendship(9L,7L));

        service.deleteFriendship(1L,3L);

        assertEquals(1,friendship_repo.size());
        assertEquals(Optional.empty(),friendship_repo.findElement(new OrderedPair<>(1L,3L)));
    }

    @Test
    void testCommunityCount() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(file_config_path);

        FileRepositoryFactory repositoryFactory = FileRepositoryFactory.getFileRepositoryFactory();
        repositoryFactory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = repositoryFactory.createFriendshipRepository(user_repo,friendshipValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        BasicFriendshipService service = serviceFactory.createFriendshipService(friendship_repo,user_repo);

        assertEquals(1,service.communityCount());

        Properties newProperties = propertyFactory.propertiesFromConfigFile(big_file_config_path);
        repositoryFactory.setProperties(newProperties);

        ObservableUserRepository user_repo_2 = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo_2 = repositoryFactory.createFriendshipRepository(user_repo_2,friendshipValidator);

        serviceFactory.setProperties(newProperties);
        BasicFriendshipService service_2 = serviceFactory.createFriendshipService(friendship_repo_2,user_repo_2);

        assertEquals(4,service_2.communityCount());
    }
    @Test
    void getMostSociableCommunity(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(file_config_path);

        FileRepositoryFactory repositoryFactory = FileRepositoryFactory.getFileRepositoryFactory();
        repositoryFactory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = repositoryFactory.createFriendshipRepository(user_repo,friendshipValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        BasicFriendshipService service = serviceFactory.createFriendshipService(friendship_repo,user_repo);

        ArrayList<User> community = service.getMostSociableCommunity();

        assertEquals("John Doe",community.getFirst().getName());
        assertEquals("Phil Smith",community.get(1).getName());
        assertEquals("Luke Scott",community.getLast().getName());

        Properties newProperties = propertyFactory.propertiesFromConfigFile(big_file_config_path);
        repositoryFactory.setProperties(newProperties);

        ObservableUserRepository user_repo_2 = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo_2 = repositoryFactory.createFriendshipRepository(user_repo_2,friendshipValidator);

        serviceFactory.setProperties(newProperties);
        BasicFriendshipService service_2 = serviceFactory.createFriendshipService(friendship_repo_2,user_repo_2);

        ArrayList<User> community2 = service_2.getMostSociableCommunity();

        assertEquals("Phil Smith",community2.getFirst().getName());
        assertEquals("Luke Scott",community2.get(1).getName());
        assertEquals("John Smith",community2.get(2).getName());
        assertEquals("John Poppins",community2.get(3).getName());
        assertEquals("Phil Parker",community2.getLast().getName());
    }
    @Test
    void getUserFriendships(){
        var initPair = initService();
        BasicFriendshipService service = initPair.getFirst();

        List<User> friends = service.getUserFriendships(3L);
        assertEquals(2,friends.size());

        assertEquals(1L,friends.getFirst().getId());
        assertEquals(2L,friends.getLast().getId());

        List<User> friends1 = service.getUserFriendships(1L);

        assertEquals(1,friends1.size());

        assertEquals(3L,friends1.getFirst().getId());
    }
}
