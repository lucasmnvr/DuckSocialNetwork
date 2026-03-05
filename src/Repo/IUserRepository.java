package Repo;

import Domain.*;

import java.util.List;

public interface IUserRepository
{
    boolean add_user(User user);
    boolean delete_user(String username);
    User search_user(String username);
    List<User> get_users();
    List<Duck> get_ducks(int limit, int offset);
    List<Duck> getDucksByType(DuckType type, int limit, int offset);
    int countDucks();
    int countDucksByType(DuckType type);
    List<Object> get_inbox(User user);
    void change_requestStatus(String from,String to,String status);
    void change_notificationStatus(String from,String to,Boolean status);
    User login(String username,String password);
    void logout();
    void sendMessage(String sender, String receiver, String message);
    void sendReply(String sender, String receiver, String message, int replyToMessageId);
    String receiveMessage(String sender, String receiver);
    List<Message> getConversation(String sender, String receiver);
}
