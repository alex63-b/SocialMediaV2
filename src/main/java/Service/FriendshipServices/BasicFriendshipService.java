package Service.FriendshipServices;

import Controller.Observers.MVCObservable;
import Domain.Objects.Friendship;
import util.datatypes.OrderedPair;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.AbstractRepositories.Repository;
import Repository.Exceptions.RepositoryException;
import Repository.Helpers.DefaultFilters;
import Repository.Helpers.DefaultSuppliers;
import util.event.EntityChangeEvent;
import util.event.EntityChangeEventType;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This class provides operations for managing friendships and analyzing user communities.
 */
public class BasicFriendshipService extends MVCObservable<EntityChangeEvent<Friendship>> {
    protected final Repository<OrderedPair<Long>, Friendship> friendshipRepo;
    private final Repository<Long, User> userRepo;

    /**
     * This function creates a friendship service using the specified repositories.
     * @param repo the repository used to store and retrieve friendships;
     * @param userRepo the repository used to store and retrieve users;
     */
    public BasicFriendshipService(Repository<OrderedPair<Long>, Friendship> repo, Repository<Long, User> userRepo) {
        this.friendshipRepo = repo;
        this.userRepo = userRepo;
    }

    /**
     * This function creates a friendship between two existing users using the current date and time.
     * @param userId1 the ID of the first user;
     * @param userId2 the ID of the second user;
     * @throws ValidationException if either user does not exist;
     * @throws RepositoryException if the friendship cannot be added to the repository;
     */
    public void addFriendship(Long userId1, Long userId2){
        if(userRepo.findElement(userId1).isEmpty() || userRepo.findElement(userId2).isEmpty()){
            throw new ValidationException("The users with these ID's don't exist in the list of users!");
        }
        User friend1 = userRepo.findElement(userId1).get();
        User friend2 = userRepo.findElement(userId2).get();
        Friendship new_friendship = new Friendship(friend1,friend2,LocalDateTime.now());
        Optional<Friendship> optionalFriendship = friendshipRepo.addElement(new_friendship);
        if(optionalFriendship.isEmpty()){
            throw new ValidationException("The friendship already exists in the repository!");
        }
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD,optionalFriendship.get()));
    }

    /**
     * This function removes the friendship between two users.
     * @param friendId1 the ID of the first user;
     * @param friendId2 the ID of the second user;
     * @throws ValidationException if the friendship does not exist;
     */
    public void deleteFriendship(Long friendId1, Long friendId2){
        Optional<Friendship> deletedFriendship = friendshipRepo.deleteElement(new OrderedPair<>(friendId1,friendId2));
        if(deletedFriendship.isEmpty()){
            throw new ValidationException("The ID's of the friends don't exist!");
        }
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE,deletedFriendship.get()));
    }

    /**
     * This function updates the friendship between these users with a new date.
     * @param userId1 the id of the first user of the friendship;
     * @param userId2 the id of the second user of the friendship;
     * @param date the new date and time of the friendship;
     */
    public void updateFriendship(Long userId1, Long userId2, String date){
        Optional<Friendship> oldFriendship = friendshipRepo.findElement(new OrderedPair<>(userId1,userId2));
        if(oldFriendship.isEmpty()){
            throw new ValidationException("The users with these ID's don't exist in the list of users!");
        }
        User friend1 = oldFriendship.get().getFriend1();
        User friend2 = oldFriendship.get().getFriend2();
        try {
            LocalDateTime newDate = LocalDateTime.parse(date);
            Friendship modifiedFriendship = new Friendship(friend1, friend2, newDate);
            if (friendshipRepo.modifyElement(modifiedFriendship).isPresent()) {
                throw new ValidationException("The friendship with this ID doesn't exist!");
            }
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE,modifiedFriendship,oldFriendship.get()));
        }
        catch (DateTimeParseException e){
            throw new ValidationException("The new data couldn't be parsed!(must be in ISO format)");
        }

    }
    private Map<Long,List<Long>> getAdjacencyList(){
        Map<Long,List<Long>> adjacencyList = new TreeMap<>();
        friendshipRepo.findAll(DefaultFilters::filterTrue).forEach((f) -> {
            Long id1 = f.getFriend1().getId();
            Long id2 = f.getFriend2().getId();

            adjacencyList.putIfAbsent(id1,new ArrayList<>());
            adjacencyList.putIfAbsent(id2,new ArrayList<>());

            adjacencyList.get(id1).add(id2);
            adjacencyList.get(id2).add(id1);
        });
        return adjacencyList;
    }
    private void DFS(Map<Long,List<Long>> adjacencyList, Map<Long,Long> idTracker, Long startID, Long componentCount){
        idTracker.put(startID,componentCount);
        if(adjacencyList.containsKey(startID)) {
            adjacencyList.get(startID).stream()
                    .filter((id) -> idTracker.get(id) == 0)
                    .forEach((id) -> DFS(adjacencyList, idTracker, id, componentCount));
        }
    }

    /**
     * This function counts the connected communities in the user network.
     * @return the number of connected communities;
     * @throws RepositoryException if a user referenced by a friendship cannot be found;
     */
    public int communityCount(){
        Map<Long,Long> idTracker = userRepo.findAll(DefaultFilters::filterTrue).stream()
                                              .collect(Collectors.toMap(User::getId, DefaultSuppliers::get0));
        Map<Long,List<Long>> adjacencyList = getAdjacencyList();
        idTracker.keySet()
                .forEach((id) -> {
                    if(idTracker.get(id) == 0) {
                        DFS(adjacencyList,idTracker, id, id);
                    }
                });
        return idTracker.values().stream()
                .collect(Collectors.groupingBy(DefaultSuppliers::getIdentity)).size();
    }

    /**
     * This function returns the community with the greatest shortest-path distance between its members.
     * @return the users in the most sociable community, or an empty list if no friendships exist;
     * @throws RepositoryException if a user referenced by a friendship cannot be found;
     */
    public ArrayList<User> getMostSociableCommunity(){
        Map<Long,Integer> idToPosition = new HashMap<>();
        Map<Integer,Long> positionToId = new HashMap<>();

        List<User> users = userRepo.findAll(DefaultFilters::filterTrue);

        IntStream.range(0,users.size()).forEach(position -> {
            User u = users.get(position);
            idToPosition.put(u.getId(),position);
            positionToId.put(position, u.getId());
        });
        int position = users.size();

        int maxLenRoad = 0;
        int maxPosition = -1;
        final int finalPosition = position;
        int[][] adjacencyMatrix = new int[position][position];
        if(friendshipRepo.size() > 0){
            maxLenRoad = 1;
            maxPosition = idToPosition.get(friendshipRepo.findAll(DefaultFilters::filterTrue).getFirst().getFriend1().getId());
        }
        friendshipRepo.findAll(DefaultFilters::filterTrue).forEach((f) -> {
            int i = idToPosition.get(f.getFriend1().getId());
            int j = idToPosition.get(f.getFriend2().getId());
            adjacencyMatrix[i][j] = 1;
            adjacencyMatrix[j][i] = 1;
        });
        int len_max = 1000000000;
        IntStream.range(0,finalPosition).forEach((i) -> {
            IntStream.range(0,finalPosition)
                    .filter((j) -> i != j && adjacencyMatrix[i][j] != 1)
                    .forEach((j) -> adjacencyMatrix[i][j] = len_max);
        });
        if(maxLenRoad == 0) {
            return new ArrayList<>();
        }
        for(int k = 0; k < position; k++){
            for(int i = 0; i < position; i++){
                for(int j = 0; j < position; j++){
                    if(adjacencyMatrix[i][j] > adjacencyMatrix[i][k] + adjacencyMatrix[k][j]) {
                        adjacencyMatrix[i][j] = adjacencyMatrix[i][k] + adjacencyMatrix[k][j];
                        if(adjacencyMatrix[i][j] > maxLenRoad){
                            maxLenRoad = adjacencyMatrix[i][j];
                            maxPosition = i;
                        }
                    }
                }
            }
        }

        Long idStart = positionToId.get(maxPosition);
        Map<Long,Long> idTracker = userRepo.findAll(DefaultFilters::filterTrue).stream()
                        .collect(Collectors.toMap(User::getId,DefaultSuppliers::get0));
        Map<Long,List<Long>> adjacencyList = getAdjacencyList();
        DFS(adjacencyList,idTracker,idStart,idStart);
        return new ArrayList<>(idTracker.keySet().stream()
                .filter((id) -> idTracker.get(id) != 0)
                .map(userRepo::findElement)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList());
    }

    /**
     * Returns all users that are friends with the specified user.
     *
     * @param userId the identifier of the user
     * @return the user's friends
     */
    public List<User> getUserFriendships(Long userId){
        return friendshipRepo.findAll((friendship) ->
                friendship.getFriend1().getId().equals(userId) || friendship.getFriend2().getId().equals(userId))
                .stream()
                .map((f) -> {
                    if(f.getFriend1().getId().equals(userId)){
                        return f.getFriend2();
                    }
                    else{
                        return f.getFriend1();
                    }
                })
                .sorted(Comparator.comparingLong(User::getId))
                .toList();
    }
}
