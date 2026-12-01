package Repository.Factory;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.ConcreteRepositories.File.FriendshipFileRepository;
import Repository.ConcreteRepositories.File.UserFileRepository;
import Repository.ConcreteRepositories.Memory.MemoryFriendshipRepository;
import Repository.ConcreteRepositories.Memory.MemoryUserRepository;
import Repository.Exceptions.ConfigException;

import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/**
 * This class creates repositories according to the supplied configuration properties.
 */
public interface RepositoryFactory{

    /**
     * Sets the properties of the factory to new, fresh properties;
     * @param newProperties a new properties object that represent the properties of the program;
     */
    void setProperties(Properties newProperties);

    /**
     * Creates a new user repository with the given validator, using the properties given at initialization.
     * @param userValidator a user validator, that validates the integrity of the user's data;
     * @return A new user repository with the given properties.
     */
    Repository<Long, User> createUserRepository(Validator<User> userValidator);
}
