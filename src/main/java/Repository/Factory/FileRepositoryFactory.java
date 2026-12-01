package Repository.Factory;

import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.Validator;
import Repository.Observer.ObservableUserRepository;
import Repository.ConcreteRepositories.File.FriendshipFileRepository;
import Repository.ConcreteRepositories.File.UserFileRepository;
import Repository.Exceptions.ConfigException;

import java.util.Properties;

/**
 * Singleton factory for file-backed repositories.
 */
public class FileRepositoryFactory implements RepositoryFactory{
    private static Properties properties;
    private static FileRepositoryFactory repositoryFactory = null;

    private FileRepositoryFactory(){
    };

    /**
     * Returns the file repository factory singleton.
     *
     * @return the file repository factory
     */
    static public FileRepositoryFactory getFileRepositoryFactory(){
        if(repositoryFactory == null){
            repositoryFactory = new FileRepositoryFactory();
        }
        return repositoryFactory;
    }
    /**
     * Sets the properties of the factory to new, fresh properties;
     *
     * @param newProperties a new properties object that represent the properties of the program;
     */
    @Override
    public void setProperties(Properties newProperties) {
        if(newProperties == null){
            throw new ConfigException("The new properties can't be null!");
        }
        if(newProperties.containsKey("repository.type")){
            if(newProperties.getProperty("repository.type").equals("FILE")){
                properties = newProperties;
            }
            else{
                throw new ConfigException("You can't create this repository type with the file factory!");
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
    public UserFileRepository createUserRepository(Validator<User> userValidator) {
        if(properties == null){
            throw new ConfigException("When you create this repository, the properties can't be null!");
        }
        if(!properties.containsKey("file.users")){
            throw new ConfigException("These properties don't have the path of the file with the user data!");
        }
        return new UserFileRepository(userValidator,properties.getProperty("file.users"));
    }

    /**
     * Creates a new friendship repository with the friendship validator, and it takes data from the given user repository.
     *
     * @param userRepository      a repository that stores user data, it is used for supplying this repository with users;
     * @param friendshipValidator a friendship validator that checks the integrity of the friendship data;
     * @return A new friendship repository with the given properties.
     */
    public FriendshipFileRepository createFriendshipRepository(ObservableUserRepository userRepository, Validator<Friendship> friendshipValidator) {
        if(properties == null){
            throw new ConfigException("When you create this repository, the properties can't be null!");
        }
        if(!properties.containsKey("file.friendships")){
            throw new ConfigException("These properties don't have the path of the file with the friendship data!");
        }
        return new FriendshipFileRepository(userRepository,friendshipValidator,properties.getProperty("file.friendships"));
    }
}
