package Service;

import Domain.*;
import Factory.Factory;
import Factory.UserFactory;
import Repo.IFriendshipRepository;
import Repo.IUserRepository;
import Repo.RepoUser;
import Validari.Validari;
import Validari.PasswordUtility;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

public class ServiceUser implements IUserService
{
    private static ServiceUser instance;
    private IUserRepository repoUser;
    private Factory factory;
    private Connection connection;
    private ServiceUser(Connection connection)
    {
        this.connection=connection;
        this.repoUser=RepoUser.getInstance(this.connection);
        this.factory=new UserFactory();
    }
    public static synchronized ServiceUser getInstance(Connection connection)
    {
        if (instance==null) instance=new ServiceUser(connection);
        return instance;
    }
    public void service_add_user(String type, Map<String,Object> params)
    {
        if (Validari.valid_user(type,params))
        {
            String password=(String) params.get("password");
            params.put("password", PasswordUtility.hashPassword(password));
            User user=factory.createUser(type,params);
            if (!repoUser.add_user(user)) System.out.println("User already exists");
        }
        else System.out.println("Invalid user");
    }
    public void service_delete_user(String username)
    {
        repoUser.delete_user(username);
    }
    public User service_search_user(String username)
    {
        return repoUser.search_user(username);
    }
    public User service_login(String username,String password)
    {
        return repoUser.login(username,password);
    }
    public void service_logout()
    {
        repoUser.logout();
    }
    public List<User> service_get_users()
    {
        return repoUser.get_users();
    }
    public List<Duck> service_get_ducks(int limit, int offset) { return repoUser.get_ducks(limit,offset); }
    public List<Duck> service_getDucksByType(DuckType type, int limit, int offset) { return repoUser.getDucksByType(type,limit,offset); }
    public int service_countDucks() { return repoUser.countDucks(); }
    public int service_countDucksByType(DuckType type) { return repoUser.countDucksByType(type); }
    public List<Object> service_get_inbox(User user)
    {
        return repoUser.get_inbox(user);
    }
    public void service_change_requestStatus(String from,String to,String status)
    {
        repoUser.change_requestStatus(from,to,status);
    }
    public void service_change_notificationStatus(String from, String to, Boolean status)
    {
        repoUser.change_notificationStatus(from,to,status);
    }
    public void service_sendMessage(String sender, String receiver, String message)
    {
        repoUser.sendMessage(sender,receiver,message);
    }
    public void service_sendReply(String sender, String receiver, String message, int id)
    {
        repoUser.sendReply(sender,receiver,message,id);
    }
    public String service_receiveMessage(String sender, String receiver)
    {
        return repoUser.receiveMessage(sender,receiver);
    }
    public List<Message> service_getConversation(String sender, String receiver)
    {
        return repoUser.getConversation(sender,receiver);
    }
}
