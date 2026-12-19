package Repository.Factory;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Exceptions.ConfigException;
import Repository.Helpers.DBLoginParameters;
import util.datatypes.OrderedPair;

import java.util.Properties;

/**
 * Singleton factory for database-backed repositories.
 */
public class DBRepositoryFactory implements RepositoryFactory{
    private static Properties properties;
    private static DBRepositoryFactory repositoryFactory = null;

    private DBRepositoryFactory(){

    };

    /**
     * Returns the database repository factory singleton.
     *
     * @return the database repository factory
     */
    static public DBRepositoryFactory getDBRepositoryFactory(){
        if(repositoryFactory == null){
            repositoryFactory = new DBRepositoryFactory();
        }
        return repositoryFactory;
    }

    /**
     * Configures this factory with database connection properties.
     *
     * @param newProperties the application properties
     * @throws ConfigException if the properties are null or not database properties
     */
    public void setProperties(Properties newProperties){
        if(newProperties == null){
            throw new ConfigException("The new properties can't be null!");
        }
        if(newProperties.containsKey("repository.type")){
            if(newProperties.getProperty("repository.type").equals("DATABASE")){
                properties = newProperties;
            }
            else{
                throw new ConfigException("You can't create this repository type with the database factory!");
            }
        }
        else{
            throw new ConfigException("The repository type is not specified, so the properties couldn't be set!");
        }
    }
    private void checkDBProperties(){
        if(properties == null){
            throw new ConfigException("When you create this repository, the properties can't be null!");
        }
        if(!properties.containsKey("db.url")){
            throw new ConfigException("The given properties don't have the URL of the database!");
        }
        if(!properties.containsKey("db.user")){
            throw new ConfigException("The given properties don't have the user of the database!");
        }
        if(!properties.containsKey("db.password")){
            throw new ConfigException("The given properties don't have the password of the database!");
        }
    }
    /**
     * Creates a new user repository with the given validator, using the properties given at initialization.
     *
     * @param userValidator a user validator, that validates the integrity of the user's data;
     * @return A new user repository with the given properties.
     */
    @Override
    public UserDBRepository createUserRepository(Validator<User> userValidator) {
        checkDBProperties();
        return new UserDBRepository(userValidator,properties.getProperty("db.url"),properties.getProperty("db.user"),properties.getProperty("db.password"));
    }

    /**
     * Creates a new friendship repository with the friendship validator, and it takes data from the given user repository.
     *
     * @param userRepository      a repository that stores user data, it is used for supplying this repository with users;
     * @param friendshipValidator a friendship validator that checks the integrity of the friendships data;
     * @return A new friendship repository with the given properties.
     */
    public FriendshipDBRepository createFriendshipRepository(Repository<Long, User> userRepository, Validator<Friendship> friendshipValidator) {
        checkDBProperties();
        return new FriendshipDBRepository(userRepository,friendshipValidator,
                properties.getProperty("db.url"),properties.getProperty("db.user"),properties.getProperty("db.password"));
    }

    /**
     * Creates a new friend request repository with the given friend request validator and the given user repository.
     *
     * @param userRepository         a repository that stores user data, it is used for supplying this repository with users;
     * @param friendRequestValidator a friend request validator that checks the integrity of the friend request data;
     * @return A new friend request repository with the given properties.
     */
    public FriendRequestDBRepository createFriendRequestRepository(Repository<Long, User> userRepository, Validator<FriendRequest> friendRequestValidator){
        checkDBProperties();
        return new FriendRequestDBRepository(userRepository,friendRequestValidator,
                properties.getProperty("db.url"),properties.getProperty("db.user"),properties.getProperty("db.password"));
    }

    public MessageDBRepository createMessageRepository(Validator<Message> messageValidator, Repository<Long, User> userRepository){
        checkDBProperties();
        return new MessageDBRepository(messageValidator,userRepository,
                new DBLoginParameters(properties.getProperty("db.url"),properties.getProperty("db.user"),properties.getProperty("db.password")));
    }
}
