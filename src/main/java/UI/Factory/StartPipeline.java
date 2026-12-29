package UI.Factory;

import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Observer.ObservableUserRepository;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.Factory.DBRepositoryFactory;
import Repository.Factory.FileRepositoryFactory;
import Service.Factories.ConsoleServiceFactory;
import Service.Factories.PageServiceFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.ConsoleFriendshipService;
import Service.FriendshipServices.PageFriendshipService;
import Service.UserServices.ConsoleUserService;
import Service.UserServices.PageUserService;
import UI.Console.BasicConsoleMenu;
import UI.Console.ConsoleMenu;
import UI.Console.PageConsoleMenu;
import UI.GUI.StartApplication;
import javafx.application.Application;
import util.datatypes.OrderedPair;

import java.util.Properties;

/**
 * Builds and starts the configured console or graphical application pipeline.
 */
public class StartPipeline {
    Properties properties;

    /**
     * Creates a pipeline using the supplied application properties.
     *
     * @param properties the application configuration
     */
    public StartPipeline(Properties properties){
        this.properties = properties;
    }

    /**
     * Starts the file-backed console application.
     */
    public void startConsoleMenu(){
        FileRepositoryFactory repositoryFactory = FileRepositoryFactory.getFileRepositoryFactory();
        repositoryFactory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        ObservableUserRepository user_repo = repositoryFactory.createUserRepository(userValidator);
        Repository<OrderedPair<Long>,Friendship> friendship_repo = repositoryFactory.createFriendshipRepository(user_repo,friendshipValidator);

        ConsoleServiceFactory serviceFactory = ConsoleServiceFactory.getConsoleServiceFactory();
        serviceFactory.setProperties(properties);
        ConsoleFriendshipService friendshipService = serviceFactory.createFriendshipService(friendship_repo,user_repo);
        ConsoleUserService userService = serviceFactory.createUserService(user_repo);

        ConsoleMenu menu = new BasicConsoleMenu(userService,friendshipService);
        menu.mainLoop();
    }
    /**
     * Starts the database-backed paged console application.
     */
    public void startPageMenu(){
        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        UserDBRepository user_repo = factory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);
        PageUserService userService = serviceFactory.createUserService(user_repo);
        PageFriendshipService friendshipService = serviceFactory.createFriendshipService(friendship_repo,user_repo);

        ConsoleMenu menu = new PageConsoleMenu(userService,friendshipService);
        menu.mainLoop();
    }
    /**
     * Starts the JavaFX graphical application.
     */
    public void startGUIMenu(){
        Application.launch(StartApplication.class);
    }
}
