package TestHelpers;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Repository.Exceptions.RepositoryException;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

public class ReloadHelper {
    private static final String user_path = "test_data/Users/user_data.csv";
    private static final String friendship_path = "test_data/Friendships/friendship_data.csv";

    private static final String url = "jdbc:postgresql://localhost:5432/SMTestDB";
    private static final String user = "postgres";
    private static final String password = "postgres";

    private static final List<String> nameList = List.of("John Doe","Phil Smith","Luke Scott");
    private static final List<String> firstNameList = List.of("johndoe@gmail.com","philsmith@gmail.com","lukescott@gmail.com");
    private static final List<String> usernameList = List.of("johnfunny","philsad","lukecage");
    private static final List<String> passwordList = List.of("john123","phil456","luke789");

    private static final List<Long> id1List = List.of(1L,2L);
    private static final List<Long> id2List = List.of(3L,3L);
    private static final List<LocalDateTime> dateList = List.of(LocalDateTime.parse("2025-12-13T17:02:22"),LocalDateTime.parse("2024-07-01T21:03:24"));

    private static final List<Long> friendRequestId1List = List.of(1L,1L,2L);
    private static final List<Long> friendRequestId2List = List.of(2L,3L,3L);
    private static final List<FriendRequestStates> friendRequestStates = List.of(FriendRequestStates.REJECTED,FriendRequestStates.APPROVED,FriendRequestStates.APPROVED);
    private static final List<LocalDateTime> friendRequestDateList = List.of(LocalDateTime.parse("2024-07-13T15:02:22"),LocalDateTime.parse("2025-12-13T15:02:22"),LocalDateTime.parse("2024-07-01T19:03:24"));

    private static final List<Long> messageFromList = List.of(1L,2L,3L);
    private static final List<List<Long>> messageToList = List.of(List.of(2L),List.of(1L),List.of(1L,2L));
    private static final List<String> messageTextList = List.of("hello user 2","hello user 1","this video is awesome!");
    private static final List<LocalDateTime> messageDateList = List.of(LocalDateTime.parse("2025-09-13T17:08:22"),LocalDateTime.parse("2025-07-01T22:02:34"),LocalDateTime.parse("2025-11-20T19:03:24"));
    private static final List<Long> messageReplyList = List.of(-1L,1L,-1L);

