package ServiceTests.ReportServiceTests;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingRepository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Helpers.DefaultFilters;
import Service.Factories.PageServiceFactory;
import Service.Records.FriendCountRecord;
import Service.Records.FriendDateRecord;
import Service.Records.FriendRequestStatusCountRecord;
import Service.Records.NewFriendMonthRecord;
import Service.ReportServices.ReportService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import util.datatypes.OrderedPair;
import util.factory.PropertyFactory;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    @Mock private static PagingRepository<Long, User> userRepository = Mockito.mock(UserDBRepository.class);
    @Mock private static PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository = Mockito.mock(FriendshipDBRepository.class);
    @Mock private static FriendRequestDBRepository friendRequestRepository = Mockito.mock(FriendRequestDBRepository.class);

    private static final LocalDateTime testDate = LocalDateTime.of(2026, Month.AUGUST,11,10,32,33);
    private static final String db_config_path = "test_data/Resources/db_test.properties";

    private static final User user1 = new User(1L,"John Doe","johndoe@gmail.com","john","doe123");
    private static final User user2 = new User(2L,"Phil Smith","philsmith@gmail.com","phil","smith123");
    private static final User user3 = new User(3L, "Luke Scott", "lukescott@gmail.com","luke","scott123");

    private static void setUpUserMocks(){
        Mockito.when(userRepository.findElement(1L)).thenReturn(Optional.of(user1));
        Mockito.when(userRepository.findElement(2L)).thenReturn(Optional.of(user2));
        Mockito.when(userRepository.findElement(3L)).thenReturn(Optional.of(user3));
    }
    private static void setUpFriendshipMocks(){
        Mockito.when(friendshipRepository.findAll(Mockito.any())).thenReturn(List.of(new Friendship(user1,user3,testDate.plusMinutes(30)),
                new Friendship(user2,user3,testDate.plusMinutes(25))));
    }

    private static void setUpFriendRequestsMocks(){
        Mockito.when(friendRequestRepository.findAll(Mockito.any())).thenReturn(
                List.of(new FriendRequest(1L,1L,2L, FriendRequestStates.PENDING,testDate.minusMinutes(10)),
                        new FriendRequest(2L,1L,3L, FriendRequestStates.APPROVED,testDate.plusMinutes(20)),
        new FriendRequest(3L,2L,3L, FriendRequestStates.APPROVED,testDate.plusMinutes(10))));
    }

    private ReportService initService(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile(db_config_path);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        return serviceFactory.createReportService(friendRequestRepository,friendshipRepository,userRepository);
    }

    @BeforeAll
    public static void setupMocks(){
        setUpUserMocks();
        setUpFriendshipMocks();
        setUpFriendRequestsMocks();
    }

    @Test
    void getFriendsBetweenDates() {
        ReportService reportService = initService();

        List<FriendDateRecord> friends1 = reportService.getFriendsBetweenDates(testDate.plusMinutes(20),testDate.plusMinutes(30));

        assertEquals(3,friends1.size());

        assertEquals(FriendRequestStates.APPROVED.toString(),friends1.getFirst().state());
        assertEquals("FRIENDS",friends1.getLast().state());

        assertEquals(testDate.plusMinutes(20),friends1.getFirst().date());
        assertEquals(testDate.plusMinutes(25),friends1.get(1).date());
        assertEquals(testDate.plusMinutes(30),friends1.getLast().date());
    }

    @Test
    void getTopUsersByFriendCount() {
        ReportService reportService = initService();

        List<FriendCountRecord> topUser = reportService.getTopUsersByFriendCount(1);
        assertEquals(1,topUser.size());
        assertEquals(2,topUser.getFirst().friendCount());
        assertEquals("Luke Scott",topUser.getFirst().lastName());
    }

    @Test
    void getFriendSuggestions() {
        ReportService reportService = initService();

        List<FriendCountRecord> friendSuggestions = reportService.getFriendSuggestions(1L);

        assertEquals(1,friendSuggestions.size());
        assertEquals(1,friendSuggestions.getFirst().friendCount());
        assertEquals("Phil Smith",friendSuggestions.getFirst().lastName());
    }

    @Test
    void getFriendRequestStateCount() {
        ReportService reportService = initService();

        List<FriendRequestStatusCountRecord> statusCount = reportService.getFriendRequestStateCount();

        assertEquals(3,statusCount.size());

        assertEquals(FriendRequestStates.REJECTED,statusCount.getFirst().status());
        assertEquals(0,statusCount.getFirst().count());

        assertEquals(FriendRequestStates.PENDING,statusCount.get(1).status());
        assertEquals(1,statusCount.get(1).count());

        assertEquals(FriendRequestStates.APPROVED,statusCount.getLast().status());
        assertEquals(2,statusCount.getLast().count());
    }

    @Test
    void getNewFriendsPerMonth() {
        ReportService reportService = initService();

        List<NewFriendMonthRecord> monthCount = reportService.getNewFriendsPerMonth();

        assertEquals(12,monthCount.size());

        assertEquals(2,monthCount.get(7).count());
        assertEquals(0,monthCount.getFirst().count());
        assertEquals(0,monthCount.getLast().count());

        assertEquals(Month.JANUARY,monthCount.getFirst().month());
        assertEquals(Month.AUGUST,monthCount.get(7).month());
        assertEquals(Month.DECEMBER,monthCount.getLast().month());
    }
}