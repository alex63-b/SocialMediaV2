package RepositoryTests.ConcreteTests.File;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.File.UserFileRepository;
import Repository.Factory.FileRepositoryFactory;
import Repository.Helpers.DefaultFilters;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class UserFileRepositoryTest {
    private static final String config_path = "test_data/Resources/test_config.properties";
    private static final String empty_config_path = "test_data/Resources/empty_file_config.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadFile();
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadFile();
    }
    @Test
    void testLoad() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> validator = new UserValidator();
        Repository<Long, User> new_repo = factory.createUserRepository(validator);

        assertDoesNotThrow(() -> new UserFileRepository(validator, "test_data/Users/corrupted_data.csv"));
        assertDoesNotThrow(() -> new UserFileRepository(validator, "test_data/Users/corrupted_data_2.csv"));
        assertDoesNotThrow(() -> new UserFileRepository(validator, "test_data/Users/corrupted_data_3.csv"));

        Properties newProperties = propertyFactory.propertiesFromConfigFile(empty_config_path);
        factory.setProperties(newProperties);

        Repository<Long, User> empty_repo = factory.createUserRepository(validator);
        assertEquals(0,empty_repo.size());

        assertEquals(3,new_repo.size());
        if(new_repo.findElement(1L).isPresent() && new_repo.findElement(2L).isPresent() && new_repo.findElement(3L).isPresent()) {
            assertEquals("John Doe", new_repo.findElement(1L).get().getName());
            assertEquals("Coulson", new_repo.findElement(2L).get().getFirstName());
            assertEquals("Luke Scott", new_repo.findElement(3L).get().getName());
        }
        else{
            fail();
        }
    }

    @Test
    void testStore() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(config_path);
        FileRepositoryFactory factory = FileRepositoryFactory.getFileRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> validator = new UserValidator();
        Repository<Long, User> new_repo = factory.createUserRepository(validator);

        new_repo.addElement(new User(4L,"Mike Forge","mikeforge@gmail.com","mike","forge123"));

        Repository<Long, User> test_repo = factory.createUserRepository(validator);
        assertEquals(4,test_repo.size());
        for(User u : test_repo.findAll(DefaultFilters::filterTrue)){
            assertEquals(Optional.of(u),new_repo.findElement(u.getId()));
        }
    }
}