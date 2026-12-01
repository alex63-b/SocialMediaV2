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
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Service.FriendshipServices.ConsoleFriendshipService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleFriendshipServiceTest {
    private static final String file_config_path = "test_data/Resources/test_config.properties";
    @BeforeEach
    void setUp() {
        ReloadHelper.reloadFile();
    }

    @AfterEach
    void tearDown() {
        ReloadHelper.reloadFile();
    }
    @Test
    void testShowAllFriendships() {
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
        ConsoleFriendshipService service = serviceFactory.createFriendshipService(friendship_repo,user_repo);

        assertEquals("Friendship between Phil Smith(ID 2) and Luke Scott(ID 3) started on the date 1 JULY 2024, at 21:03:24;\n" +
                        "Friendship between John Doe(ID 1) and Luke Scott(ID 3) started on the date 13 DECEMBER 2025, at 17:02:22;\n",service.showAllFriendships());
    }
}