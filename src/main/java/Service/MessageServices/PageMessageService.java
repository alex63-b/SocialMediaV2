package Service.MessageServices;

import Controller.Observers.MVCObservable;
import Domain.Objects.Friendship;
import Domain.Objects.Message;
import Domain.Objects.SimpleUser;
import Domain.Objects.User;
import Domain.Validation.ValidationException;
import Repository.AbstractRepositories.Repository;
import Repository.ConcreteRepositories.DB.MessageDBRepository;
import Repository.DTO.DTOMessageSender;
import Repository.Exceptions.RepositoryException;
import util.datatypes.OrderedPair;
import util.event.EntityChangeEvent;
import util.event.EntityChangeEventType;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class PageMessageService extends MVCObservable<EntityChangeEvent<Message>> {
    private final MessageDBRepository messageRepository;
    private final Repository<OrderedPair<Long>,Friendship> friendshipRepository;
    private final int pageSize;
    private final ExecutorService executorService;

    public PageMessageService(MessageDBRepository messageRepository, Repository<OrderedPair<Long>, Friendship> friendshipRepository,
                              int pageSize, ExecutorService executorService){
        this.executorService = executorService;
        this.messageRepository = messageRepository;
        this.friendshipRepository = friendshipRepository;
        this.pageSize = pageSize;
    }

    private void validateMessage(Message message){
        if(message.getText().isEmpty()){
            throw new ValidationException("The message can't be empty!");
        }
        message.getTo().forEach((receiver) -> {
            if(friendshipRepository.findElement(new OrderedPair<>(message.getFrom().getId(),receiver.getId())).isEmpty()){
                throw new ValidationException("The message can be sent only between existing friends!");
            }
        });
        if(message.getReply() != null) {
            Optional<Message> replyMessage = messageRepository.findElement(message.getReply());
            if (replyMessage.isPresent() && !replyMessage.get().getTo().contains(message.getFrom())){
                throw new ValidationException("You cannot send a reply to a message from another conversation!");
            }
        }
    }

    public CompletableFuture<EntityChangeEvent<Message>> sendMessage(String message, User from, List<User> to, Long replyId){
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(3000);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("The thread has been interrupted unexpectedly!");
            }
            Message newMessage = new Message(-1L,from,to,message, LocalDateTime.now(), replyId);
            validateMessage(newMessage);
            messageRepository.addElement(newMessage);
            return new EntityChangeEvent<>(EntityChangeEventType.ADD,newMessage);
        },executorService);
    }


    public Page<DTOMessageSender> showConversation(Long senderId, Long receiverId, int pageNumber){
        return messageRepository.conversationOnPage(senderId,receiverId,new Pageable(pageNumber,pageSize));
    }

    public DTOMessageSender getMessageDTO(Long messageId){
        try {
            Optional<DTOMessageSender> optionalDTO = messageRepository.convertMessage(messageId);
            if(optionalDTO.isPresent()){
                return optionalDTO.get();
            }
            else{
                throw new ValidationException("The message with this ID doesn't exist!");
            }
        }
        catch (RepositoryException e) {
            throw new ValidationException(e.getMessage());
        }
    }
}
