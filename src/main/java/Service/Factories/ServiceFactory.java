package Service.Factories;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Repository.Exceptions.RepositoryException;
import Service.FriendRequestServices.PageFriendRequestService;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.ConfigException;
import Service.FriendshipServices.BasicFriendshipService;
import Service.FriendshipServices.ConsoleFriendshipService;
import Service.FriendshipServices.PageFriendshipService;
import Service.UserServices.BasicUserService;
import Service.UserServices.ConsoleUserService;
import Service.UserServices.PageUserService;

import java.util.Map;
import java.util.Properties;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Creates user and friendship services matching the repository configuration.
 */
public interface ServiceFactory<U extends Repository<Long, User>, F extends Repository<OrderedPair<Long>, Friendship>> {

    /**
     * This function sets the properties of the repository factory.
     * @param newProperties a properties object, that are the new properties for the factory;
     */
    void setProperties(Properties newProperties);

    /**
     * This function creates a new user service with the given repository.
     * @param userRepository a user repository, which has the data and operations needed for the user service.
     * @return A new user service, which has the given repository.
     */
    BasicUserService createUserService(U userRepository);

    /**
     * This function creates a new friendship service with the given repositories.
     * @param friendshipRepository a friendship repository, which has the data and operations needed for the friendship service;
     * @param userRepository a user repository, which has the users needed for the friendship service;
     * @return A new friendship service, which uses the given user and friendship repositories.
     */
    BasicFriendshipService createFriendshipService(F friendshipRepository, Repository<Long, User> userRepository);
}
