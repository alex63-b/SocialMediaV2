package TestHelpers;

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
    public static void reloadDB(int howMany){
        String url = "jdbc:postgresql://localhost:5432/SMTestDB";
        String user = "postgres";
        String password = "postgres";

        List<String> nameList = List.of("John Doe","Phil Smith","Luke Scott");
        List<String> firstNameList = List.of("johndoe@gmail.com","philsmith@gmail.com","lukescott@gmail.com");
        List<String> usernameList = List.of("johnfunny","philsad","lukecage");
        List<String> passwordList = List.of("john123","phil456","luke789");

        List<Long> id1List = List.of(1L,2L);
        List<Long> id2List = List.of(3L,3L);
        List<LocalDateTime> dateList = List.of(LocalDateTime.parse("2025-12-13T17:02:22"),LocalDateTime.parse("2024-07-01T21:03:24"));

        List<Long> friendRequestId1List = List.of(1L,1L,2L);
        List<Long> friendRequestId2List = List.of(2L,3L,3L);
        List<FriendRequestStates> friendRequestStates = List.of(FriendRequestStates.REJECTED,FriendRequestStates.APPROVED,FriendRequestStates.APPROVED);
        List<LocalDateTime> friendRequestDateList = List.of(LocalDateTime.parse("2024-07-13T15:02:22"),LocalDateTime.parse("2025-12-13T15:02:22"),LocalDateTime.parse("2024-07-01T19:03:24"));

        String insertSql = "INSERT INTO users(first_name,last_name,username,password) VALUES (?,?,?,?)";
        String friendshipSql = "INSERT INTO friendships(id1,id2,friendshipDate) VALUES (?,?,?)";
        String insertFriendRequestSql = "INSERT INTO friend_requests(from_id, to_id, status, date) VALUES (?,?,?,?)";

        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statementDelete = connection.prepareStatement("DELETE FROM users");
            statementDelete.executeUpdate();
            PreparedStatement statementResetId = connection.prepareStatement("ALTER SEQUENCE users_id_seq RESTART WITH 1");
            statementResetId.executeUpdate();
            IntStream.range(0,3).forEach((i) -> {
                try {
                    PreparedStatement statement = connection.prepareStatement(insertSql);
                    statement.setString(2, nameList.get(i));
                    statement.setString(1, firstNameList.get(i));
                    statement.setString(3,usernameList.get(i));
                    statement.setString(4,passwordList.get(i));
                    statement.executeUpdate();
                }
                catch (SQLException e){
                    throw new RepositoryException("Something went wrong!",e.getCause());
                }
            });
            if(howMany >= 2) {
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
            if(howMany >= 3) {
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
        }
        catch (SQLException e){
            throw new RepositoryException("Something went wrong!",e);
        }
    }
}
