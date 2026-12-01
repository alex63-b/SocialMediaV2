package Service.Factories;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Repository.AbstractRepositories.MemoryRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.BasicFriendshipService;
import Service.FriendshipServices.ConsoleFriendshipService;
import Service.UserServices.BasicUserService;
import Service.UserServices.ConsoleUserService;
import util.datatypes.OrderedPair;

import java.util.Properties;

/**
 * Singleton factory for console-oriented application services.
 */
public class ConsoleServiceFactory implements ServiceFactory<Repository<Long,User>,Repository<OrderedPair<Long>,Friendship>>{
    private static Properties properties;
    private static ConsoleServiceFactory serviceFactory = null;

    private ConsoleServiceFactory(){}

    /**
     * Returns the console service factory singleton.
     *
     * @return the console service factory
     */
    static public ConsoleServiceFactory getConsoleServiceFactory(){
        if(serviceFactory == null){
            serviceFactory = new ConsoleServiceFactory();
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

    /**
     * This function creates a new user service with the given repository.
     *
     * @param userRepository a user repository, which has the data and operations needed for the user service.
     * @return A new user service, which has the given repository.
     */
    @Override
    public ConsoleUserService createUserService(Repository<Long, User> userRepository) {

        return new ConsoleUserService(userRepository);
    }

    /**
     * This function creates a new friendship service with the given repositories.
     *
     * @param friendshipRepository a friendship repository, which has the data and operations needed for the friendship service.
     * @param userRepository       a user repository, which has the users needed for the friendship service.
     * @return A new friendship service, which uses the given user and friendship repositories.
     */
    @Override
    public ConsoleFriendshipService createFriendshipService(Repository<OrderedPair<Long>, Friendship> friendshipRepository, Repository<Long, User> userRepository) {
        return new ConsoleFriendshipService(friendshipRepository,userRepository);
    }
}
