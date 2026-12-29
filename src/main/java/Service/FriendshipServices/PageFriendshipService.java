package Service.FriendshipServices;

import Domain.Objects.Friendship;
import Domain.Validation.ValidationException;
import Repository.ConcreteRepositories.DB.FriendshipDBRepository;
import Repository.DTO.DTOFriend;
import Repository.Exceptions.RepositoryException;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Repository.AbstractRepositories.PagingRepository;
import Repository.AbstractRepositories.Repository;
import util.paging.Page;
import util.paging.Pageable;

import java.util.Optional;

/**
 * Provides paged friendship operations for a database-backed friendship repository.
 */
public class PageFriendshipService extends BasicFriendshipService{
    final int pageSize;
    /**
     * This function creates a friendship service using the specified repositories.
     *
     * @param repo     the repository used to store and retrieve friendships;
     * @param userRepo the repository used to store and retrieve users;
     */
    public PageFriendshipService(PagingRepository<OrderedPair<Long>, Friendship> repo, Repository<Long, User> userRepo, int pageSize) {
        super(repo, userRepo);
        this.pageSize = pageSize;
    }

    /**
     * This function returns a list of the friendships found on a given page.
     * @param pageNumber an integer that represents the page number, starts from 0;
     * @return A list of the friendships on that page.
     * @throws IllegalArgumentException if the page number is negative(shouldn't happen naturally)
     */
    public Page<Friendship> findOnPage(int pageNumber) throws IllegalArgumentException{
        FriendshipDBRepository friendRepo = (FriendshipDBRepository) friendshipRepo;
        return friendRepo.findAllOnPage(new Pageable(pageNumber,pageSize));
    }

    /**
     * This function returns a list of users that is the friend list of an user;
     * @param userId an integer that represents the ID of the user;
     * @param pageNumber an integer that represents the page number, starts from 0;
     * @return A list of the user's friends;
     * @throws IllegalArgumentException if the page number is negative(shouldn't happen naturally)
     */

    public Page<DTOFriend> getUserFriendships(Long userId, int pageNumber){
        FriendshipDBRepository friendRepo = (FriendshipDBRepository) friendshipRepo;
        return friendRepo.findFriendsOnPage(userId, new Pageable(pageNumber,pageSize));
    }

    public DTOFriend getFriendDTO(Long desiredFriendId, Long otherFriendId){
        FriendshipDBRepository friendRepo = (FriendshipDBRepository) friendshipRepo;
        try{
            Optional<DTOFriend> optionalFriend = friendRepo.convertToFriend(desiredFriendId,otherFriendId);
            if(optionalFriend.isPresent()){
                return optionalFriend.get();
            }
            else{
                throw new ValidationException("The friendship between these 2 users doesn't exist!");
            }
        }
        catch (RepositoryException e) {
            throw new ValidationException(e.getMessage());
        }
    }
}
