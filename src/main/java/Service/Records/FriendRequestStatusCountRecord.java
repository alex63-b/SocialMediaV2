package Service.Records;

import Domain.Objects.FriendRequestStates;

public record FriendRequestStatusCountRecord (FriendRequestStates status, Long count){
}
