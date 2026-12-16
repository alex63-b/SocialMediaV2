package Service.Records;

import Domain.Objects.FriendRequestStates;

/**
 * Associates a friend-request state with the number of requests in that state.
 *
 * @param status the friend-request state
 * @param count the number of requests in the state
 */
public record FriendRequestStatusCountRecord (FriendRequestStates status, Long count){
}
