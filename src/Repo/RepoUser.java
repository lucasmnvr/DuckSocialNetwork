package Repo;

import Domain.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static Validari.PasswordUtility.verifyPassword;

public class RepoUser implements IUserRepository
{
    private static RepoUser instance;
    private Connection connection;
    private RepoUser(Connection connection)
    {
        this.connection=connection;
    }
    public static synchronized RepoUser getInstance(Connection connection)
    {
        if (instance==null) instance=new RepoUser(connection);
        return instance;
    }
    public boolean add_user(User user)
    {
        try
        {
            String userInsertQuery="INSERT INTO users (username,email,password) VALUES (?,?,?) RETURNING id";
            long userId;
            try(PreparedStatement userStmt=connection.prepareStatement(userInsertQuery))
            {
                userStmt.setString(1,user.getUsername());
                userStmt.setString(2,user.getEmail());
                userStmt.setString(3,user.getPassword());

                ResultSet rs=userStmt.executeQuery();
                if(rs.next())
                {
                    userId=rs.getLong("id");
                }
                else return false;
            }
            if (user instanceof Persoana)
            {
                Persoana persoana=(Persoana) user;
                String personQuery="INSERT INTO persons (id,nume,prenume,data_nasterii,ocupatie,nivel_empatie) VALUES (?,?,?,?,?,?)";
                try(PreparedStatement personStmt=connection.prepareStatement(personQuery))
                {
                    personStmt.setLong(1,userId);
                    personStmt.setString(2,persoana.getNume());
                    personStmt.setString(3,persoana.getPrenume());
                    personStmt.setString(4,persoana.getDataNasterii());
                    personStmt.setString(5,persoana.getOcupatie());
                    personStmt.setInt(6,persoana.getNivelEmpatie());
                    personStmt.executeUpdate();
                }
            }
            else if (user instanceof Duck)
            {
                Duck duck=(Duck) user;
                String duckQuery="INSERT INTO ducks (id,tip,viteza,rezistenta) VALUES (?,?,?,?)";
                try(PreparedStatement duckStmt=connection.prepareStatement(duckQuery))
                {
                    duckStmt.setLong(1, userId);
                    duckStmt.setString(2, duck.getTip().toString());
                    duckStmt.setDouble(3, duck.getViteza());
                    duckStmt.setDouble(4, duck.getRezistenta());
                    duckStmt.executeUpdate();
                }
            }
            return true;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la adaugare: " + e.getMessage());
            return false;
        }
    }
    public boolean delete_user(String username)
    {
        try
        {
            String getIdQuery="SELECT id FROM users WHERE username = ?";
            long userId;
            try(PreparedStatement stmt=connection.prepareStatement(getIdQuery))
            {
                stmt.setString(1,username);
                ResultSet rs=stmt.executeQuery();
                if (rs.next())
                {
                    userId=rs.getLong("id");
                }
                else
                {
                    System.out.println("Utilizatorul nu exista");
                    return false;
                }
            }
            String deletePersonQuery = "DELETE FROM persons WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deletePersonQuery)) {
                stmt.setLong(1, userId);
                stmt.executeUpdate();
            }
            String deleteDuckQuery = "DELETE FROM ducks WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deleteDuckQuery)) {
                stmt.setLong(1, userId);
                stmt.executeUpdate();
            }
            String deleteUserQuery = "DELETE FROM users WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deleteUserQuery)) {
                stmt.setLong(1, userId);
                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("User deleted successfully");
                    return true;
                }
            }
            return false;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la stergere: " + e.getMessage());
            return false;
        }
    }
    public User search_user(String username)
    {
        try
        {
            String searchQuery = "SELECT u.id, u.username, u.email, u.password, " +
                    "p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                    "d.tip, d.viteza, d.rezistenta, d.id_card " +
                    "FROM users u " +
                    "LEFT JOIN persons p ON u.id = p.id " +
                    "LEFT JOIN ducks d ON u.id = d.id " +
                    "WHERE u.username = ?";

            try (PreparedStatement stmt = connection.prepareStatement(searchQuery))
            {
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next())
                {
                    String uname = rs.getString("username");
                    String email = rs.getString("email");
                    String password = rs.getString("password");

                    String nume = rs.getString("nume");
                    if (nume != null)
                    {
                        String prenume = rs.getString("prenume");
                        String dataNasterii = rs.getString("data_nasterii");
                        String ocupatie = rs.getString("ocupatie");
                        int nivelEmpatie = rs.getInt("nivel_empatie");

                        return new Persoana(uname, email, password, nume, prenume,
                                dataNasterii, ocupatie, nivelEmpatie);
                    }

                    DuckType tip = DuckType.valueOf(rs.getString("tip"));
                    if (tip.equals(DuckType.SWIMMING) || tip.equals(DuckType.FLYING))
                    {
                        double viteza = rs.getDouble("viteza");
                        double rezistenta = rs.getDouble("rezistenta");
                        int id_card = rs.getInt("id_card");

                        if (tip.equals(DuckType.SWIMMING))
                        {
                            return new SwimmingDuck(uname, email, password, tip, viteza, rezistenta, id_card);
                        }
                        else return new FlyingDuck(uname, email, password, tip, viteza, rezistenta, id_card);
                    }
                }
                return null;
            }
        }
        catch (SQLException e) {
            System.err.println("Eroare la cautare: " + e.getMessage());
            return null;
        }
    }
    public List<User> get_users()
    {
        List<User> users=new ArrayList<>();
        try
        {
            String getQuery = "SELECT u.id, u.username, u.email, u.password, " +
                    "p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                    "d.tip, d.viteza, d.rezistenta, d.id_card " +
                    "FROM users u " +
                    "LEFT JOIN persons p ON u.id = p.id " +
                    "LEFT JOIN ducks d ON u.id = d.id ";
            try(PreparedStatement stmt=connection.prepareStatement(getQuery))
            {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String uname = rs.getString("username");
                    String email = rs.getString("email");
                    String password = rs.getString("password");

                    String nume = rs.getString("nume");
                    if (nume != null) {
                        String prenume = rs.getString("prenume");
                        String dataNasterii = rs.getString("data_nasterii");
                        String ocupatie = rs.getString("ocupatie");
                        int nivelEmpatie = rs.getInt("nivel_empatie");
                        users.add(new Persoana(uname, email, password, nume, prenume, dataNasterii, ocupatie, nivelEmpatie));
                    }

                    String tipString = rs.getString("tip");
                    if (tipString != null)
                    {
                        DuckType tip = DuckType.valueOf(tipString);
                        if (tip.equals(DuckType.SWIMMING) || tip.equals(DuckType.FLYING))
                        {
                            double viteza = rs.getDouble("viteza");
                            double rezistenta = rs.getDouble("rezistenta");
                            int id_card = rs.getInt("id_card");

                            if (tip.equals(DuckType.SWIMMING))
                            {
                                users.add(new SwimmingDuck(uname, email, password, tip, viteza, rezistenta, id_card));
                            }
                            else
                            {
                                users.add(new FlyingDuck(uname, email, password, tip, viteza, rezistenta, id_card));
                            }
                        }
                    }
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return null;
        }
        return users;
    }
    public List<Duck> get_ducks(int limit, int offset)
    {
        List<Duck> ducks=new ArrayList<>();
        try
        {
            String selectQuery="SELECT u.id,u.username,u.email,u.password,d.tip,d.viteza,d.rezistenta,d.id_card FROM ducks d LEFT JOIN users u ON u.id = d.id ORDER BY u.id LIMIT ? OFFSET ?";
            try(PreparedStatement stmt=connection.prepareStatement(selectQuery))
            {
                stmt.setInt(1,limit);
                stmt.setInt(2,offset);
                ResultSet rs=stmt.executeQuery();
                while (rs.next())
                {
                    String tipString=rs.getString("tip");
                    if (tipString != null)
                    {
                        String username=rs.getString("username");
                        String email=rs.getString("email");
                        String password=rs.getString("password");
                        DuckType tip=DuckType.valueOf(rs.getString("tip"));
                        double viteza=rs.getDouble("viteza");
                        double rezistenta=rs.getDouble("rezistenta");
                        int id_card=rs.getInt("id_card");
                        if (tip.equals(DuckType.SWIMMING)) ducks.add(new SwimmingDuck(username,email,password,tip,viteza,rezistenta,id_card));
                        else ducks.add(new FlyingDuck(username,email,password,tip,viteza,rezistenta,id_card));
                    }
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return null;
        }
        return ducks;
    }
    public List<Duck> getDucksByType(DuckType type, int limit, int offset)
    {
        List<Duck> ducks=new ArrayList<>();
        try
        {
            String selectQuery="SELECT u.id,u.username,u.email,u.password,d.tip,d.viteza,d.rezistenta,d.id_card FROM ducks d LEFT JOIN users u ON u.id = d.id WHERE d.tip = ? ORDER BY u.id LIMIT ? OFFSET ?";
            try(PreparedStatement stmt=connection.prepareStatement(selectQuery))
            {
                stmt.setString(1,type.toString());
                stmt.setInt(2,limit);
                stmt.setInt(3,offset);
                ResultSet rs=stmt.executeQuery();
                while (rs.next())
                {
                    String username=rs.getString("username");
                    String email=rs.getString("email");
                    String password=rs.getString("password");
                    double viteza=rs.getDouble("viteza");
                    double rezistenta=rs.getDouble("rezistenta");
                    int id_card=rs.getInt("id_card");
                    if (type.equals(DuckType.SWIMMING)) ducks.add(new SwimmingDuck(username,email,password,type,viteza,rezistenta,id_card));
                    else ducks.add(new FlyingDuck(username,email,password,type,viteza,rezistenta,id_card));
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return null;
        }
        return ducks;
    }
    public int countDucks()
    {
        int count=0;
        try
        {
            String countQuery="SELECT COUNT(*) FROM ducks";
            try (PreparedStatement countStmt=connection.prepareStatement(countQuery))
            {
                ResultSet rs=countStmt.executeQuery();
                if (rs.next()) count=rs.getInt(1);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return -1;
        }
        return count;
    }
    public int countDucksByType(DuckType type)
    {
        int count=0;
        try
        {
            String countQuery="SELECT COUNT(*) FROM ducks WHERE tip = ?";
            try (PreparedStatement countStmt=connection.prepareStatement(countQuery))
            {
                countStmt.setString(1,type.toString());
                ResultSet rs=countStmt.executeQuery();
                if (rs.next()) count=rs.getInt(1);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return -1;
        }
        return count;
    }
    public User login(String username,String password)
    {
        try {
            String searchQuery = "SELECT u.id, u.username, u.email, u.password, " +
                    "p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                    "d.tip, d.viteza, d.rezistenta, d.id_card " +
                    "FROM users u " +
                    "LEFT JOIN persons p ON u.id = p.id " +
                    "LEFT JOIN ducks d ON u.id = d.id " +
                    "WHERE u.username = ?";

            try (PreparedStatement stmt = connection.prepareStatement(searchQuery)) {
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String uname = rs.getString("username");
                    String email = rs.getString("email");
                    String passwd = rs.getString("password");

                    if (!verifyPassword(password,passwd)) return null;
                    else
                    {
                        String nume = rs.getString("nume");
                        if (nume != null) {
                            String prenume = rs.getString("prenume");
                            String dataNasterii = rs.getString("data_nasterii");
                            String ocupatie = rs.getString("ocupatie");
                            int nivelEmpatie = rs.getInt("nivel_empatie");

                            return new Persoana(uname, email, passwd, nume, prenume,
                                    dataNasterii, ocupatie, nivelEmpatie);
                        }

                        DuckType tip = DuckType.valueOf(rs.getString("tip"));
                        if (tip.equals(DuckType.SWIMMING) || tip.equals(DuckType.FLYING))
                        {
                            double viteza = rs.getDouble("viteza");
                            double rezistenta = rs.getDouble("rezistenta");
                            int id_card = rs.getInt("id_card");

                            if (tip.equals(DuckType.SWIMMING))
                            {
                                return new SwimmingDuck(uname, email, passwd, tip,
                                        viteza, rezistenta, id_card);
                            }
                            else
                            {
                                return new FlyingDuck(uname, email, passwd, tip,
                                        viteza, rezistenta, id_card);
                            }
                        }
                    }
                }
                return null;
            }
        }
        catch (SQLException e) {
            System.err.println("Eroare la cautare: " + e.getMessage());
            return null;
        }
    }
    public void logout()
    {
        return;
    }
    public List<Object> get_inbox(User user)
    {
        List<Object> notifications=new ArrayList<>();
        try
        {
            int userId=-1;
            String selectQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,user.getUsername());
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next())
                {
                    userId=rs.getInt("id");
                }
            }
            String getQuery="SELECT sender_id,request,timestamp,status FROM requests WHERE receiver_id=? AND status='Pending'";
            try(PreparedStatement getStmt=connection.prepareStatement(getQuery))
            {
                getStmt.setInt(1,userId);
                ResultSet rs=getStmt.executeQuery();
                while (rs.next())
                {
                    int senderId=rs.getInt("sender_id");
                    User sender=null;
                    String senderName=null;
                    String content=rs.getString("request");
                    LocalDateTime timestamp=rs.getTimestamp("timestamp").toLocalDateTime();
                    String status=rs.getString("status");
                    String senderQuery="SELECT username FROM users WHERE id=?";
                    try(PreparedStatement senderStmt=connection.prepareStatement(senderQuery))
                    {
                        senderStmt.setInt(1,senderId);
                        ResultSet rs2=senderStmt.executeQuery();
                        if (rs2.next()) senderName=rs2.getString("username");
                    }
                    sender=search_user(senderName);
                    FriendRequest req=new FriendRequest(sender,user,content,timestamp);
                    req.setStatus(status);
                    notifications.add(req);
                }
            }
            selectQuery="SELECT event_id,content,timestamp,is_read FROM notifications WHERE receiver_id=? AND is_read='false'";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setInt(1,userId);
                ResultSet rs=selectStmt.executeQuery();
                while (rs.next())
                {
                    int eventId=rs.getInt("event_id");
                    String eventName="";
                    String content=rs.getString("content");
                    LocalDateTime timestamp=rs.getTimestamp("timestamp").toLocalDateTime();
                    String eventQuery="SELECT nume FROM events WHERE id=?";
                    try(PreparedStatement eventStmt=connection.prepareStatement(eventQuery))
                    {
                        eventStmt.setInt(1,eventId);
                        ResultSet rs2=eventStmt.executeQuery();
                        if (rs2.next()) eventName=rs2.getString("nume");
                    }
                    Notification notif=new Notification(eventName,user,content,timestamp);
                    notifications.add(notif);
                }
            }
            return notifications;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la accesare mesaje: " + e.getMessage());
            return null;
        }
    }
    public void change_requestStatus(String from, String to, String status)
    {
        try
        {
            int senderId=-1;
            int receiverId=-1;
            String selectQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,from);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) senderId=rs.getInt("id");
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,to);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) receiverId=rs.getInt("id");
            }
            String updateQuery="UPDATE requests SET status=? WHERE sender_id=? AND receiver_id=?";
            try(PreparedStatement updateStmt=connection.prepareStatement(updateQuery))
            {
                updateStmt.setString(1,status);
                updateStmt.setInt(2,senderId);
                updateStmt.setInt(3,receiverId);
                updateStmt.executeUpdate();
            }
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la schimbare status: " + e.getMessage());
        }
    }

    public void change_notificationStatus(String from, String to, Boolean status)
    {
        try
        {
            int eventId=-1;
            int receiverId=-1;
            String selectQuery="SELECT id FROM events WHERE nume=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,from);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) eventId=rs.getInt("id");
            }
            selectQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,to);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) receiverId=rs.getInt("id");
            }
            String updateQuery="UPDATE notifications SET is_read=? WHERE event_id=? AND receiver_id=?";
            try(PreparedStatement updateStmt=connection.prepareStatement(updateQuery))
            {
                updateStmt.setBoolean(1,status);
                updateStmt.setInt(2,eventId);
                updateStmt.setInt(3,receiverId);
                updateStmt.executeUpdate();
            }
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la schimbare status: " + e.getMessage());
        }
    }

    public void sendMessage(String sender, String receiver, String message)
    {
        try
        {
            int senderId=-1;
            int receiverId=-1;
            String selectQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,sender);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) senderId=rs.getInt("id");
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,receiver);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) receiverId=rs.getInt("id");
            }
            String insertQuery="INSERT INTO messages (sender_id,receiver_id,content) VALUES (?,?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1,senderId);
                insertStmt.setInt(2,receiverId);
                insertStmt.setString(3,message);
                insertStmt.executeUpdate();
            }
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la trimitere mesaj: " + e.getMessage());
        }
    }

    public void sendReply(String sender, String receiver, String message, int replyToMessageId)
    {
        try
        {
            int senderId = -1;
            int receiverId = -1;

            String selectQuery = "SELECT id FROM users WHERE username=?";
            try (PreparedStatement selectStmt = connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1, sender);
                ResultSet rs = selectStmt.executeQuery();
                if (rs.next()) senderId = rs.getInt("id");
            }
            try (PreparedStatement selectStmt = connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1, receiver);
                ResultSet rs = selectStmt.executeQuery();
                if (rs.next()) receiverId = rs.getInt("id");
            }

            String insertQuery = "INSERT INTO messages (sender_id, receiver_id, content, reply_to_id) VALUES (?, ?, ?, ?)";

            try (PreparedStatement insertStmt = connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1, senderId);
                insertStmt.setInt(2, receiverId);
                insertStmt.setString(3, message);
                insertStmt.setLong(4, replyToMessageId);
                insertStmt.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la trimitere reply: " + e.getMessage());
        }
    }

    public String receiveMessage(String sender, String receiver)
    {
        try
        {
            int senderId=-1;
            int receiverId=-1;
            String selectQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,sender);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) senderId=rs.getInt("id");
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,receiver);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) receiverId=rs.getInt("id");
            }
            selectQuery="Select content FROM messages WHERE sender_id=? AND receiver_id=? ORDER BY timestamp DESC LIMIT 1";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setInt(1,senderId);
                selectStmt.setInt(2,receiverId);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) return rs.getString("content");
                return null;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare mesaj: " + e.getMessage());
            return null;
        }
    }
    public List<Message> getConversation(String sender, String receiver)
    {
        try
        {
            int senderId=-1;
            int receiverId=-1;
            List<Message> messages=new ArrayList<>();
            String selectQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,sender);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) senderId=rs.getInt("id");
            }
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,receiver);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) receiverId=rs.getInt("id");
            }
            User senderUser=search_user(sender);
            User receiverUser=search_user(receiver);
            selectQuery =
                    "SELECT " +
                            "  m.id, m.sender_id, m.receiver_id, m.content, m.timestamp, m.reply_to_id, " +
                            "  r.id AS r_id, r.sender_id AS r_sender_id, r.receiver_id AS r_receiver_id, r.content AS r_content, r.timestamp AS r_timestamp " +
                            "FROM messages m " +
                            "LEFT JOIN messages r ON r.id = m.reply_to_id " +
                            "WHERE (m.sender_id=? AND m.receiver_id=?) OR (m.sender_id=? AND m.receiver_id=?) " +
                            "ORDER BY m.timestamp ASC, m.id ASC";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setInt(1,senderId);
                selectStmt.setInt(2,receiverId);
                selectStmt.setInt(3,receiverId);
                selectStmt.setInt(4,senderId);
                ResultSet rs=selectStmt.executeQuery();
                while (rs.next())
                {
                    int messageId = rs.getInt("id");
                    int rowSenderId = rs.getInt("sender_id");
                    String content = rs.getString("content");

                    Timestamp ts = rs.getTimestamp("timestamp");
                    LocalDateTime timestamp = (ts == null) ? null : ts.toLocalDateTime();

                    User fromUser = (rowSenderId == senderId) ? senderUser : receiverUser;
                    User toUser = (fromUser == senderUser) ? receiverUser : senderUser;

                    List<User> receivers = new ArrayList<>();
                    receivers.add(toUser);

                    Message message = new Message(messageId, fromUser, receivers, content, timestamp);

                    int replyId = rs.getInt("r_id");
                    if (!rs.wasNull())
                    {
                        int replySenderId = rs.getInt("r_sender_id");
                        String replyContent = rs.getString("r_content");

                        Timestamp rts = rs.getTimestamp("r_timestamp");
                        LocalDateTime replyTimestamp = (rts == null) ? null : rts.toLocalDateTime();

                        User replyFromUser = (replySenderId == senderId) ? senderUser : receiverUser;
                        User replyToUser = (replyFromUser == senderUser) ? receiverUser : senderUser;

                        List<User> replyReceivers = new ArrayList<>();
                        replyReceivers.add(replyToUser);

                        Message replyMessage = new Message(replyId, replyFromUser, replyReceivers, replyContent, replyTimestamp);
                        message.setReply(replyMessage);
                    }

                    messages.add(message);
                }
            }
            return messages;
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare mesaj: " + e.getMessage());
            return null;
        }
    }
}
