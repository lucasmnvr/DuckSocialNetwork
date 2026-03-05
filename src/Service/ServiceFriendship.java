package Service;

import Domain.Friendship;
import Domain.User;
import Repo.IFriendshipRepository;
import Repo.RepoFriendship;

import java.sql.Connection;
import java.util.List;

public class ServiceFriendship implements IFriendshipService
{
    private static ServiceFriendship instance;
    private IFriendshipRepository repoFriendship;
    private Connection connection;
    private ServiceFriendship(Connection connection)
    {
        this.connection=connection;
        repoFriendship=RepoFriendship.getInstance(this.connection);
    }
    public static synchronized ServiceFriendship getInstance(Connection connection)
    {
        if (instance==null) instance=new ServiceFriendship(connection);
        return instance;
    }
    public void service_add_friendship(String username1,String username2)
    {
        if (!repoFriendship.add_friendship(username1,username2)) System.out.println("One of the users does not exist");
    }
    public void service_delete_friendship(String username1,String username2)
    {
        if (!repoFriendship.delete_friendship(username1,username2)) System.out.println("One of the users does not exist");
    }
    public List<Friendship> service_get_friendships()
    {
        return repoFriendship.get_friendships();
    }
    public List<String> service_getFriendsOfUser(String username)
    {
        return repoFriendship.getFriendsOfUser(username);
    }
    public void service_add_request(String username1,String username2)
    {
        if (!repoFriendship.add_request(username1,username2)) System.out.println("One of the users does not exist");
    }
}
