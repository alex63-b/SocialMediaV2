package RepositoryTests.ConcreteTests.Memory;

import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.MemoryRepository;
import Repository.Observer.ObservableUserRepository;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.MemoryRepositoryFactory;
import RepositoryTests.ConcreteTests.ConcreteRepoTestHelper;
import org.junit.jupiter.api.Test;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;

import java.security.InvalidParameterException;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class MemoryFriendshipRepoTest {
    private static final String config_path = "test_data/Resources/memory_test.properties";
    private ObservableUserRepository createUserRepo(Validator<User> validator){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        MemoryRepositoryFactory factory = MemoryRepositoryFactory.getMemoryRepositoryFactory();
        factory.setProperties(properties);

        ObservableUserRepository userRepo = factory.createUserRepository(validator);
        userRepo.addElement(new User(1L,"John Doe","johndoe@gmail.com","john","doe123"));
        userRepo.addElement(new User(2L,"Phil Smith","philsmith@gmail.com","phil","smith123"));
        userRepo.addElement(new User(3L,"Luke Scott","lukescott@gmail.com","luke","scott123"));
        return userRepo;
    }
    private MemoryRepository<OrderedPair<Long>,Friendship> createFriendshipRepo(Validator<Friendship> validator, ObservableUserRepository userRepo){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        MemoryRepositoryFactory factory = MemoryRepositoryFactory.getMemoryRepositoryFactory();
        factory.setProperties(properties);

        MemoryRepository<OrderedPair<Long>,Friendship> friendshipRepo = factory.createFriendshipRepository(userRepo,validator);
        if(userRepo.findElement(1L).isPresent() && userRepo.findElement(2L).isPresent() && userRepo.findElement(3L).isPresent()) {
            friendshipRepo.addElement(new Friendship(userRepo.findElement(1L).get(), userRepo.findElement(3L).get(), LocalDateTime.parse("2025-12-13T17:02:22")));
            friendshipRepo.addElement(new Friendship(userRepo.findElement(3L).get(), userRepo.findElement(2L).get(), LocalDateTime.parse("2024-07-01T21:03:24")));
            return friendshipRepo;
        }
        else{
            throw new RepositoryException("Wrong test initialization!",new InvalidParameterException(""));
        }
    }
    @Test
    public void testCascadeDelete(){
        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        ObservableUserRepository user_repo = createUserRepo(userValidator);
        MemoryRepository<OrderedPair<Long>,Friendship> friendship_repo = createFriendshipRepo(friendshipValidator,user_repo);

        ConcreteRepoTestHelper.cascadeDelete(user_repo,friendship_repo);
    }

    @Test
    public void testCascadeModify(){
        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        ObservableUserRepository user_repo = createUserRepo(userValidator);
        MemoryRepository<OrderedPair<Long>,Friendship> friendship_repo = createFriendshipRepo(friendshipValidator,user_repo);

        ConcreteRepoTestHelper.cascadeModify(user_repo,friendship_repo);
    }

    @Test
    public void testErrorAdd(){
        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        ObservableUserRepository user_repo = createUserRepo(userValidator);
        MemoryRepository<OrderedPair<Long>,Friendship> friendship_repo = createFriendshipRepo(friendshipValidator,user_repo);

        ConcreteRepoTestHelper.errorAdd(user_repo,friendship_repo);
    }
}
