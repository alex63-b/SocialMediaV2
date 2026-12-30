package UI.GUI;

import Controller.Authentification.LoginController;
import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.Message;
import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.FriendRequestValidator;
import Domain.Validation.IntegrityValidation.FriendshipValidator;
import Domain.Validation.IntegrityValidation.MessageValidator;
import Domain.Validation.IntegrityValidation.UserValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Factory.DBRepositoryFactory;
import Service.Factories.PageServiceFactory;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import Service.ReportServices.ReportService;
import Service.UserServices.PageUserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.datatypes.OrderedPair;
import util.dto.ServiceDTO;
import util.factory.PropertyFactory;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * JavaFX entry point that initializes services and displays the main window.
 */
public class StartApplication extends Application {

    ExecutorService executorService = Executors.newFixedThreadPool(1);
    private void loadServices(LoginController newController){
        PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
        Properties properties = propertyFactory.propertiesFromConfigFile("config/config.properties");

        DBRepositoryFactory factory = DBRepositoryFactory.getDBRepositoryFactory();
        factory.setProperties(properties);

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();
        Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();
        Validator<Message> messageValidator = new MessageValidator(userValidator);

        UserDBRepository user_repo = factory.createUserRepository(userValidator);
        PagingRepository<OrderedPair<Long>,Friendship> friendship_repo = factory.createFriendshipRepository(user_repo,friendshipValidator);
        FriendRequestDBRepository friendRequestRepo = factory.createFriendRequestRepository(user_repo,friendRequestValidator);
        MessageDBRepository messageRepository = factory.createMessageRepository(messageValidator,user_repo);

        PageServiceFactory serviceFactory = PageServiceFactory.getPageServiceFactory();
        serviceFactory.setProperties(properties);

        PageUserService userService = serviceFactory.createUserService(user_repo);
        PageFriendshipService friendshipService = serviceFactory.createFriendshipService(friendship_repo,user_repo);
        PageFriendRequestService friendRequestService = serviceFactory.createFriendRequestService(friendRequestRepo,friendship_repo,user_repo,friendshipService);
        ReportService reportService = serviceFactory.createReportService(friendRequestRepo,friendship_repo,user_repo);
        PageMessageService messageService = serviceFactory.createMessageService(messageRepository,friendship_repo,executorService);

        ServiceDTO serviceBundle = new ServiceDTO(userService,friendshipService,friendRequestService,reportService,messageService);
        int pageSize = Integer.parseInt(properties.getProperty("db.pageSize"));

        newController.initServices(serviceBundle,pageSize);
    }
    /**
     * The main entry point for all JavaFX applications.
     * The start method is called after the init method has returned,
     * and after the system is ready for the application to begin running.
     *
     * <p>
     * NOTE: This method is called on the JavaFX Application Thread.
     * </p>
     *
     * @param primaryStage the primary stage for this application, onto which
     *                     the application scene can be set.
     *                     Applications may create other stages, if needed, but they will not be
     *                     primary stages.
     * @throws Exception if something goes wrong
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/loginForm.fxml"));
        primaryStage.setScene(new Scene(loader.load()));
        LoginController controller = loader.getController();
        loadServices(controller);

        primaryStage.setTitle("Login");
        primaryStage.show();
    }
    @Override
    public void stop(){
        executorService.shutdown();
    }
}
