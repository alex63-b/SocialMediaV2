package Service.UserServices;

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

/**
 * Provides paged user operations for a paging repository.
 */
public class PageUserService extends BasicUserService{
    private final int pageSize;
    private final PagingFilteredRepository<Long,User> userRepo;
    /**
     * This function creates a user service and sets the next available user ID.
     *
     * @param repository the repository used to store and retrieve users;
     */
    public PageUserService(PagingFilteredRepository<Long, User> repository, int pageSize) {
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
}
