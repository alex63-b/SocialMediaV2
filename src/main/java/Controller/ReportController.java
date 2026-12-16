package Controller;

import Controller.Observers.MVCObserver;
import Domain.Objects.FriendRequest;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingRepository;
import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.BasicFriendshipService;
import Service.Records.FriendCountRecord;
import Service.Records.FriendDateRecord;
import Service.ReportServices.ReportService;
import Service.UserServices.BasicUserService;
import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import util.datatypes.OrderedPair;
import util.event.EntityChangeEvent;
import util.event.Event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX controller for displaying user, friendship, and friend-request reports.
 */
public class ReportController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private Spinner<Integer> topNSpinner;
    @FXML private TableView<FriendCountRecord> topNTable;
    @FXML private TableColumn<FriendCountRecord,String> topNNameColumn;
    @FXML private TableColumn<FriendCountRecord,Long> topNFriendCountColumn;
    @FXML private TableColumn<FriendCountRecord,String> topNFirstNameColumn;

    @FXML private TableView<FriendCountRecord> friendSuggestionsTable;
    @FXML private TableColumn<FriendCountRecord,String> friendNameColumn;
    @FXML private TableColumn<FriendCountRecord,String> friendFirstNameColumn;
    @FXML private TableColumn<FriendCountRecord,Long> associateFriendCountColumn;
    
    @FXML private PieChart statusChart;
    @FXML private BarChart<String,Long> monthChart;

    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    
    @FXML private TableView<FriendDateRecord> dateReportTable;
    @FXML private TableColumn<FriendDateRecord,String> user1NameColumn;
    @FXML private TableColumn<FriendDateRecord,String> user1FirstNameColumn;
    @FXML private TableColumn<FriendDateRecord,String> user2NameColumn;
    @FXML private TableColumn<FriendDateRecord,String> user2FirstNameColumn;
    @FXML private TableColumn<FriendDateRecord,String> statusColumn;
    @FXML private TableColumn<FriendDateRecord,String> dateColumn;

    private ReportService reportService = null;
    private BasicUserService userService = null;
    private BasicFriendshipService friendshipService = null;
    private PageFriendRequestService friendRequestService = null;

    private final MVCObserver<EntityChangeEvent<User>> userObserver = (e) -> Platform.runLater(this::loadTopN);
    private final MVCObserver<EntityChangeEvent<Friendship>> friendshipObserver = (e) -> Platform.runLater(this::updateAll);
    private final MVCObserver<EntityChangeEvent<FriendRequest>> friendRequestObserver = (e) -> Platform.runLater(this::updateAll);

    private User currentUser = null;
    private boolean alertShown = false;

    @FXML
    private void initialize(){
        user1NameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nameUser1()));
        user1FirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().firstNameUser1()));
        user2NameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nameUser2()));
        user2FirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().firstNameUser2()));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().state()));
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().date().format(DATE_FORMAT)));

        topNNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().lastName()));
        topNFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().firstName()));
        topNFriendCountColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().friendCount()));

        friendNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().lastName()));
        friendFirstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().firstName()));
        associateFriendCountColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().friendCount()));

        LocalDate first = LocalDate.now().withDayOfMonth(1);
        fromPicker.setValue(first);
        toPicker.setValue(first.plusMonths(2));
        topNSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 3));

        fromPicker.valueProperty().addListener(o -> loadDateStats());
        toPicker.valueProperty().addListener(o -> loadDateStats());
        topNSpinner.valueProperty().addListener(o -> loadTopN());
    }

    /**
     * Initializes the report controller and registers it with the supplied services.
     *
     * @param reportService the service used to calculate report data
     * @param userService the service for user data and updates
     * @param friendshipService the service for friendship data and updates
     * @param friendRequestService the service for friend-request data and updates
     * @param currentUser the user for whom reports are displayed
     */
    public void initServices(ReportService reportService, BasicUserService userService, BasicFriendshipService friendshipService, PageFriendRequestService friendRequestService, User currentUser){
        this.reportService = reportService;

        this.userService = userService;
        this.userService.addObserver(userObserver);

        this.friendshipService = friendshipService;
        this.friendshipService.addObserver(friendshipObserver);

        this.friendRequestService = friendRequestService;
        this.friendRequestService.addObserver(friendRequestObserver);

        this.currentUser = currentUser;

        updateAll();
    }

    /**
     * This function handles a service update notification.
     */
    private void updateAll() {
        loadDateStats();
        loadTopN();
        loadFriendSuggestions();
        loadStatistics();
    }
    private void loadDateStats(){
        LocalDateTime startDate = fromPicker.getValue().atStartOfDay();
        LocalDateTime endDate = toPicker.getValue().atStartOfDay();
        if(startDate.isBefore(endDate)) {
            List<FriendDateRecord> friendRecord = reportService.getFriendsBetweenDates(fromPicker.getValue().atStartOfDay(), toPicker.getValue().atStartOfDay());
            dateReportTable.setItems(FXCollections.observableList(friendRecord));
            if(friendRecord.isEmpty()){
                if(!alertShown) {
                    alertShown = true;
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setContentText("The report is empty!");
                    alert.show();
                    alertShown = false;
                }
            }
        }
        else{
            fromPicker.setValue(endDate.minusDays(1).toLocalDate());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("The end date cannot be earlier than the start date!");
            alert.setTitle("Date choice error");
            alert.show();
        }
    }
    private void loadTopN(){
        topNTable.setItems(FXCollections.observableList(reportService.getTopUsersByFriendCount(topNSpinner.getValue())));
    }
    private void loadFriendSuggestions(){
        friendSuggestionsTable.setItems(FXCollections.observableList(reportService.getFriendSuggestions(currentUser.getId())));
    }
    private void loadStatistics(){
        statusChart.getData().setAll(reportService.getFriendRequestStateCount().stream()
                .map(friendStatus -> new PieChart.Data(friendStatus.status().toString(), friendStatus.count()))
                .toList());

        XYChart.Series<String, Long> series = new XYChart.Series<>();
        reportService.getNewFriendsPerMonth().forEach(m ->
                series.getData().add(new XYChart.Data<>(m.month().toString(), m.count())));
        monthChart.getData().setAll(List.of(series));
    }
    /**
     * Removes this controller from the observers of its services.
     */
    public void dispose() {
        userService.removeObserver(userObserver);
        friendshipService.removeObserver(friendshipObserver);
        friendRequestService.removeObserver(friendRequestObserver);
    }
}
