package ServiceTests.UserServices;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.Observer.ObservableUserRepository;
import Repository.AbstractRepositories.Repository;
import Repository.Factory.FileRepositoryFactory;
import Service.Factories.ConsoleServiceFactory;
import Service.UserServices.ConsoleUserService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.datatypes.Pair;
import util.factory.PropertyFactory;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class BasicUserServiceTest {
    private static final String config_path = "test_data/Resources/test_config.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
    }
    private Pair<Repository<Long, User>, ConsoleUserService> initializeService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();

        ObservableUserRepository user_repo = factory.createUserRepository(userValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        return new Pair<>(user_repo,serviceFactory.createUserService(user_repo));
    }
    @Test
    void testAddUser() {
        var initPair = initializeService();
        Repository<Long, User> repo = initPair.first();
        ConsoleUserService service = initPair.second();

        assertThrows(ValidationException.class,() -> service.addUser("Killie Davis","","","killie123"));

        service.addUser("Killie Davis","killiedavis","killie123","eillik123");
        assertEquals(4,repo.size());
        if(repo.findElement(4L).isPresent()) {
            assertEquals("Killie Davis", repo.findElement(4L).get().getName());
        }
        else{
            fail();
        }
    }
    @Test
    void testUpdateUser(){
        var initPair = initializeService();
        Repository<Long, User> userRepository = initPair.first();
        ConsoleUserService userService = initPair.second();

        assertThrows(ValidationException.class, () -> userService.updateUser(-1L,"ala","bala","ceva","altceva"));
        assertThrows(ValidationException.class, () -> userService.updateUser(1L,"53131553131544151","bala","a","b"));

        userService.updateUser(1L,"user","nou","locker","password");
        if(userRepository.findElement(1L).isPresent()) {
            assertEquals("user", userRepository.findElement(1L).get().getName());
            assertEquals("nou", userRepository.findElement(1L).get().getFirstName());
            assertEquals("locker", userRepository.findElement(1L).get().getUsername());
            assertEquals("password", userRepository.findElement(1L).get().getPassword());
        }
    }
    @Test
    void testDeleteUser() {
        var initPair = initializeService();
        Repository<Long, User> repo = initPair.first();
        ConsoleUserService service = initPair.second();

        assertThrows(ValidationException.class,() -> service.deleteUser(9L));
        service.deleteUser(2L);
        assertEquals(2,repo.size());
        assertEquals(Optional.empty(),repo.findElement(2L));
    }
    @Test
    void searchByName(){
        var initPair = initializeService();
        ConsoleUserService service = initPair.second();

        List<User> testList = service.searchByName("e");
        assertEquals(2,testList.size());
        assertEquals("John Doe",testList.getFirst().getName());
        assertEquals("Luke Scott",testList.getLast().getName());

        assertEquals(0,service.searchByName("fdjfajfkfajk").size());
    }
}
