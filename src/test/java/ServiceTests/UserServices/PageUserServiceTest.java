package ServiceTests.UserServices;

import Domain.Objects.SimpleUser;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.RepositoryFactory;
import Service.Factories.PageServiceFactory;
import Service.Factories.ServiceFactory;
import Service.UserServices.BasicUserService;
import Service.UserServices.ConsoleUserService;
import Service.UserServices.PageUserService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PageUserServiceTest {
    private final static String dbConfigPath = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(1);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(1);
    }

    private PageUserService initializeService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(dbConfigPath);
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> validator = new UserValidator();
        UserDBRepository new_repo = factory.createUserRepository(validator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);
        return serviceFactory.createUserService(new_repo);
    }
    @Test
    void findOnPage() {
        PageUserService service = initializeService();

        assertThrows(IllegalArgumentException.class,() -> service.findOnPage(-14));

        List<User> page1 = (List<User>)service.findOnPage(0).getElementsOnPage();
        assertEquals(2,page1.size());
        assertEquals("John Doe",page1.getFirst().getName());
        assertEquals("Phil Smith",page1.getLast().getName());

        List<User> page2 = (List<User>)service.findOnPage(1).getElementsOnPage();
        assertEquals(1,page2.size());
        assertEquals("Luke Scott",page2.getFirst().getName());

        List<User> page3 = (List<User>)service.findOnPage(2).getElementsOnPage();
        assertEquals(0,page3.size());
    }
    @Test
    void findNameOnPage(){
        PageUserService service = initializeService();

        assertThrows(IllegalArgumentException.class,() -> service.findNameOnPage(-14,"a"));

        List<User> page1 = (List<User>)service.findNameOnPage(0,"e").getElementsOnPage();
        assertEquals(2,page1.size());
        assertEquals("John Doe",page1.getFirst().getName());
        assertEquals("Luke Scott",page1.getLast().getName());

        List<User> page2 = (List<User>)service.findNameOnPage(1,"e").getElementsOnPage();
        assertEquals(0,page2.size());

        List<User> page3 = (List<User>)service.findNameOnPage(0,"").getElementsOnPage();
        assertEquals(2,page3.size());

        assertEquals("John Doe",page3.getFirst().getName());
        assertEquals("Phil Smith",page3.getLast().getName());

        List<User> page4 = (List<User>)service.findNameOnPage(1,"").getElementsOnPage();
        assertEquals(1,page4.size());

        assertEquals("Luke Scott",page4.getFirst().getName());
    }
    @Test
    void tryLogin(){
        PageUserService service = initializeService();

        assertEquals(Optional.empty(),service.tryLogin("mikeforge","sda"));
        assertEquals(Optional.empty(),service.tryLogin("johnfunny","idk"));
        assertEquals(Optional.empty(),service.tryLogin("mikeforge","john123"));

        Optional<User> foundUser = service.tryLogin("johnfunny","john123");
        assertTrue(foundUser.isPresent());

        User user = foundUser.get();
        assertEquals(1L,user.getId());
        assertEquals("John Doe",user.getName());
        assertEquals("johnfunny",user.getUsername());
        assertEquals("john123",user.getPassword());
    }

    @Test
    void getUserList(){
        PageUserService service = initializeService();

        List<User> users = service.getUserList(List.of(new SimpleUser(1L,"a","b"),new SimpleUser(3L,"c","d")));

        assertEquals(2,users.size());

        assertEquals(1L,users.getFirst().getId());
        assertEquals("John Doe",users.getFirst().getName());

        assertEquals(3L,users.getLast().getId());
    }
}