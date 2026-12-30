package Service.FriendRequestServices;

import Controller.Observers.MVCObservable;
import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.AbstractRepositories.PagingRepository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.DTO.DTOFriendRequestSender;
import Repository.Helpers.SQLCondition;
import Service.FriendshipServices.BasicFriendshipService;
import util.datatypes.OrderedPair;
import util.event.EntityChangeEvent;
import util.event.EntityChangeEventType;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Paged service for displaying and processing friend requests.
 */
public class PageFriendRequestService extends MVCObservable<EntityChangeEvent<FriendRequest>> {

    private final FriendRequestDBRepository friendRequestRepository;
    private final PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository;
    private final PagingRepository<Long, User> userRepository;
    private final int pageSize;
    private final BasicFriendshipService friendshipService;

    /**
     * Creates a paged friend-request service.
     *
     * @param friendRequestRepository the friend-request repository
     * @param friendshipRepository the friendship repository
     * @param userRepository the user repository
     * @param pageSize the number of requests displayed per page
     */
    public PageFriendRequestService(FriendRequestDBRepository friendRequestRepository, PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository, PagingRepository<Long, User> userRepository, int pageSize, BasicFriendshipService friendshipService){
        this.friendRequestRepository = friendRequestRepository;
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
        this.pageSize = pageSize;
        this.friendshipService = friendshipService;
    }

    /**
     * Finds pending friend requests for a user on the requested page.
     *
     * @param userId the receiving user's identifier
     * @param pageNumber the zero-based page number
     * @return the requested page of friend requests
     */
    public Page<DTOFriendRequestSender> showUserFriendRequests(Long userId, int pageNumber){
        Pageable pageable = new Pageable(pageNumber,pageSize);
        return friendRequestRepository.findUserFriendRequests(pageable,userId);
    }

    private void validateSend(Long idSender, Long idReceiver){
        if(idSender.equals(idReceiver)){
            throw new ValidationException("You cannot send a friend request to yourself!");
        }
        if(friendshipRepository.findElement(new OrderedPair<>(idSender,idReceiver)).isPresent()){
            throw new ValidationException("You cannot send a friend request between two existing friends!");
        }
        SQLCondition existingFriendRequests = new SQLCondition("((from_id=? AND to_id=?) OR (from_id=? AND to_id=?)) AND status=?",
                        new ArrayList<>(List.of(idSender,idReceiver,idReceiver,idSender,"PENDING")));

        Pageable firstEntry = new Pageable(0,1);
        if(friendRequestRepository.findFilteredOnPage(firstEntry,existingFriendRequests).getTotalNumberOfElements() > 0){
            throw new ValidationException("You cannot send another friend request to this person, as another pending one already exists!");
        }
    }
    private FriendRequest getFriendRequest(Long idSender, Long idReceiver){
        SQLCondition existingFriendRequest = new SQLCondition("from_id=? AND to_id=? AND status=?",new ArrayList<>(List.of(idSender,idReceiver,"PENDING")));
        List<FriendRequest> friendRequests = (List<FriendRequest>) friendRequestRepository.findFilteredOnPage(new Pageable(0,1),
                existingFriendRequest).getElementsOnPage();
        if(friendRequests.isEmpty()){
            throw new ValidationException("This friend request doesn't exist!");
        }
        return friendRequests.getFirst();
    }

    /**
     * Sends a pending friend request if the users are eligible.
     *
     * @param idSender the sending user's identifier
     * @param idReceiver the receiving user's identifier
     * @throws ValidationException if the request is invalid or duplicates an existing request
     */
    public void sendFriendRequest(Long idSender, Long idReceiver){
        validateSend(idSender,idReceiver);
        FriendRequest newFriendRequest = new FriendRequest(-1L,idSender,idReceiver,FriendRequestStates.PENDING, LocalDateTime.now());
        friendRequestRepository.addElement(newFriendRequest);
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD,newFriendRequest));
    }

    /**
     * Accepts a pending friend request and creates a friendship.
     *
     * @param idSender the sending user's identifier
     * @param idReceiver the receiving user's identifier
     * @throws ValidationException if the request or one of its users does not exist
     */
    public FriendRequest acceptFriendRequest(Long idSender, Long idReceiver){
        FriendRequest friendRequest = getFriendRequest(idSender,idReceiver);
        friendRequest.approve();

        friendRequestRepository.modifyElement(friendRequest);
        Optional<User> user1 = userRepository.findElement(idSender);
        Optional<User> user2 = userRepository.findElement(idReceiver);

        if(user1.isPresent() && user2.isPresent()){
            friendshipService.addFriendship(user1.get().getId(),user2.get().getId());
            FriendRequest oldFriendRequest = new FriendRequest(friendRequest.getId(),friendRequest.getFrom(),friendRequest.getTo(),FriendRequestStates.PENDING,friendRequest.getDate());

            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE,friendRequest,oldFriendRequest));
            return friendRequest;
        }
        else{
            throw new ValidationException("Somehow the users in this friend request do not longer exist!");
        }
    }

    /**
     * Rejects a pending friend request.
     *
     * @param idSender the sending user's identifier
     * @param idReceiver the receiving user's identifier
     * @throws ValidationException if the pending request does not exist
     */
    public FriendRequest rejectFriendRequest(Long idSender, Long idReceiver){
        FriendRequest friendRequest = getFriendRequest(idSender,idReceiver);
        friendRequest.reject();
        friendRequestRepository.modifyElement(friendRequest);
        FriendRequest oldFriendRequest = new FriendRequest(friendRequest.getId(),friendRequest.getFrom(),friendRequest.getTo(),FriendRequestStates.PENDING,friendRequest.getDate());
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE,friendRequest,oldFriendRequest));
        return friendRequest;
    }
}
