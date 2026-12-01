package RepositoryTests.Factories;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.Friendship;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Repository.Observer.ObservableUserRepository;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.FileRepositoryFactory;
import Repository.Factory.MemoryRepositoryFactory;
import Repository.Helpers.DefaultFilters;
import TestHelpers.ReloadHelper;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.ConfigException;
import util.factory.PropertyFactory;
import Repository.Factory.RepositoryFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryFactoryTest {
    private static final String user_path = "test_data/Users/user_data.csv";
    private static final String friendship_path = "test_data/Friendships/friendship_data.csv";
    private static final String config_path = "test_data/Resources/test_config.properties";
    private static final String db_config_path = "test_data/Resources/db_test.properties";
    private static final String memory_config_path = "test_data/Resources/memory_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
    }

    @Test
    void testCreateUserRepository() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(config_path));

        Validator<User> userValidator = new UserValidator();
        Repository<Long,User> fileRepo = factory.createUserRepository(userValidator);

        assertEquals(3,fileRepo.size());
        if(fileRepo.findElement(1L).isPresent() && fileRepo.findElement(2L).isPresent() && fileRepo.findElement(3L).isPresent()) {
            assertEquals("John Doe", fileRepo.findElement(1L).get().getName());
            assertEquals("Phil Smith", fileRepo.findElement(2L).get().getName());
            assertEquals("Luke Scott", fileRepo.findElement(3L).get().getName());
        }
        else{
            fail();
        }

        MemoryRepositoryFactory memoryFactory = MemoryRepositoryFactory.getMemoryRepositoryFactory();
        memoryFactory.setProperties(propertyFactory.propertiesFromConfigFile(memory_config_path));
        Repository<Long,User> memoryRepository = memoryFactory.createUserRepository(userValidator);
        assertEquals(0, memoryRepository.size());
    }

    @Test
    void testCreateFriendshipRepository() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(config_path));

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        ObservableUserRepository userRepository = factory.createUserRepository(userValidator);

        Repository<OrderedPair<Long>,Friendship> friendshipFileRepo = factory.createFriendshipRepository(userRepository,friendshipValidator);

        assertEquals(2,friendshipFileRepo.size());

        if(friendshipFileRepo.findElement(new OrderedPair<>(1L,3L)).isPresent() && friendshipFileRepo.findElement(new OrderedPair<>(3L,2L)).isPresent()) {
            assertEquals("John Doe", friendshipFileRepo.findElement(new OrderedPair<>(1L, 3L)).get().getFriend1().getName());
            assertEquals("Luke Scott", friendshipFileRepo.findElement(new OrderedPair<>(3L, 2L)).get().getFriend2().getName());
        }
        else{
            fail();
        }

        userRepository.deleteElement(1L);

        assertEquals(1,friendshipFileRepo.size());

        MemoryRepositoryFactory memoryFactory = MemoryRepositoryFactory.getMemoryRepositoryFactory();
        memoryFactory.setProperties(propertyFactory.propertiesFromConfigFile(memory_config_path));

        ObservableUserRepository memoryUserRepository = memoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> memoryFriendshipRepo = memoryFactory.createFriendshipRepository(memoryUserRepository,friendshipValidator);

        assertEquals(0,memoryFriendshipRepo.size());
    }

    @Test
    void testCreateFriendRequestRepository(){
        ReloadHelper.reloadDB(3);

        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(db_config_path));

        Validator<User> userValidator = new UserValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();

        Repository<Long,User> userRepository = factory.createUserRepository(userValidator);
        Repository<Long,FriendRequest> friendRequestRepository = factory.createFriendRequestRepository(userRepository,friendRequestValidator);

        assertEquals(3, friendRequestRepository.size());

        List<FriendRequest> allFriendRequests = friendRequestRepository.findAll(DefaultFilters::filterTrue);

        assertEquals(1L,allFriendRequests.getFirst().getFrom());
        assertEquals(2L,allFriendRequests.getFirst().getTo());

        assertEquals(1L,allFriendRequests.get(1).getFrom());
        assertEquals(3L,allFriendRequests.get(1).getTo());

        assertEquals(2L,allFriendRequests.getLast().getFrom());
        assertEquals(3L,allFriendRequests.getLast().getTo());

        assertEquals(FriendRequestStates.REJECTED,allFriendRequests.getFirst().getStatus());
        assertEquals(FriendRequestStates.APPROVED,allFriendRequests.get(1).getStatus());
        assertEquals(FriendRequestStates.APPROVED,allFriendRequests.getLast().getStatus());

        assertEquals(LocalDateTime.parse("2024-07-13T15:02:22"),allFriendRequests.getFirst().getDate());
    }
    @Test
    void testCreateIncompatibleFactories(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        RepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();

        assertThrows(ConfigException.class, () -> factory.setProperties(propertyFactory.propertiesFromConfigFile(config_path)));
        assertThrows(ConfigException.class, () -> factory.setProperties(propertyFactory.propertiesFromConfigFile(memory_config_path)));

        RepositoryFactory memoryFactory = MemoryRepositoryFactory.getMemoryRepositoryFactory();

        assertThrows(ConfigException.class, () -> memoryFactory.setProperties(propertyFactory.propertiesFromConfigFile(db_config_path)));
        assertThrows(ConfigException.class, () -> memoryFactory.setProperties(propertyFactory.propertiesFromConfigFile(config_path)));

        RepositoryFactory fileFactory = FileRepositoryFactory.getFileRepositoryFactory();

        assertThrows(ConfigException.class, () -> fileFactory.setProperties(propertyFactory.propertiesFromConfigFile(db_config_path)));
        assertThrows(ConfigException.class, () -> fileFactory.setProperties(propertyFactory.propertiesFromConfigFile(memory_config_path)));
    }
}