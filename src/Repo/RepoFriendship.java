package Repo;

import Domain.Friendship;
import Domain.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class RepoFriendship implements IFriendshipRepository
{
    private static RepoFriendship instance;
    private Connection connection;
    private RepoFriendship(Connection connection)
    {
        this.connection=connection;
    }
    public static synchronized RepoFriendship getInstance(Connection connection)
    {
        if (instance==null) instance=new RepoFriendship(connection);
        return instance;
    }
    public boolean add_friendship(String username1,String username2)
    {
        try
        {
            int user1_id;
            int user2_id;
            String selectQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username1);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user1_id=rs.getInt("id");
                }
                else return false;
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username2);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user2_id=rs.getInt("id");
                }
                else return false;
            }
            String insertQuery="INSERT INTO friendships (user1_id,user2_id) VALUES (?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1,user1_id);
                insertStmt.setInt(2,user2_id);
                insertStmt.executeUpdate();
            }
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1,user2_id);
                insertStmt.setInt(2,user1_id);
                insertStmt.executeUpdate();
            }
            return true;
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la adaugare prietenie: " + e.getMessage());
            return false;
        }
    }
    public boolean delete_friendship(String username1,String username2)
    {
        try
        {
            int user1_id;
            int user2_id;
            String selectQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username1);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user1_id=rs.getInt("id");
                }
                else return false;
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username2);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user2_id=rs.getInt("id");
                }
                else return false;
            }
            String deleteQuery="DELETE FROM friendships WHERE (user1_id = ? AND user2_id = ?) OR (user1_id = ? AND user2_id = ?)";
            try(PreparedStatement deleteStmt=connection.prepareStatement(deleteQuery))
            {
                deleteStmt.setInt(1,user1_id);
                deleteStmt.setInt(2,user2_id);
                deleteStmt.setInt(3,user2_id);
                deleteStmt.setInt(4,user1_id);
                deleteStmt.executeUpdate();
                return true;
            }
        }
        catch (SQLException e) {
            System.err.println("Eroare la stergere prietenie: " + e.getMessage());
            return false;
        }
    }
    public List<Friendship> get_friendships()
    {
        try
        {
            List<Friendship> friendships=new ArrayList<>();
            String selectQuery="Select user1_id, user2_id FROM friendships";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                ResultSet rs=selectStmt.executeQuery();
                while (rs.next())
                {
                    String username1=null;
                    String username2=null;
                    int user1_id=rs.getInt("user1_id");
                    int user2_id=rs.getInt("user2_id");
                    String selectQuery2="SELECT username FROM users WHERE id = ?";
                    try(PreparedStatement selectStmt2=connection.prepareStatement(selectQuery2))
                    {
                        selectStmt2.setInt(1,user1_id);
                        ResultSet rs2=selectStmt2.executeQuery();
                        if (rs2.next())
                        {
                            username1=rs2.getString("username");
                        }
                    }
                    try(PreparedStatement selectStmt2=connection.prepareStatement(selectQuery2))
                    {
                        selectStmt2.setInt(1,user2_id);
                        ResultSet rs2=selectStmt2.executeQuery();
                        if (rs2.next())
                        {
                            username2=rs2.getString("username");
                        }
                    }
                    Friendship friendship=new Friendship(username1,username2);
                    friendships.add(friendship);
                }
                return friendships;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la preluarea prietenilor: " + e.getMessage());
            return null;
        }
    }
    public List<String> getFriendsOfUser(String username)
    {
        List<String> friends=new ArrayList<>();
        try
        {
            String selectQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    int user_id=rs.getInt("id");
                    selectQuery="SELECT user2_id FROM friendships WHERE user1_id = ?";
                    try(PreparedStatement selectStmt2=connection.prepareStatement(selectQuery))
                    {
                        selectStmt2.setInt(1,user_id);
                        ResultSet rs2=selectStmt2.executeQuery();
                        while (rs2.next())
                        {
                            int friend_id=rs2.getInt("user2_id");
                            selectQuery="SELECT username FROM users WHERE id = ?";
                            try(PreparedStatement selectStmt3=connection.prepareStatement(selectQuery))
                            {
                                selectStmt3.setInt(1,friend_id);
                                ResultSet rs3=selectStmt3.executeQuery();
                                if (rs3.next()) friends.add(rs3.getString("username"));
                            }
                        }
                    }
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return friends;
    }
    public boolean add_request(String username1,String username2)
    {
        try
        {
            int user1_id;
            int user2_id;
            String selectQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username1);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user1_id=rs.getInt("id");
                }
                else return false;
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,username2);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    user2_id=rs.getInt("id");
                }
                else return false;
            }
            String insertQuery="INSERT INTO requests (sender_id,receiver_id,request,status) VALUES (?,?,?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1,user1_id);
                insertStmt.setInt(2,user2_id);
                insertStmt.setString(3,"Utilizatorul " + username1 + " ti-a trimis o cerere de prietenie.");
                insertStmt.setString(4,"Pending");
                insertStmt.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
