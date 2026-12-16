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
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.DTO.DTOFriendRequest;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.RepositoryFactory;
import Repository.Helpers.SQLCondition;
import Service.Factories.PageServiceFactory;
import Service.Factories.ServiceFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PageFriendRequestServiceTest {
    @Mock private static PagingRepository<Long, User> userRepository = Mockito.mock(UserDBRepository.class);
    @Mock private static PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository = Mockito.mock(FriendshipDBRepository.class);;
    @Mock private static FriendRequestDBRepository friendRequestRepository = Mockito.mock(FriendRequestDBRepository.class);

    private static final User user1 = new User(1L,"John Doe","johndoe@gmail.com","john","doe123");
    private static final User user2 = new User(2L,"Phil Smith","philsmith@gmail.com","john","doe123");

    private final static FriendRequest pendingFriendRequest = new FriendRequest(1L,1L,2L,FriendRequestStates.PENDING,LocalDateTime.MIN);

    private static final String db_config_path = "test_data/Resources/db_test.properties";

    private static void setUpUserMock(){
        when(userRepository.findElement(1L)).thenReturn(Optional.of(user1));
        when(userRepository.findElement(2L)).thenReturn(Optional.of(user2));
    }
    private static void setUpFriendshipMock(){
        when(friendshipRepository.findElement(new OrderedPair<>(1L,2L))).thenReturn(Optional.empty());
    }
    private static void setUpFriendRequestMock(){
        when(friendRequestRepository.findFilteredOnPage(any(Pageable.class),any(SQLCondition.class))).thenReturn(new Page<>(List.of(pendingFriendRequest),1));
    }
    @BeforeAll
    public static void setUpMocks(){
        setUpUserMock();
        setUpFriendshipMock();
        setUpFriendRequestMock();
    }
    private PageFriendRequestService initService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(db_config_path);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        return serviceFactory.createFriendRequestService(friendRequestRepository,friendshipRepository,userRepository);
    }
    @Test
    void sendFriendRequestToYourself() {
        PageFriendRequestService friendRequestService = initService();
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,1L));
    }
    @Test
    void sendDuplicateFriendRequest(){
        PageFriendRequestService friendRequestService = initService();
        assertThrows(ValidationException.class,() -> friendRequestService.sendFriendRequest(1L,2L));
    }
    @Test
    void acceptFriendRequest() {
        PageFriendRequestService friendRequestService = initService();

        FriendRequest acceptedFriendRequest = friendRequestService.acceptFriendRequest(1L,2L);

        assertEquals(FriendRequestStates.APPROVED,acceptedFriendRequest.getStatus());
        verify(friendshipRepository).addElement(new Friendship(user1,user2,LocalDateTime.now()));
    }

    @Test
    void rejectFriendRequest() {
        PageFriendRequestService friendRequestService = initService();

        FriendRequest rejectedFriendRequest = friendRequestService.rejectFriendRequest(1L,2L);

        assertEquals(FriendRequestStates.REJECTED,rejectedFriendRequest.getStatus());
        verify(friendshipRepository,never()).addElement(new Friendship(user1,user2,LocalDateTime.now()));
    }
}