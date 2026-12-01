package Repository.Factory;

import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.MemoryRepository;
import Repository.Observer.ObservableUserRepository;
import Repository.ConcreteRepositories.Memory.MemoryFriendshipRepository;
import Repository.ConcreteRepositories.Memory.MemoryUserRepository;
import Repository.Exceptions.ConfigException;
import util.datatypes.OrderedPair;

import java.util.Properties;

/**
 * Singleton factory for in-memory repositories.
 */
public class MemoryRepositoryFactory implements RepositoryFactory{
    private static Properties properties;
    private static MemoryRepositoryFactory repositoryFactory = null;

    private MemoryRepositoryFactory(){
    };

    /**
     * Returns the memory repository factory singleton.
     *
     * @return the memory repository factory
     */
    static public MemoryRepositoryFactory getMemoryRepositoryFactory(){
        if(repositoryFactory == null){
            repositoryFactory = new MemoryRepositoryFactory();
        }
        return repositoryFactory;
    }
    @Override
    /**
     * Configures this factory with memory-repository properties.
     *
     * @param newProperties the application properties
     * @throws ConfigException if the properties are null or not memory properties
     */
    public void setProperties(Properties newProperties){
        if(newProperties == null){
            throw new ConfigException("The new properties can't be null!");
        }
        if(newProperties.containsKey("repository.type")){
            if(newProperties.getProperty("repository.type").equals("MEMORY")){
                properties = newProperties;
            }
            else{
                throw new ConfigException("You can't create this repository type with the memory factory!");
            }
        }
        else{
            throw new ConfigException("The repository type is not specified, so the properties couldn't be set!");
        }
    }
    /**
     * Creates a new user repository with the given validator, using the properties given at initialization.
     *
     * @param userValidator a user validator, that validates the integrity of the user's data;
     * @return A new user repository with the given properties.
     */
    @Override
    public ObservableUserRepository createUserRepository(Validator<User> userValidator) {
        return new MemoryUserRepository(userValidator);
    }

    /**
     * Creates a new friendship repository with the friendship validator, and it takes data from the given user repository.
     *
     * @param userRepository      a repository that stores user data, it is used for supplying this repository with users;
     * @param friendshipValidator a friendship validator that checks the integrity of the friendships data;
     * @return A new friendship repository with the given properties.
     */
    public MemoryRepository<OrderedPair<Long>,Friendship> createFriendshipRepository(ObservableUserRepository userRepository, Validator<Friendship> friendshipValidator) {
        return new MemoryFriendshipRepository(userRepository,friendshipValidator);
    }
}
