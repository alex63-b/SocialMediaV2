package Service.Factories;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Exceptions.ConfigException;
import Repository.Factory.DBRepositoryFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.BasicFriendshipService;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import Service.ReportServices.ReportService;
import Service.UserServices.BasicUserService;
import Service.UserServices.PageUserService;
import util.datatypes.OrderedPair;

import java.util.Properties;
import java.util.concurrent.ExecutorService;

/**
 * Singleton factory for paged application services.
 */
public class PageServiceFactory implements ServiceFactory<UserDBRepository, PagingRepository<OrderedPair<Long>,Friendship>>{
    private static Properties properties;
    private static PageServiceFactory serviceFactory = null;

    private PageServiceFactory(){}

    /**
     * Returns the page service factory singleton.
     *
     * @return the page service factory
     */
    static public PageServiceFactory getPageServiceFactory(){
        if(serviceFactory == null){
            serviceFactory = new PageServiceFactory();
        }
        return serviceFactory;
    }
    /**
     * This function sets the properties of the repository factory.
     *
     * @param newProperties a properties object, that are the new properties for the factory;
     */
    @Override
    public void setProperties(Properties newProperties) {
        properties = newProperties;
    }
    private void checkPageParameters(){
        if(properties == null){
            throw new ConfigException("When you create this service, the properties can't be null!");
        }
        if(!properties.containsKey("db.pageSize")){
            throw new ConfigException("The given properties don't have the size of a page!");
        }
        try{
            int pageSize = Integer.parseInt(properties.getProperty("db.pageSize"));
            if (pageSize <= 0) {
                throw new ConfigException("The page size must be at least 1!");
            }
        }
        catch (NumberFormatException e){
            throw new ConfigException("The page size is not a number!");
        }
    }
    /**
     * This function creates a new user service with the given repository.
     *
     * @param userRepository a user repository, which has the data and operations needed for the user service.
     * @return A new user service, which has the given repository.
     */
    @Override
    public PageUserService createUserService(UserDBRepository userRepository) {
        checkPageParameters();
        return new PageUserService(userRepository,Integer.parseInt(properties.getProperty("db.pageSize")));
    }

    /**
     * This function creates a new friendship service with the given repositories.
     *
     * @param friendshipRepository a friendship repository, which has the data and operations needed for the friendship service.
     * @param userRepository       a user repository, which has the users needed for the friendship service.
     * @return A new friendship service, which uses the given user and friendship repositories.
     */
    @Override
    public PageFriendshipService createFriendshipService(PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository, Repository<Long, User> userRepository) {
        checkPageParameters();
        return new PageFriendshipService(friendshipRepository,userRepository,Integer.parseInt(properties.getProperty("db.pageSize")));
    }

    /**
     * This function creates a new friend request service with the given repositories.
     *
     * @param friendRequestRepository a friend request repository, which has the data and operations needed for the friend request service;
     * @param friendshipRepository    a friendship repository, which has the friendships needed for validations and friend request acceptance;
     * @return A new friend request service, which uses the given friendship and friend request repositories.
     */
    public PageFriendRequestService createFriendRequestService(FriendRequestDBRepository friendRequestRepository, PagingRepository<OrderedPair<Long>,
            Friendship> friendshipRepository, PagingRepository<Long, User> userRepository, BasicFriendshipService friendshipService) {
        checkPageParameters();
        return new PageFriendRequestService(friendRequestRepository,friendshipRepository,userRepository,Integer.parseInt(properties.getProperty("db.pageSize")),friendshipService);
    }

    public ReportService createReportService(FriendRequestDBRepository friendRequestDBRepository,
                                             PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository,
                                             PagingRepository<Long, User> userRepository){
        checkPageParameters();
        return new ReportService(friendRequestDBRepository,friendshipRepository,userRepository);
    }

    public PageMessageService createMessageService(MessageDBRepository messageDBRepository, Repository<OrderedPair<Long>, Friendship> friendshipRepository, ExecutorService executorService){
        checkPageParameters();
        return new PageMessageService(messageDBRepository,friendshipRepository,Integer.parseInt(properties.getProperty("db.pageSize")),executorService);
    }
}
