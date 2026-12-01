package RepositoryTests.ConcreteTests.File;

import Domain.Objects.Friendship;
import Repository.Observer.ObservableUserRepository;
import Repository.Factory.FileRepositoryFactory;
import TestHelpers.ReloadHelper;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.File.FriendshipFileRepository;
import Repository.Helpers.DefaultFilters;
import RepositoryTests.ConcreteTests.ConcreteRepoTestHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.datatypes.Pair;
import util.factory.PropertyFactory;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class FriendshipFileRepositoryTest {
    private static final String config_path = "test_data/Resources/test_config.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
    }
    private Pair<ObservableUserRepository, Repository<OrderedPair<Long>,Friendship>> initializeRepositories(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = factory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);

        return new Pair<>(user_repo,friendship_repo);
    }
    @Test
    public void testLoad(){
        var initializationPair = initializeRepositories();

        ObservableUserRepository user_repo = initializationPair.getFirst();
        Repository<OrderedPair<Long>, Friendship> friendship_repo = initializationPair.getSecond();

        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_1.csv"));
        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_2.csv"));
        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_3.csv"));
        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_4.csv"));
        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_5.csv"));
        assertDoesNotThrow(() -> new FriendshipFileRepository(user_repo,friendshipValidator,"test_data/Friendships/corrupted_friendship_6.csv"));

        Repository<OrderedPair<Long>, Friendship> empty_repo = new FriendshipFileRepository(user_repo,friendshipValidator,"a");
        assertEquals(0,empty_repo.size());

        if(friendship_repo.findElement(new OrderedPair<>(1L,3L)).isPresent()) {
            assertEquals("John Doe", friendship_repo.findElement(new OrderedPair<>(1L, 3L)).get().getFriend1().getName());
            assertEquals("Luke Scott", friendship_repo.findElement(new OrderedPair<>(1L, 3L)).get().getFriend2().getName());
        }
        else{
            fail();
        }
        if(friendship_repo.findElement(new OrderedPair<>(3L,2L)).isPresent()) {
            assertEquals("Luke Scott", friendship_repo.findElement(new OrderedPair<>(3L, 2L)).get().getFriend2().getName());
            assertEquals("Phil Smith", friendship_repo.findElement(new OrderedPair<>(3L, 2L)).get().getFriend1().getName());
        }
        else{
            fail();
        }
    }
    @Test
    public void testStore(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = factory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);

        if(user_repo.findElement(1L).isPresent() && user_repo.findElement(2L).isPresent()) {
            friendship_repo.addElement(new Friendship(user_repo.findElement(1L).get(), user_repo.findElement(2L).get(), LocalDateTime.now()));
        }
        else{
            fail();
        }

        FriendshipFileRepository friendship_repo_2 = factory.createFriendshipRepository(user_repo,friendshipValidator);

        int length = 0;
        for(Friendship f : friendship_repo_2.findAll(DefaultFilters::filterTrue)){
            length += 1;
            assertEquals(Optional.of(f),friendship_repo.findElement(f.getId()));
        }
        assertEquals(3,length);
    }
    @Test
    public void testCascadeDelete(){
        var initializationPair = initializeRepositories();

        ObservableUserRepository user_repo = initializationPair.getFirst();
        Repository<OrderedPair<Long>, Friendship> friendship_repo = initializationPair.getSecond();

        user_repo.deleteElement(2L);

        assertEquals(1, friendship_repo.size());

        ConcreteRepoTestHelper.cascadeDelete(user_repo,friendship_repo);
    }

    @Test
    public void testCascadeModify(){
        var initializationPair = initializeRepositories();

        ObservableUserRepository user_repo = initializationPair.getFirst();
        Repository<OrderedPair<Long>, Friendship> friendship_repo = initializationPair.getSecond();

        ConcreteRepoTestHelper.cascadeModify(user_repo,friendship_repo);
    }

    @Test
    public void testErrorAdd(){
        var initializationPair = initializeRepositories();

        ObservableUserRepository user_repo = initializationPair.getFirst();
        Repository<OrderedPair<Long>, Friendship> friendship_repo = initializationPair.getSecond();

        ConcreteRepoTestHelper.errorAdd(user_repo,friendship_repo);
    }
}
