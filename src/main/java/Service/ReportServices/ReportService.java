package Service.ReportServices;

import Domain.Objects.FriendRequest;
import Domain.Objects.FriendRequestStates;
import Domain.Objects.Friendship;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.AbstractRepositories.PagingRepository;
import Repository.ConcreteRepositories.DB.FriendRequestDBRepository;
import Repository.Helpers.DefaultFilters;
import Service.Records.FriendCountRecord;
import Service.Records.FriendDateRecord;
import Service.Records.FriendRequestStatusCountRecord;
import Service.Records.NewFriendMonthRecord;
import util.datatypes.OrderedPair;
import util.datatypes.Pair;

import javax.swing.tree.TreePath;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ReportService {
    private final PagingRepository<Long, User> userRepository;
    private final PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository;
    private final FriendRequestDBRepository friendRequestRepository;

    public ReportService(FriendRequestDBRepository friendRequestRepository, PagingRepository<OrderedPair<Long>, Friendship> friendshipRepository,
                         PagingRepository<Long, User> userRepository){
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
    }
    private List<FriendDateRecord> getFriendListBetweenDates(LocalDateTime startDate, LocalDateTime endDate){
        return new ArrayList<>(friendshipRepository.findAll(DefaultFilters::filterTrue).stream()
                .filter((friendship) -> (friendship.getDate().isAfter(startDate) || friendship.getDate().equals(startDate)) &&
                        (friendship.getDate().isBefore(endDate) || friendship.getDate().equals(endDate)))
                .map(friendship -> new FriendDateRecord(friendship.getFriend1().getFirstName(),friendship.getFriend1().getName(),
                        friendship.getFriend2().getFirstName(),friendship.getFriend2().getName(),"FRIENDS",friendship.getDate()))
                .toList());
    }
    private List<FriendDateRecord> getFriendRequestListBetweenDates(LocalDateTime startDate, LocalDateTime endDate){
        return friendRequestRepository.findAll(DefaultFilters::filterTrue).stream()
                .filter((friendRequest) -> (friendRequest.getDate().isAfter(startDate) || friendRequest.getDate().equals(startDate)) &&
                        (friendRequest.getDate().isBefore(endDate) || friendRequest.getDate().equals(endDate)))
                .map((friendRequest) -> {
                    Optional<User> friend1 = userRepository.findElement(friendRequest.getFrom());
                    Optional<User> friend2 = userRepository.findElement(friendRequest.getTo());
                    if(friend1.isPresent() && friend2.isPresent()) {
                        return new FriendDateRecord(friend1.get().getFirstName(), friend1.get().getName(),
                                friend2.get().getFirstName(), friend2.get().getName(), friendRequest.getStatus().toString(), friendRequest.getDate());
                    }
                    throw new ValidationException("The users in this friend request don't exist!");
                })
                .toList();
    }
    public List<FriendDateRecord> getFriendsBetweenDates(LocalDateTime startDate, LocalDateTime endDate){
        List<FriendDateRecord> friendshipList = getFriendListBetweenDates(startDate,endDate);
        friendshipList.addAll(getFriendRequestListBetweenDates(startDate,endDate));
        return friendshipList.stream()
                .sorted(Comparator.comparing(FriendDateRecord::date))
                .toList();
    }
    public List<FriendCountRecord> getTopUsersByFriendCount(int numberOfUsers){
        return friendshipRepository.findAll(DefaultFilters::filterTrue).stream()
                .flatMap(friendship -> Stream.of(friendship.getFriend1(), friendship.getFriend2()))
                .collect(Collectors.groupingBy((friendship) -> friendship,Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new FriendCountRecord(entry.getKey().getFirstName(), entry.getKey().getName(), entry.getValue()))
                .sorted(Comparator.comparingLong(FriendCountRecord::friendCount).reversed().thenComparing(FriendCountRecord::lastName).thenComparing(FriendCountRecord::firstName))
                .limit(numberOfUsers)
                .toList();
    }
    private Stream<User> getMissingFriendStream(Friendship friendship, Map<Long,Long> directFriends){
        User friend1 = friendship.getFriend1();
        User friend2 = friendship.getFriend2();
        if(directFriends.containsKey(friend1.getId()) && !directFriends.containsKey(friend2.getId())) {
            return Stream.of(friendship.getFriend2());
        }
        else if(!directFriends.containsKey(friend1.getId()) && directFriends.containsKey(friend2.getId())){
            return Stream.of(friendship.getFriend1());
        }
        else{
            return null;
        }
    }
    public List<FriendCountRecord> getFriendSuggestions(Long userId){
        List<Friendship> friendships = friendshipRepository.findAll(DefaultFilters::filterTrue);
        Map<Long,Long> directFriends = friendships.stream()
                .filter(friendship -> friendship.getFriend1().getId().equals(userId) || friendship.getFriend2().getId().equals(userId))
                .flatMap(friendship -> Stream.of(friendship.getFriend1(), friendship.getFriend2()))
                .collect(Collectors.groupingBy(User::getId,Collectors.counting()));
        return friendships.stream()
                .flatMap(friendship -> getMissingFriendStream(friendship,directFriends))
                .collect(Collectors.groupingBy(user -> user, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new FriendCountRecord(entry.getKey().getFirstName(), entry.getKey().getName(), entry.getValue()))
                .sorted(Comparator.comparingLong(FriendCountRecord::friendCount).reversed())
                .toList();
    }
    public List<FriendRequestStatusCountRecord> getFriendRequestStateCount(){
        Set<Map.Entry<FriendRequestStates,Long>> initialEntries = Arrays.stream(FriendRequestStates.values())
                .collect(Collectors.groupingBy(state -> state,Collectors.summingLong(_ -> 0L)))
                .entrySet();
        Set<Map.Entry<FriendRequestStates,Long>> friendStates = new HashSet<>(friendRequestRepository.findAll(DefaultFilters::filterTrue).stream()
                .collect(Collectors.groupingBy(FriendRequest::getStatus,Collectors.counting()))
                .entrySet());
        friendStates.addAll(initialEntries);
        return friendStates.stream()
                .map(entry -> new FriendRequestStatusCountRecord(entry.getKey(),entry.getValue()))
                .collect(Collectors.groupingBy(FriendRequestStatusCountRecord::status,Collectors.summingLong(FriendRequestStatusCountRecord::count)))
                .entrySet().stream().map(entry -> new FriendRequestStatusCountRecord(entry.getKey(),entry.getValue()))
                .sorted(Comparator.comparingLong(FriendRequestStatusCountRecord::count))
                .toList();
    }
    public List<NewFriendMonthRecord> getNewFriendsPerMonth(){
        Set<Map.Entry<Month,Long>> initialFriendCounts = Arrays.stream(Month.values())
                .collect(Collectors.groupingBy(month -> month, Collectors.summingLong(_ -> 0L)))
                .entrySet();
        Set<Map.Entry<Month,Long>> friendCounts = new HashSet<>(friendshipRepository.findAll(DefaultFilters::filterTrue).stream()
                .collect(Collectors.groupingBy(friendship -> friendship.getDate().getMonth(), Collectors.counting()))
                .entrySet());
        friendCounts.addAll(initialFriendCounts);
        return friendCounts.stream()
                .collect(Collectors.groupingBy(Map.Entry::getKey,Collectors.summingLong(Map.Entry::getValue)))
                .entrySet().stream().map(entry -> new NewFriendMonthRecord(entry.getValue(),entry.getKey()))
                .sorted(Comparator.comparing(NewFriendMonthRecord::month))
                .toList();
    }
}
