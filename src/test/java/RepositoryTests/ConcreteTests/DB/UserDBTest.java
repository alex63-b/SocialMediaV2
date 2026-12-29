package RepositoryTests.ConcreteTests.DB;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Helpers.SQLCondition;
import TestHelpers.ReloadHelper;
import util.factory.PropertyFactory;
import Repository.Factory.RepositoryFactory;
import Repository.Helpers.DefaultFilters;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class UserDBTest {
    private final static String configPath = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(1);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(1);
    }
    private UserDBRepository initializeRepository(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(configPath));

        Validator<User> validator = new UserValidator();
        return factory.createUserRepository(validator);
    }
    @Test
    void testLoad() {
        Repository<Long, User> new_repo = initializeRepository();

        assertEquals(3,new_repo.size());
        if(new_repo.findElement(1L).isPresent() && new_repo.findElement(2L).isPresent() && new_repo.findElement(3L).isPresent()) {
            assertEquals("John Doe", new_repo.findElement(1L).get().getName());
            assertEquals("philsmith@gmail.com", new_repo.findElement(2L).get().getFirstName());
            assertEquals("Luke Scott", new_repo.findElement(3L).get().getName());
        }
        else{
            fail();
        }
    }

    @Test
    void testStore() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        RepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(configPath));

        Validator<User> validator = new UserValidator();
        Repository<Long, User> new_repo = factory.createUserRepository(validator);

        new_repo.addElement(new User(4L,"Mike Forge","mikeforge@gmail.com","mike","forge123"));

        Repository<Long,User> test_repo = factory.createUserRepository(validator);
        assertEquals(4,test_repo.size());
        for(User u : test_repo.findAll(DefaultFilters::filterTrue)){
            assertEquals(Optional.of(u),new_repo.findElement(u.getId()));
        }
    }
    @Test
    void testFindAll(){
        Repository<Long, User> new_repo = initializeRepository();

        List<User> fullRepo = new_repo.findAll(DefaultFilters::filterTrue);

        assertEquals(3,fullRepo.size());
        assertEquals("John Doe",fullRepo.getFirst().getName());
        assertEquals("Phil Smith",fullRepo.get(1).getName());
        assertEquals("Luke Scott",fullRepo.getLast().getName());

        List<User> filterRepo = new_repo.findAll((u) -> u.getName().contains("P"));

        assertEquals(1,filterRepo.size());
        assertEquals("Phil Smith",filterRepo.getFirst().getName());

        assertThrows(RepositoryException.class,() -> new_repo.findElement(null));
    }

    @Test
    void testAdd(){
        Repository<Long, User> new_repo = initializeRepository();

        User right_user = new User(4L,"Mike","Forge","mike","forge123");
        User bad_username_user = new User(9L,"Mike","Scott","mike","scott123");

        assertEquals(Optional.of(right_user),new_repo.addElement(right_user));
        assertEquals(4,new_repo.size());
        assertThrows(RepositoryException.class,() -> new_repo.addElement(bad_username_user));

        if(new_repo.findElement(4L).isPresent()) {
            assertEquals(right_user, new_repo.findElement(4L).get());
        }
        else{
            fail();
        }

        User wrong_user = new User(9L,"John Doe","","john","doe123");

        assertThrows(ValidationException.class,() -> new_repo.addElement(wrong_user));
        assertThrows(RepositoryException.class,() -> new_repo.addElement(null));
        assertFalse(new_repo.addElement(right_user).isPresent());
    }

    @Test
    void testDelete(){
        Repository<Long, User> new_repo = initializeRepository();

        Optional<User> test_user = new_repo.findElement(2L);

        assertFalse(new_repo.deleteElement(5L).isPresent());

        assertEquals(test_user,new_repo.deleteElement(2L));

        assertEquals(2,new_repo.size());
        assertFalse(new_repo.findElement(2L).isPresent());
    }

    @Test
    void testModify(){
        Repository<Long, User> new_repo = initializeRepository();

        User new_user = new User(1L,"Mike","Loft","mike","loft123");
        User wrong_user = new User(7L,"Mike","Loft","mike","loft123");

        assertThrows(RepositoryException.class,() -> new_repo.modifyElement(null));
        assertThrows(ValidationException.class,() -> new_repo.modifyElement(new User(-2L,"a","b","c","d")));

        assertTrue(new_repo.modifyElement(new_user).isEmpty());
        assertEquals(Optional.of(wrong_user),new_repo.modifyElement(wrong_user));
        if(new_repo.findElement(new_user.getId()).isPresent()) {
            assertEquals("Mike",new_repo.findElement(new_user.getId()).get().getName());
            assertEquals("Loft",new_repo.findElement(new_user.getId()).get().getFirstName());
        }
        else{
            fail();
        }
    }
    @Test
    void testFindAllOnPage(){

        UserDBRepository userRepo = initializeRepository();

        assertThrows(RepositoryException.class, () -> userRepo.findAllOnPage(null));
        assertThrows(IllegalArgumentException.class, () -> userRepo.findAllOnPage(new Pageable(-1,-2)));

        Page<User> firstPage = userRepo.findAllOnPage(new Pageable(0,2));
        assertEquals(3, firstPage.getTotalNumberOfElements());

        List<User> users = (List<User>) firstPage.getElementsOnPage();
        assertEquals(2, users.size());

        assertEquals("John Doe",users.getFirst().getName());
        assertEquals("Phil Smith",users.getLast().getName());

        Page<User> secondPage = userRepo.findAllOnPage(new Pageable(1,2));

        List<User> users2 = (List<User>) secondPage.getElementsOnPage();
        assertEquals(1, users2.size());

        assertEquals("Luke Scott",users2.getFirst().getName());

        Page<User> thirdPage = userRepo.findAllOnPage(new Pageable(3,1));

        List<User> users3 = (List<User>) thirdPage.getElementsOnPage();
        assertEquals(0,users3.size());

        Page<User> testPage = userRepo.findAllOnPage(new Pageable(1,1));

        List<User> users4 = (List<User>) testPage.getElementsOnPage();

        assertEquals(1,users4.size());
        assertEquals("Phil Smith",users4.getFirst().getName());
    }
    @Test
    void testFindFilteredOnPage(){
        UserDBRepository userRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> userRepository.findFilteredOnPage(null,new SQLCondition("ceva",null)));
        assertThrows(IllegalArgumentException.class,() -> userRepository.findFilteredOnPage(new Pageable(-43,4),null));
        Page<User> userPage1 = userRepository.findFilteredOnPage(new Pageable(0,4),null);

        assertEquals(3,userPage1.getTotalNumberOfElements());

        List<User> users1 = (List<User>) userPage1.getElementsOnPage();
        assertEquals("John Doe",users1.getFirst().getName());
        assertEquals("Phil Smith",users1.get(1).getName());
        assertEquals("Luke Scott",users1.getLast().getName());

        SQLCondition filter1 = new SQLCondition("last_name LIKE ?", new ArrayList<>(List.of("%Phil%")));
        Page<User> userPage2 = userRepository.findFilteredOnPage(new Pageable(0,2),filter1);
        assertEquals(1,userPage2.getTotalNumberOfElements());

        List<User> users2 = (List<User>) userPage2.getElementsOnPage();
        assertEquals("Phil Smith",users2.getFirst().getName());
        assertEquals(2L,users2.getFirst().getId());

        filter1.compose(new SQLCondition("last_name LIKE ?",new ArrayList<>(List.of("%Scott%"))));
        Page<User> userPage3 = userRepository.findFilteredOnPage(new Pageable(0,2),filter1);
        assertEquals(0,userPage3.getTotalNumberOfElements());
    }
    @Test
    void testFindUsersByIds(){
        UserDBRepository userRepository = initializeRepository();

        assertThrows(RepositoryException.class,() -> userRepository.findUsersByIds(null));

        List<User> users1 = userRepository.findUsersByIds(List.of(1L,3L,-1L));
        assertEquals(2,users1.size());

        assertEquals(1L,users1.getFirst().getId());
        assertEquals("John Doe",users1.getFirst().getName());

        assertEquals(3L,users1.getLast().getId());

        List<User> users2 = userRepository.findUsersByIds(List.of(2L,4L,5L));

        assertEquals(1,users2.size());
        assertEquals(2L,users2.getFirst().getId());
    }
}
