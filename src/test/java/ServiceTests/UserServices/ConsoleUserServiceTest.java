package ServiceTests.UserServices;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.Observer.ObservableUserRepository;
import Repository.Factory.FileRepositoryFactory;
import Service.Factories.ConsoleServiceFactory;
import Service.UserServices.ConsoleUserService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleUserServiceTest {
    private static final String config_path = "test_data/Resources/test_config.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
    }
    @Test
    void testShowAllUsers(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();

        ObservableUserRepository user_repo = factory.createUserRepository(userValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        ConsoleUserService service = serviceFactory.createUserService(user_repo);

        assertEquals("1. The user John Doe Macaroni;\n2. The user Phil Smith Coulson;\n3. The user Luke Scott Smithson;\n",service.showAllUsers());
    }
}