    public static void reloadFile(){
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(user_path));
            writer.write("1,John Doe,Macaroni,johnfunny,doe123\n" +
                    "2,Phil Smith,Coulson,philsad,smith456\n" +
                    "3,Luke Scott,Smithson,lukecage,scott789");
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(friendship_path));
            writer.write("1,3,2025-12-13T17:02:22\n3,2,2024-07-01T21:03:24");
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void reloadUsersTable(Connection connection){
        try {
            String insertSql = "INSERT INTO users(first_name,last_name,username,password) VALUES (?,?,?,?)";

            PreparedStatement statementDelete = connection.prepareStatement("DELETE FROM users");
            statementDelete.executeUpdate();

            PreparedStatement statementResetId = connection.prepareStatement("ALTER SEQUENCE users_id_seq RESTART WITH 1");
            statementResetId.executeUpdate();
            IntStream.range(0, 3).forEach((i) -> {
                try {
                    PreparedStatement statement = connection.prepareStatement(insertSql);
                    statement.setString(2, nameList.get(i));
                    statement.setString(1, firstNameList.get(i));
                    statement.setString(3, usernameList.get(i));
                    statement.setString(4, passwordList.get(i));
                    statement.executeUpdate();
                } catch (SQLException e) {
                    throw new RepositoryException(e.getMessage(), e);
                }
            });
        }
        catch (SQLException exception) {
            throw new RepositoryException(exception.getMessage(), exception);
        }
    }
    private static void reloadFriendshipTable(Connection connection){
        try{
            String friendshipSql = "INSERT INTO friendships(id1,id2,friendshipDate) VALUES (?,?,?)";

            PreparedStatement statementDelete2 = connection.prepareStatement("DELETE FROM friendships");
            statementDelete2.executeUpdate();

            IntStream.range(0,2).forEach((i) -> {
                try {
                    PreparedStatement statementFriend = connection.prepareStatement(friendshipSql);
                    statementFriend.setLong(1, id1List.get(i));
                    statementFriend.setLong(2, id2List.get(i));
                    statementFriend.setTimestamp(3, Timestamp.valueOf(dateList.get(i)));
                    statementFriend.executeUpdate();
                }
                catch (SQLException e){
                    throw new RepositoryException("Something went wrong!",e.getCause());
                }
            });
        }
        catch (SQLException exception) {
            throw new RepositoryException("Something went wrong with the setup!", exception.getCause());
        }
    }
    private static void reloadFriendRequestTable(Connection connection){
        try{
            String insertFriendRequestSql = "INSERT INTO friend_requests(from_id, to_id, status, date) VALUES (?,?,?,?)";

            PreparedStatement statementDeleteFriendRequests = connection.prepareStatement("DELETE FROM friend_requests");
            statementDeleteFriendRequests.executeUpdate();

            PreparedStatement statementResetFriendRequestId = connection.prepareStatement("ALTER SEQUENCE friend_requests_id_seq RESTART WITH 1");
            statementResetFriendRequestId.executeUpdate();

            IntStream.range(0,3).forEach((i) -> {
                try{
                    PreparedStatement statementFriendRequest = connection.prepareStatement(insertFriendRequestSql);
                    statementFriendRequest.setLong(1,friendRequestId1List.get(i));
                    statementFriendRequest.setLong(2,friendRequestId2List.get(i));
                    statementFriendRequest.setString(3,friendRequestStates.get(i).toString());
                    statementFriendRequest.setTimestamp(4, Timestamp.valueOf(friendRequestDateList.get(i)));
                    statementFriendRequest.executeUpdate();
                }
                catch (SQLException e){
                    throw new RepositoryException("Something went wrong!",e.getCause());
                }
            });
        }
        catch (SQLException exception) {
            throw new RepositoryException("Something went wrong with the setup!", exception.getCause());
        }
    }
    private static void reloadMessageTable(Connection connection){
        try{
            String insertMessagesSql = "INSERT INTO messages(from_id, text, date, reply_to) VALUES (?,?,?,?) RETURNING id";
            String insertMessagesNullSql = "INSERT INTO messages(from_id, text, date) VALUES (?,?,?) RETURNING id";
            String insertMessageRecipientsSql = "INSERT INTO message_recipients(message_id,to_id) VALUES (?,?)";

            PreparedStatement statementDeleteMessages = connection.prepareStatement("DELETE FROM messages");
            statementDeleteMessages.executeUpdate();

            PreparedStatement statementResetFriendRequestId = connection.prepareStatement("ALTER SEQUENCE messages_id_seq RESTART WITH 1");
            statementResetFriendRequestId.executeUpdate();

            PreparedStatement statementDeleteMessageRecipients = connection.prepareStatement("DELETE FROM message_recipients");
            statementDeleteMessageRecipients.executeUpdate();

            IntStream.range(0,3).forEach((i) -> {
                try{
                    PreparedStatement statementFriendRequest;
                    if(messageReplyList.get(i) != -1L) {
                        statementFriendRequest = connection.prepareStatement(insertMessagesSql);

                        statementFriendRequest.setLong(1,messageFromList.get(i));
                        statementFriendRequest.setString(2,messageTextList.get(i));
                        statementFriendRequest.setTimestamp(3,Timestamp.valueOf(messageDateList.get(i)));
                        statementFriendRequest.setLong(4, messageReplyList.get(i));
                    }
                    else{
                        statementFriendRequest = connection.prepareStatement(insertMessagesNullSql);

                        statementFriendRequest.setLong(1,messageFromList.get(i));
                        statementFriendRequest.setString(2,messageTextList.get(i));
                        statementFriendRequest.setTimestamp(3,Timestamp.valueOf(messageDateList.get(i)));
                    }
                    ResultSet resultSet = statementFriendRequest.executeQuery();
                    if(resultSet.next()){
                        long generatedId = resultSet.getLong(1);
                        messageToList.get(i).forEach((to) -> {
                            try {
                                PreparedStatement insertStatement2 = connection.prepareStatement(insertMessageRecipientsSql);
                                insertStatement2.setLong(1,generatedId);
                                insertStatement2.setLong(2,to);
                                insertStatement2.executeUpdate();
                            }
                            catch (SQLException e) {
                                throw new RepositoryException(e.getMessage(),e);
                            }
                        });
                    }
                }
                catch (SQLException e){
                    throw new RepositoryException(e.getMessage(),e);
                }
            });
        }
        catch (SQLException exception) {
            throw new RepositoryException(exception.getMessage(), exception);
        }
    }
    public static void reloadDB(int howMany){
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            reloadUsersTable(connection);
            if(howMany >= 2) {
                reloadFriendshipTable(connection);
            }
            if(howMany >= 3) {
                reloadFriendRequestTable(connection);
            }
        }
        catch (SQLException e){
            throw new RepositoryException("Something went wrong!",e);
        }
    }

    public static void reloadMessageDB(){
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            reloadUsersTable(connection);
            reloadFriendshipTable(connection);
            reloadMessageTable(connection);
        }
        catch (SQLException e){
            throw new RepositoryException(e.getMessage(),e);
        }
    }
}
