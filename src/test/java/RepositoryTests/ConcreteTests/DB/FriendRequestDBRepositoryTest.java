package RepositoryTests.ConcreteTests.DB;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.ValidationException;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.DTO.DTOFriendRequestSender;
import Repository.Exceptions.RepositoryException;
import Repository.Factory.DBRepositoryFactory;
import Repository.Helpers.DefaultFilters;
import Repository.Helpers.SQLCondition;
import TestHelpers.ReloadHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.factory.PropertyFactory;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FriendRequestDBRepositoryTest {
    private static final String db_config_path = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(3);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(3);
    }

    private FriendRequestDBRepository setupRepo(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(db_config_path));

        Validator<User> userValidator = new UserValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();

        Repository<Long,User> userRepository = factory.createUserRepository(userValidator);
        return factory.createFriendRequestRepository(userRepository,friendRequestValidator);
    }
    @Test
    void findAllOnPage() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        assertThrows(RepositoryException.class, () -> friendRequestRepository.findAllOnPage(null));
        assertThrows(IllegalArgumentException.class, () -> friendRequestRepository.findAllOnPage(new Pageable(-1,-2)));

        Page<FriendRequest> firstPage = friendRequestRepository.findAllOnPage(new Pageable(0,2));
        assertEquals(3, firstPage.getTotalNumberOfElements());

        List<FriendRequest> friendRequests = (List<FriendRequest>) firstPage.getElementsOnPage();
        assertEquals(2, friendRequests.size());

        assertEquals(1L,friendRequests.getFirst().getFrom());
        assertEquals(2L,friendRequests.getFirst().getTo());

        assertEquals(1L,friendRequests.getLast().getFrom());
        assertEquals(3L,friendRequests.getLast().getTo());

        Page<FriendRequest> secondPage = friendRequestRepository.findAllOnPage(new Pageable(1,2));

        List<FriendRequest> friendRequests2 = (List<FriendRequest>) secondPage.getElementsOnPage();
        assertEquals(1, friendRequests2.size());

        assertEquals(2L,friendRequests2.getLast().getFrom());
        assertEquals(3L,friendRequests2.getLast().getTo());

        Page<FriendRequest> thirdPage = friendRequestRepository.findAllOnPage(new Pageable(3,1));

        List<FriendRequest> friendRequests3 = (List<FriendRequest>) thirdPage.getElementsOnPage();
        assertEquals(0,friendRequests3.size());

        Page<FriendRequest> testPage = friendRequestRepository.findAllOnPage(new Pageable(1,1));

        List<FriendRequest> friendRequests4 = (List<FriendRequest>) testPage.getElementsOnPage();

        assertEquals(1,friendRequests4.size());

        assertEquals(1L,friendRequests4.getFirst().getFrom());
        assertEquals(3L,friendRequests4.getFirst().getTo());
    }

    @Test
    void findAll() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        List<FriendRequest> fullRepo = friendRequestRepository.findAll(DefaultFilters::filterTrue);

        assertEquals(3,fullRepo.size());

        assertEquals(1L,fullRepo.getFirst().getFrom());
        assertEquals(2L,fullRepo.getFirst().getTo());

        assertEquals(1L,fullRepo.get(1).getFrom());
        assertEquals(3L,fullRepo.get(1).getTo());

        assertEquals(2L,fullRepo.getLast().getFrom());
        assertEquals(3L,fullRepo.getLast().getTo());

        List<FriendRequest> filterRepo = friendRequestRepository.findAll((f) -> f.getTo() == 2L);

        assertEquals(1,filterRepo.size());

        assertEquals(1L,filterRepo.getFirst().getFrom());
        assertEquals(2L,filterRepo.getFirst().getTo());

        assertThrows(RepositoryException.class,() -> friendRequestRepository.findAll(null));
    }

    @Test
    void findElement() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        assertThrows(RepositoryException.class,() -> friendRequestRepository.findElement(null));
        assertTrue(friendRequestRepository.findElement(-2L).isEmpty());

        assertTrue(friendRequestRepository.findElement(1L).isPresent());
        assertEquals(LocalDateTime.parse("2024-07-13T15:02:22"),friendRequestRepository.findElement(1L).get().getDate());
    }

    @Test
    void addElement() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        FriendRequest goodFriendRequest = new FriendRequest(4L,1L,3L,FriendRequestStates.REJECTED,LocalDateTime.parse("2022-07-13T13:07:22"));

        assertEquals(Optional.of(goodFriendRequest),friendRequestRepository.addElement(goodFriendRequest));
        assertEquals(4,friendRequestRepository.size());

        if(friendRequestRepository.findElement(4L).isPresent()) {
            assertEquals(goodFriendRequest, friendRequestRepository.findElement(4L).get());
        }
        else{
            fail();
        }

        FriendRequest wrongFriendRequest = new FriendRequest(6L,1L,99L,FriendRequestStates.REJECTED,LocalDateTime.parse("2021-07-13T13:07:22"));

        assertThrows(RepositoryException.class,() -> friendRequestRepository.addElement(wrongFriendRequest));
        assertThrows(RepositoryException.class,() -> friendRequestRepository.addElement(null));
        assertFalse(friendRequestRepository.addElement(goodFriendRequest).isPresent());
    }

    @Test
    void deleteElement() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        Optional<FriendRequest> testFriendRequest = friendRequestRepository.findElement(2L);

        assertFalse(friendRequestRepository.deleteElement(5L).isPresent());

        assertEquals(testFriendRequest,friendRequestRepository.deleteElement(2L));

        assertEquals(2,friendRequestRepository.size());
        assertFalse(friendRequestRepository.findElement(2L).isPresent());
    }

    @Test
    void modifyElement() {
        PagingRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        FriendRequest newFriendRequest = new FriendRequest(1L,1L,3L,FriendRequestStates.REJECTED,LocalDateTime.parse("2022-07-13T13:07:22"));
        FriendRequest wrongFriendRequest = new FriendRequest(1L,1L,99L,FriendRequestStates.REJECTED,LocalDateTime.parse("2021-07-13T13:07:22"));

        assertThrows(RepositoryException.class,() -> friendRequestRepository.modifyElement(null));
        assertThrows(ValidationException.class,() -> friendRequestRepository.modifyElement(new FriendRequest(-2L,1L,2L,FriendRequestStates.PENDING,LocalDateTime.parse("2022-07-13T13:07:22"))));

        assertTrue(friendRequestRepository.modifyElement(newFriendRequest).isEmpty());
        assertThrows(RepositoryException.class, () -> friendRequestRepository.modifyElement(wrongFriendRequest));

        if(friendRequestRepository.findElement(newFriendRequest.getId()).isPresent()) {
            assertEquals(LocalDateTime.parse("2022-07-13T13:07:22"),friendRequestRepository.findElement(newFriendRequest.getId()).get().getDate());
            assertEquals(FriendRequestStates.REJECTED,friendRequestRepository.findElement(newFriendRequest.getId()).get().getStatus());
        }
        else{
            fail();
        }
    }
    @Test
    void findFilteredOnPage(){
        PagingFilteredRepository<Long, FriendRequest> friendRequestRepository = setupRepo();

        assertThrows(RepositoryException.class,() -> friendRequestRepository.findFilteredOnPage(null,new SQLCondition("ceva",null)));
        assertThrows(IllegalArgumentException.class,() -> friendRequestRepository.findFilteredOnPage(new Pageable(-43,4),null));
        Page<FriendRequest> friendRequestPage1 = friendRequestRepository.findFilteredOnPage(new Pageable(0,4),null);

        assertEquals(3,friendRequestPage1.getTotalNumberOfElements());

        List<FriendRequest> friendRequests1 = (List<FriendRequest>) friendRequestPage1.getElementsOnPage();
        assertEquals(1,friendRequests1.getFirst().getFrom());
        assertEquals(2,friendRequests1.getFirst().getTo());

        assertEquals(1,friendRequests1.get(1).getFrom());
        assertEquals(3,friendRequests1.get(1).getTo());

        assertEquals(2,friendRequests1.getLast().getFrom());
        assertEquals(3,friendRequests1.getLast().getTo());

        SQLCondition filter1 = new SQLCondition("from_id=?", new ArrayList<>(List.of(2)));
        Page<FriendRequest> friendRequestPage2 = friendRequestRepository.findFilteredOnPage(new Pageable(0,2),filter1);
        assertEquals(1,friendRequestPage2.getTotalNumberOfElements());

        List<FriendRequest> friendRequests2 = (List<FriendRequest>) friendRequestPage2.getElementsOnPage();
        assertEquals(3,friendRequests2.getFirst().getTo());
        assertEquals(3L,friendRequests2.getFirst().getId());

        filter1.compose(new SQLCondition("to_id=?",new ArrayList<>(List.of(1))));
        Page<FriendRequest> friendRequestPage3 = friendRequestRepository.findFilteredOnPage(new Pageable(0,2),filter1);
        assertEquals(0,friendRequestPage3.getTotalNumberOfElements());
    }
    @Test
    void findUserFriendRequests(){
        FriendRequestDBRepository friendRequestRepository = setupRepo();

        assertThrows(RepositoryException.class,() -> friendRequestRepository.findUserFriendRequests(null,1L));
        assertThrows(RepositoryException.class,() -> friendRequestRepository.findUserFriendRequests(new Pageable(0,4),null));
        assertThrows(IllegalArgumentException.class,() -> friendRequestRepository.findUserFriendRequests(new Pageable(-43,4),1L));
        Page<DTOFriendRequestSender> friendRequestPage1 = friendRequestRepository.findUserFriendRequests(new Pageable(0,4),3L);

        assertEquals(0,friendRequestPage1.getTotalNumberOfElements());

        friendRequestRepository.addElement(new FriendRequest(99L,1L,2L,FriendRequestStates.PENDING,LocalDateTime.now()));

        Page<DTOFriendRequestSender> friendRequestPage2 = friendRequestRepository.findUserFriendRequests(new Pageable(0,2),2L);
        assertEquals(1,friendRequestPage2.getTotalNumberOfElements());

        List<DTOFriendRequestSender> friendRequests2 = (List<DTOFriendRequestSender>) friendRequestPage2.getElementsOnPage();
        assertEquals(1L,friendRequests2.getFirst().getUserId());

        Page<DTOFriendRequestSender> friendRequestPage3 = friendRequestRepository.findUserFriendRequests(new Pageable(0,2),1L);
        assertEquals(0,friendRequestPage3.getTotalNumberOfElements());
    }
}