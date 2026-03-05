package Service;

import Domain.Friendship;

import java.util.List;

public interface IFriendshipService
{
    void service_add_friendship(String username1,String username2);
    void service_delete_friendship(String username1,String username2);
    List<Friendship> service_get_friendships();
    List<String> service_getFriendsOfUser(String username);
    void service_add_request(String username1,String username2);
}
