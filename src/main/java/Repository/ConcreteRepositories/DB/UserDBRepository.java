package Repository.ConcreteRepositories.DB;

import Domain.Objects.User;
import Domain.Validation.IntegrityValidation.PageableValidator;
import Domain.Validation.Validator;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.RepositoryException;
import Repository.Helpers.SQLCondition;
import util.paging.Page;
import util.paging.Pageable;

import java.security.InvalidParameterException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * This class stores users in a database and provides repository operations for them.
 */
public class UserDBRepository implements PagingFilteredRepository<Long, User> {
    private final String url, user, password;
    private final Validator<User> userValidator;
    private final Validator<Pageable> pageableValidator;
    /**
     * This function creates a user database repository with the specified connection settings.
     * @param userValidator the validator used for users;
     * @param url the database connection URL;
     * @param user the database username;
     * @param password the database password;
     */
    public UserDBRepository(Validator<User> userValidator, String url, String user, String password){
        this.userValidator = userValidator;
        this.url = url;
        this.user = user;
        this.password = password;
        pageableValidator = new PageableValidator();
    }
    private User getTopUser(ResultSet resultSet){
        try {
            String name = resultSet.getString("last_name");
            String firstName = resultSet.getString("first_name");
            String username = resultSet.getString("username");
            String password = resultSet.getString("password");
            Long id = resultSet.getLong("id");
            return new User(id, name, firstName, username, password);
        }
        catch (SQLException e){
            throw new RepositoryException("The column names couldn't be found!",e.getCause());
        }
    }
    /**
     * Returns the number of users in the repository.
     * @return the number of stored users;
     */
    @Override
    public int size() {
        try(Connection connection = DriverManager.getConnection(url, user, password)){
            PreparedStatement statement = connection.prepareStatement("SELECT count(*) AS count FROM users;");
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                return resultSet.getInt(1);
            }
            return 0;
        }
        catch (SQLException exception){
            throw new RepositoryException("The size script didn't work!",exception.getCause());
        }
    }
    /**
     * Returns the users in the repository that are accepted by the filter.
     * @param filter a predicate which acts as a filter for users;
     * @return the users accepted by the filter;
     */
    @Override
    public List<User> findAll(Predicate<User> filter) {
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id");
            ResultSet set = statement.executeQuery();
            List<User> userList = new ArrayList<>();
            while(set.next()){
                User newUser = getTopUser(set);
                if(filter.test(newUser)) {
                    userList.add(newUser);
                }
            }
            return userList;
        }
        catch (SQLException e){
            throw new RepositoryException("SQL findAll error: " + e.getMessage(),e.getCause());
        }
    }

    /**
     * Finds a user by its identifier.
     * @param id the identifier of the user to find;
     * @return the user with the specified identifier, or {@code Optional.empty()} if it does not exist;
     * @throws Repository.Exceptions.RepositoryException if the identifier is null or the SQL connection doesn't work;
     */
    @Override
    public Optional<User> findElement(Long id) {
        if(id == null){
            throw new RepositoryException("The ID can't be null!",new InvalidParameterException());
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id=?");
            statement.setLong(1,id);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                String name = resultSet.getString("last_name");
                String firstName = resultSet.getString("first_name");
                String username = resultSet.getString("username");
                String password = resultSet.getString("password");
                return Optional.of(new User(id,name,firstName,username,password));
            }
            return Optional.empty();
        }
        catch(SQLException ex){
            throw new RepositoryException("SQL findElement error: " + ex.getMessage(), ex.getCause());
        }
    }

    /**
     * Validates and adds a user to the repository.
     * @param new_element the user to add;
     * @return {@code Optional.empty()} if a user with the same identifier already exists, or the added user;
     * @throws Domain.Validation.ValidationException if the user does not satisfy its validation rules;
     * @throws Repository.Exceptions.RepositoryException if the user or its identifier is null;
     */
    @Override
    public Optional<User> addElement(User new_element) {
        if(new_element == null){
            throw new RepositoryException("The new user can't be null!",new InvalidParameterException());
        }
        if(findElement(new_element.getId()).isPresent()){
            return Optional.empty();
        }
        userValidator.validate(new_element);
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("INSERT INTO users(first_name, last_name, username, password) VALUES (?,?,?,?)");
            statement.setString(1,new_element.getFirstName());
            statement.setString(2,new_element.getName());
            statement.setString(3,new_element.getUsername());
            statement.setString(4,new_element.getPassword());
            try {
                statement.executeUpdate();
                return Optional.of(new_element);
            }
            catch (SQLException e) {
                throw new RepositoryException("This username was already taken by another user!",e.getCause());
            }
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the user database couldn't be formed!",e.getCause());
        }
    }

    /**
     * Removes a user from the repository by its identifier.
     * @param id the identifier of the user to remove;
     * @return {@code Optional.empty()} if no user with the identifier exists, or the removed user;
     * @throws Repository.Exceptions.RepositoryException if the identifier is null;
     */
    @Override
    public Optional<User> deleteElement(Long id) {
        if(id == null){
            throw new RepositoryException("The ID for delete can't be null!",new InvalidParameterException());
        }
        Optional<User> foundUser = findElement(id);
        if(foundUser.isEmpty()){
            return Optional.empty();
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE id=?");
            statement.setLong(1,id);
            statement.executeUpdate();
            return foundUser;
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the user database couldn't be formed!",e.getCause());
        }
    }

    /**
     * Validates and replaces an existing user.
     * @param new_element the user containing the replacement data;
     * @return the user if no user with its identifier exists, or {@code Optional.empty()} on success;
     * @throws Domain.Validation.ValidationException if the user does not satisfy its validation rules;
     * @throws Repository.Exceptions.RepositoryException if the user or its identifier is null;
     */
    @Override
    public Optional<User> modifyElement(User new_element) {
        if(new_element == null){
            throw new RepositoryException("The new user can't be null!",new InvalidParameterException());
        }
        if(new_element.getId() == null){
            throw new RepositoryException("The new user's ID can't be null!",new InvalidParameterException());
        }
        userValidator.validate(new_element);
        if(findElement(new_element.getId()).isEmpty()){
            return Optional.of(new_element);
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement statement = connection.prepareStatement("UPDATE users SET first_name=?,last_name=? WHERE id=?");
            statement.setString(1,new_element.getFirstName());
            statement.setString(2,new_element.getName());
            statement.setLong(3,new_element.getId());
            try {
                statement.executeUpdate();
                return Optional.empty();
            }
            catch (SQLException e) {
                throw new RepositoryException("The names can't be null!",e.getCause());
            }
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the user database couldn't be formed!",e.getCause());
        }
    }

    /**
     * This function returns the wanted page based on the data from the pageable object(page number and page size)
     *
     * @param pageable an object which remembers the page count and the page size;
     * @return A page object, which contains the objects from the repository that are in the desired page.
     * @throws IllegalArgumentException, if the page number is less than 0;
     * @throws RepositoryException, if the pageable object is null or a problem appears with the SQL;
     */
    @Override
    public Page<User> findAllOnPage(Pageable pageable) {
        if(pageable == null){
            throw new RepositoryException("The pageable object can't be null!",new InvalidParameterException());
        }
        pageableValidator.validate(pageable);
        String sql = "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?";
        String sql2 = "SELECT COUNT(*) FROM users";
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1,pageable.getPageSize());
            preparedStatement.setInt(2,pageable.getPageNumber() * pageable.getPageSize());
            ResultSet resultSet = preparedStatement.executeQuery();

            List<User> users = new ArrayList<>();

            while(resultSet.next()){
                users.add(getTopUser(resultSet));
            }

            PreparedStatement countStatement = connection.prepareStatement(sql2);
            ResultSet resultSetCount = countStatement.executeQuery();
            int totalCount = 0;
            if(resultSetCount.next()){
                totalCount = resultSetCount.getInt(1);
            }
            return new Page<>(users,totalCount);
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the database couldn't be formed!",e.getCause());
        }
    }
    /**
     * Finds users on a requested page that satisfy a SQL condition.
     *
     * @param pageable the requested page and page size
     * @param filter the SQL condition and its bound parameters
     * @return a page of matching users
     */
    public Page<User> findFilteredOnPage(Pageable pageable, SQLCondition filter){
        if(filter == null || Objects.equals(filter.getSQLCondition(), "")){
            return findAllOnPage(pageable);
        }
        if(pageable == null){
            throw new RepositoryException("The pageable object can't be null!",new InvalidParameterException());
        }
        pageableValidator.validate(pageable);
        String sql = "SELECT * FROM users WHERE " + filter.getSQLCondition() + " ORDER BY id LIMIT ? OFFSET ?";
        String sql2 = "SELECT COUNT(*) FROM users WHERE " + filter.getSQLCondition();
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            List<Object> parameters = filter.getParameters();
            int parameterSize = parameters.size();

            PreparedStatement countStatement = connection.prepareStatement(sql2);

            IntStream.range(1,parameterSize + 1).forEach(
                    (index) -> {
                        try {
                            preparedStatement.setObject(index, parameters.get(index - 1));
                            countStatement.setObject(index,parameters.get(index - 1));
                        }
                        catch (SQLException e) {
                            throw new RepositoryException("Error at parameter setting!",e.getCause());
                        }
                    }
            );

            preparedStatement.setInt(parameterSize + 1,pageable.getPageSize());
            preparedStatement.setInt(parameterSize + 2,pageable.getPageNumber() * pageable.getPageSize());
            ResultSet resultSet = preparedStatement.executeQuery();

            List<User> users = new ArrayList<>();

            while(resultSet.next()){
                users.add(getTopUser(resultSet));
            }

            ResultSet resultSetCount = countStatement.executeQuery();
            int totalCount = 0;
            if(resultSetCount.next()){
                totalCount = resultSetCount.getInt(1);
            }
            return new Page<>(users,totalCount);
        }
        catch (SQLException e){
            throw new RepositoryException("The connection to the database couldn't be formed!",e.getCause());
        }
    }
    public List<User> findUsersByIds(List<Long> userIds){
        if(userIds == null){
            throw new RepositoryException("The ID list can't be null!",new InvalidParameterException());
        }
        try(Connection connection = DriverManager.getConnection(url,user,password)){
            String sqlQuery = "SELECT * FROM users WHERE id = ANY (?) ORDER BY id";
            PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery);

            Array sqlIdList = connection.createArrayOf("bigint",userIds.toArray());
            preparedStatement.setArray(1,sqlIdList);

            ResultSet resultSet = preparedStatement.executeQuery();
            List<User> userList = new ArrayList<>();
            while(resultSet.next()){
                userList.add(getTopUser(resultSet));
            }
            return userList;
        }
        catch(SQLException ex){
            throw new RepositoryException("SQL connection error: " + ex.getMessage(), ex.getCause());
        }
    }
}
