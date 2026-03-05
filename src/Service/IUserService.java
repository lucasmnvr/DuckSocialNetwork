package Service;

import Domain.*;

import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

public interface IUserService
{
    void service_add_user(String type, Map<String,Object> params);
    void service_delete_user(String username);
    User service_search_user(String username);
    User service_login(String username,String password);
    void service_logout();
    List<User> service_get_users();
    List<Duck> service_get_ducks(int limit, int offset);
    List<Duck> service_getDucksByType(DuckType type, int limit, int offset);
    int service_countDucks();
    int service_countDucksByType(DuckType type);
    List<Object> service_get_inbox(User user);
    void service_change_requestStatus(String from,String to,String status);
    void service_change_notificationStatus(String from,String to,Boolean status);
    void service_sendMessage(String sender, String receiver, String message);
    void service_sendReply(String sender, String receiver, String message, int id);
    String service_receiveMessage(String sender, String receiver);
    List<Message> service_getConversation(String sender, String receiver);
}
