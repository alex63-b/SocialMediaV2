package RepositoryTests.ConcreteTests.DB;

import Domain.Objects.Friendship;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.DTO.DTOFriend;
import Repository.Factory.DBRepositoryFactory;
import TestHelpers.ReloadHelper;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.RepositoryException;
import util.datatypes.Pair;
import util.factory.PropertyFactory;
import Repository.Helpers.DefaultFilters;
import RepositoryTests.ConcreteTests.ConcreteRepoTestHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class FriendshipDBTest {
    private final static String url = "jdbc:postgresql://localhost:5432/SMTestDB";
    private final static String user = "postgres";
    private final static String password = "postgres";
    private final static String configPath = "test_data/Resources/db_test.properties";
    @BeforeEach
    public void setUp(){
        ReloadHelper.reloadDB(2);
    }
    @AfterEach
    public void tearDown(){
        ReloadHelper.reloadDB(2);
    }
    private Pair<Repository<OrderedPair<Long>,Friendship>,Repository<Long,User>> initFriendshipRepository(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(configPath));

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<Long,User> user_repo = factory.createUserRepository(userValidator);
        return new Pair<>(factory.createFriendshipRepository(user_repo,friendshipValidator),user_repo);
    }

    @Test
    public void testLoad(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();

        if(friendship_repo.findElement(new OrderedPair<>(1L,3L)).isPresent()) {
            assertEquals("John Doe", friendship_repo.findElement(new OrderedPair<>(1L, 3L)).get().getFriend1().getName());
            assertEquals("Luke Scott", friendship_repo.findElement(new OrderedPair<>(1L, 3L)).get().getFriend2().getName());
        }
        else{
            fail();
        }
        if(friendship_repo.findElement(new OrderedPair<>(3L,2L)).isPresent()) {
            assertEquals("Luke Scott", friendship_repo.findElement(new OrderedPair<>(3L, 2L)).get().getFriend2().getName());
            assertEquals("Phil Smith", friendship_repo.findElement(new OrderedPair<>(3L, 2L)).get().getFriend1().getName());
        }
        else{
            fail();
        }
    }
    @Test
    public void testStore(){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(propertyFactory.propertiesFromConfigFile(configPath));

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<Long,User> user_repo = factory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>, Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);

        if(user_repo.findElement(1L).isPresent() && user_repo.findElement(2L).isPresent()) {
            friendship_repo.addElement(new Friendship(user_repo.findElement(1L).get(), user_repo.findElement(2L).get(), LocalDateTime.now()));
        }
        else{
            fail();
        }

        Repository<OrderedPair<Long>,Friendship> friendship_repo_2 = factory.createFriendshipRepository(user_repo,friendshipValidator);

        int length = 0;
        for(Friendship f : friendship_repo_2.findAll(DefaultFilters::filterTrue)){
            length += 1;
            assertEquals(Optional.of(f),friendship_repo.findElement(f.getId()));
        }
        assertEquals(3,length);
    }
    @Test
    public void testCascadeDelete(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();
        Repository<Long,User> user_repo = pair.second();

        ConcreteRepoTestHelper.cascadeDelete(user_repo,friendship_repo);
    }

    @Test
    public void testCascadeModify(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();
        Repository<Long,User> user_repo = pair.second();

        ConcreteRepoTestHelper.cascadeModify(user_repo,friendship_repo);
    }

    @Test
    public void testErrorAdd(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();
        Repository<Long,User> user_repo = pair.second();

        ConcreteRepoTestHelper.errorAdd(user_repo,friendship_repo);
    }

    @Test
    public void testFindAllOnPage(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();
        Repository<Long,User> user_repo = pair.second();

        assertInstanceOf(FriendshipDBRepository.class,friendship_repo);

        FriendshipDBRepository friendshipRepo = (FriendshipDBRepository) friendship_repo;

        assertThrows(RepositoryException.class,() -> friendshipRepo.findAllOnPage(null));
        assertThrows(IllegalArgumentException.class,() -> friendshipRepo.findAllOnPage(new Pageable(0,0)));

        Page<Friendship> firstPage = friendshipRepo.findAllOnPage(new Pageable(0,2));
        assertEquals(2,firstPage.getTotalNumberOfElements());

        List<Friendship> friendshipList1 = (List<Friendship>)firstPage.getElementsOnPage();
        assertEquals(2,friendshipList1.size());

        assertEquals("John Doe",friendshipList1.getFirst().getFriend1().getName());
        assertEquals("Luke Scott",friendshipList1.getFirst().getFriend2().getName());

        assertEquals("Phil Smith",friendshipList1.getLast().getFriend1().getName());
        assertEquals("Luke Scott",friendshipList1.getLast().getFriend2().getName());

        Page<Friendship> secondPage = friendshipRepo.findAllOnPage(new Pageable(1,2));
        List<Friendship> friendshipList2 = (List<Friendship>)secondPage.getElementsOnPage();
        assertEquals(0,friendshipList2.size());

        Page<Friendship> page3 = friendshipRepo.findAllOnPage(new Pageable(0,121));
        List<Friendship> friendshipList3 = (List<Friendship>)page3.getElementsOnPage();
        assertEquals(2,friendshipList3.size());

        assertEquals("John Doe",friendshipList3.getFirst().getFriend1().getName());
        assertEquals("Luke Scott",friendshipList3.getFirst().getFriend2().getName());

        assertEquals("Phil Smith",friendshipList3.getLast().getFriend1().getName());
        assertEquals("Luke Scott",friendshipList3.getLast().getFriend2().getName());
    }

    @Test
    public void testFindFriendsOnPage(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();

        assertInstanceOf(FriendshipDBRepository.class,friendship_repo);

        FriendshipDBRepository friendshipRepo = (FriendshipDBRepository) friendship_repo;

        assertThrows(RepositoryException.class,() -> friendshipRepo.findFriendsOnPage(4L,new Pageable(1,2)));
        assertThrows(RepositoryException.class,() -> friendshipRepo.findFriendsOnPage(1L,null));
        assertThrows(RepositoryException.class,() -> friendshipRepo.findFriendsOnPage(null,new Pageable(1,2)));
        assertThrows(IllegalArgumentException.class,() -> friendshipRepo.findFriendsOnPage(1L,new Pageable(-1,2)));

        Page<DTOFriend> page1 = friendshipRepo.findFriendsOnPage(3L,new Pageable(0,1));
        assertEquals(2,page1.getTotalNumberOfElements());

        List<DTOFriend> friends1 = (List<DTOFriend>)page1.getElementsOnPage();
        assertEquals(1,friends1.size());
        assertEquals("John Doe",friends1.getFirst().getFriendLastName());

        Page<DTOFriend> page2 = friendshipRepo.findFriendsOnPage(1L,new Pageable(2,1));
        List<DTOFriend> friends2 = (List<DTOFriend>)page2.getElementsOnPage();
        assertEquals(0,friends2.size());

        Page<DTOFriend> page3 = friendshipRepo.findFriendsOnPage(2L,new Pageable(0,16));
        List<DTOFriend> friends3 = (List<DTOFriend>)page3.getElementsOnPage();
        assertEquals(1,friends3.size());

        assertEquals("Luke Scott",friends3.getFirst().getFriendLastName());
    }

    @Test
    void convertToFriend(){
        var pair = initFriendshipRepository();
        Repository<OrderedPair<Long>,Friendship> friendship_repo = pair.first();

        assertInstanceOf(FriendshipDBRepository.class,friendship_repo);

        FriendshipDBRepository friendshipRepo = (FriendshipDBRepository) friendship_repo;

        assertThrows(RepositoryException.class,() -> friendshipRepo.convertToFriend(1L,null));
        assertThrows(RepositoryException.class,() -> friendshipRepo.convertToFriend(null,1L));
        assertThrows(RepositoryException.class,() -> friendshipRepo.convertToFriend(1L,-1L));
        assertThrows(RepositoryException.class,() -> friendshipRepo.convertToFriend(-1L,1L));

        assertEquals(Optional.empty(),friendshipRepo.convertToFriend(2L,9L));
        assertEquals(Optional.empty(),friendshipRepo.convertToFriend(9L,2L));

        Optional<DTOFriend> optionalDTOFriend = friendshipRepo.convertToFriend(1L,3L);

        assertTrue(optionalDTOFriend.isPresent());

        DTOFriend dtoFriend = optionalDTOFriend.get();

        assertEquals("John Doe",dtoFriend.getFriendLastName());
        assertEquals(1L,dtoFriend.getFriendId());
        assertEquals(LocalDateTime.parse("2025-12-13T17:02:22"),dtoFriend.getFriendshipDate());
    }
}
