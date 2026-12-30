package Service.UserServices;

import Domain.Objects.Entity;
import Domain.Objects.SimpleUser;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingFilteredRepository;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.UserDBRepository;
import Repository.Helpers.SQLCondition;
import util.factory.PropertyFactory;
import util.paging.Page;
import util.paging.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides paged user operations for a paging repository.
 */
public class PageUserService extends BasicUserService{
    private final int pageSize;
    private final UserDBRepository userRepo;
    /**
     * This function creates a user service and sets the next available user ID.
     *
     * @param repository the repository used to store and retrieve users;
     */
    public PageUserService(UserDBRepository repository, int pageSize) {
        this.pageSize = pageSize;
        this.userRepo = repository;
        super(repository);
    }

    /**
     * This function returns a list of the users found on a given page.
     * @param pageNumber an integer that represents the page number, starts from 0;
     * @return A list of the users on that page.
     * @throws IllegalArgumentException if the page number is negative(shouldn't happen naturally)
     */
    public Page<User> findOnPage(int pageNumber) throws IllegalArgumentException{
        return userRepo.findAllOnPage(new Pageable(pageNumber,pageSize));
    }
    /**
     * Finds users whose last name contains the supplied text.
     *
     * @param pageNumber the zero-based page number
     * @param name the text to search for in user last names
     * @return a page of matching users
     */
    public Page<User> findNameOnPage(int pageNumber, String name){
        return userRepo.findFilteredOnPage(new Pageable(pageNumber,pageSize),new SQLCondition("last_name LIKE ?",
                List.of("%" + name + "%")));
    }

    /**
     * This function tries a login with the given name and the given password, if the login
     * is successful, it returns the user with those credentials, otherwise it returns Optional.empty().
     * @param username the username of the user;
     * @param password the password of the user;
     * @return Optional.empty(), if the login couldn't be made, or a user if it has been done.
     */
    public Optional<User> tryLogin(String username, String password){
        SQLCondition loginFilter = new SQLCondition("username=? AND password=?",List.of(username,password));
        Page<User> foundUser = userRepo.findFilteredOnPage(new Pageable(0,1),loginFilter);
        if(foundUser.getTotalNumberOfElements() == 0){
            return Optional.empty();
        }
        return Optional.of(foundUser.getElementsOnPage().iterator().next());
    }
    public List<User> getUserList(List<SimpleUser> simpleUserList){
        List<Long> idList = simpleUserList.stream()
                .map(Entity::getId)
                .toList();
        return userRepo.findUsersByIds(idList);
    }
}
