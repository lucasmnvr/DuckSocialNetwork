package Repo;

import Domain.Friendship;
import Domain.User;

import java.util.List;

public interface IFriendshipRepository
{
    boolean add_friendship(String username1,String username2);
    boolean delete_friendship(String username1,String username2);
    List<Friendship> get_friendships();
    List<String> getFriendsOfUser(String username);
    boolean add_request(String username1,String username2);
}
