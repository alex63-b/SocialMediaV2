package ServiceTests.FriendRequestServices;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.DTO.DTOFriendRequest;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.RepositoryFactory;
import Service.Factories.PageServiceFactory;
import Service.Factories.ServiceFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PageFriendRequestServiceTest {

    private static final String db_config_path = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(3);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(3);
    }

    private PageFriendRequestService initService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(db_config_path);
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();

        PagingRepository<Long, User> userDBRepository = factory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendshipRepository = factory.createFriendshipRepository(userDBRepository,friendshipValidator);
        FriendRequestDBRepository friendRequestRepository = factory.createFriendRequestRepository(userDBRepository,friendRequestValidator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        return serviceFactory.createFriendRequestService(friendRequestRepository,friendshipRepository,userDBRepository);
    }
    @Test
    void findUserFriendRequests() {
        PageFriendRequestService friendRequestService = initService();

        assertEquals(0,friendRequestService.showUserFriendRequests(1L,0).getTotalNumberOfElements());

        friendRequestService.sendFriendRequest(1L,2L);

        assertEquals(1, friendRequestService.showUserFriendRequests(2L,0).getTotalNumberOfElements());
        assertEquals(1L,friendRequestService.showUserFriendRequests(2L,0).getElementsOnPage().iterator().next().getUserId());

        assertEquals(0, ((List<DTOFriendRequest>)friendRequestService.showUserFriendRequests(2L,1).getElementsOnPage()).size());

        assertEquals(0, friendRequestService.showUserFriendRequests(3L,0).getTotalNumberOfElements());
    }

    @Test
    void sendFriendRequest() {
        PageFriendRequestService friendRequestService = initService();

        assertThrows(RepositoryException.class,() -> friendRequestService.sendFriendRequest(99L,1L));

        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,1L));
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,3L));
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(3L,1L));

        friendRequestService.sendFriendRequest(1L,2L);

        assertEquals(1,friendRequestService.showUserFriendRequests(2L,0).getTotalNumberOfElements());
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,2L));
    }

    @Test
    void acceptFriendRequest() {
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(db_config_path);
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();

        PagingRepository<Long, User> userDBRepository = factory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendshipRepository = factory.createFriendshipRepository(userDBRepository,friendshipValidator);
        FriendRequestDBRepository friendRequestRepository = factory.createFriendRequestRepository(userDBRepository,friendRequestValidator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        PageFriendRequestService friendRequestService = serviceFactory.createFriendRequestService(friendRequestRepository,friendshipRepository,userDBRepository);

        assertThrows(ValidationException.class,() -> friendRequestService.acceptFriendRequest(99L,1L));

        assertThrows(ValidationException.class,() -> friendRequestService.acceptFriendRequest(1L,1L));
        assertThrows(ValidationException.class,() -> friendRequestService.acceptFriendRequest(1L,3L));
        assertThrows(ValidationException.class,() -> friendRequestService.acceptFriendRequest(1L,2L));

        friendRequestService.sendFriendRequest(1L,2L);
        friendRequestService.acceptFriendRequest(1L,2L);

        assertEquals(0,friendRequestService.showUserFriendRequests(2L,0).getTotalNumberOfElements());
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,2L));

        assertEquals(3,friendshipRepository.size());
        assertTrue(friendshipRepository.findElement(new OrderedPair<>(1L,2L)).isPresent());
    }

    @Test
    void rejectFriendRequest() {
        PageFriendRequestService friendRequestService = initService();

        assertThrows(ValidationException.class,() -> friendRequestService.rejectFriendRequest(99L,1L));

        assertThrows(ValidationException.class,() -> friendRequestService.rejectFriendRequest(1L,1L));
        assertThrows(ValidationException.class,() -> friendRequestService.rejectFriendRequest(1L,3L));
        assertThrows(ValidationException.class,() -> friendRequestService.rejectFriendRequest(1L,2L));

        friendRequestService.sendFriendRequest(1L,2L);
        friendRequestService.rejectFriendRequest(1L,2L);

        assertEquals(0,friendRequestService.showUserFriendRequests(2L,0).getTotalNumberOfElements());
        friendRequestService.sendFriendRequest(1L,2L);
    }
}