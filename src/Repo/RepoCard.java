package Repo;

import Domain.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class RepoCard implements ICardRepository
{
    private static RepoCard instance;
    private Connection connection;
    private RepoCard(Connection connection)
    {
        this.connection=connection;
    }
    public static synchronized RepoCard getInstance(Connection connection)
    {
        if (instance==null) instance=new RepoCard(connection);
        return instance;
    }
    public boolean add_card(String nume)
    {
        try
        {
            String checkQuery="SELECT id FROM cards WHERE nume = ?";
            try(PreparedStatement checkStmt=connection.prepareStatement(checkQuery))
            {
                checkStmt.setString(1,nume);
                ResultSet rs=checkStmt.executeQuery();
                if (rs.next())
                {
                    return false;
                }
            }
            String insertQuery="INSERT INTO cards (nume) VALUES (?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setString(1,nume);
                insertStmt.executeUpdate();
            }
            return true;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la adaugare card: " + e.getMessage());
            return false;
        }
    }
    public boolean delete_card(String nume)
    {
        try
        {
            long card_id;
            String getidQuery="SELECT id FROM cards WHERE nume = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getidQuery))
            {
                getidStmt.setString(1,nume);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    card_id=rs.getLong("id");
                }
                else return false;
            }
            String updateDucksQuery="UPDATE ducks SET id_card = -1 WHERE id_card = ? ";
            try(PreparedStatement updateStmt=connection.prepareStatement(updateDucksQuery))
            {
                updateStmt.setLong(1,card_id);
                updateStmt.executeUpdate();
            }
            String deleteQuery="DELETE FROM cards WHERE id = ?";
            try(PreparedStatement deleteStmt=connection.prepareStatement(deleteQuery))
            {
                deleteStmt.setLong(1,card_id);
                deleteStmt.executeUpdate();
            }
            return true;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la eliminare card: " + e.getMessage());
            return false;
        }
    }
    public boolean join_card(String nume_card,String username)
    {
        try
        {
            long card_id;
            long duck_id;
            String getcardQuery="SELECT id FROM cards WHERE nume = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getcardQuery))
            {
                getidStmt.setString(1,nume_card);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    card_id=rs.getLong("id");
                }
                else return false;
            }
            String getduckQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getduckQuery))
            {
                getidStmt.setString(1,username);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    duck_id=rs.getLong("id");
                }
                else return false;
            }
            String updateDucksQuery="UPDATE ducks SET id_card = ? WHERE id = ? ";
            try(PreparedStatement updateStmt=connection.prepareStatement(updateDucksQuery))
            {
                updateStmt.setLong(1,card_id);
                updateStmt.setLong(2,duck_id);
                updateStmt.executeUpdate();
            }
            String insertQuery="INSERT INTO cardmembers (card_id,duck_id) VALUES (?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setLong(1,card_id);
                insertStmt.setLong(2,duck_id);
                insertStmt.executeUpdate();
            }
            return true;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la adaugare membru: " + e.getMessage());
            return false;
        }
    }
    public boolean leave_card(String username)
    {
        try
        {
            long duck_id;
            String getduckQuery="SELECT id FROM users WHERE username = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getduckQuery))
            {
                getidStmt.setString(1,username);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    duck_id=rs.getLong("id");
                }
                else return false;
            }
            String updateDucksQuery="UPDATE ducks SET id_card = -1 WHERE id = ? ";
            try(PreparedStatement updateStmt=connection.prepareStatement(updateDucksQuery))
            {
                updateStmt.setLong(1,duck_id);
                updateStmt.executeUpdate();
            }
            String deleteQuery="DELETE FROM cardmembers WHERE duck_id = ?";
            try(PreparedStatement deleteStmt=connection.prepareStatement(deleteQuery))
            {
                deleteStmt.setLong(1,duck_id);
                deleteStmt.executeUpdate();
            }
            return true;
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la eliminare membru: " + e.getMessage());
            return false;
        }
    }
    public List<Double> get_performanta(String nume_card)
    {
        try
        {
            long card_id;
            double viteza=0;
            double rezistenta=0;
            int cont=0;
            String getcardQuery="SELECT id FROM cards WHERE nume = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getcardQuery))
            {
                getidStmt.setString(1,nume_card);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    card_id=rs.getLong("id");
                }
                else return null;
            }
            String getperformanteQuery="SELECT viteza,rezistenta FROM ducks WHERE id_card = ?";
            try(PreparedStatement getperformanteStmt=connection.prepareStatement(getperformanteQuery))
            {
                getperformanteStmt.setLong(1,card_id);
                ResultSet rs=getperformanteStmt.executeQuery();
                while (rs.next())
                {
                    viteza+=rs.getDouble("viteza");
                    rezistenta+=rs.getDouble("rezistenta");
                    cont++;
                }
            }
            List<Double> performante=new java.util.ArrayList<>();
            performante.add(viteza/cont);
            performante.add(rezistenta/cont);
            return performante;
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la cautare: " + e.getMessage());
            return null;
        }
    }
    public List<Card> get_carduri()
    {
        try
        {
            List<Card> carduri=new java.util.ArrayList<>();
            String selectQuery="SELECT nume FROM cards";
            try(PreparedStatement getcarduriStmt=connection.prepareStatement(selectQuery))
            {
                ResultSet rs=getcarduriStmt.executeQuery();
                while (rs.next())
                {
                    carduri.add(new Card(rs.getString("nume")));
                }
            }
            return carduri;
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la accesare: " + e.getMessage());
            return null;
        }
    }
    public List<Duck> get_members(String nume_card)
    {
        try
        {
            long id_card;
            String getcardQuery="SELECT id FROM cards WHERE nume = ?";
            try(PreparedStatement getidStmt=connection.prepareStatement(getcardQuery))
            {
                getidStmt.setString(1,nume_card);
                ResultSet rs=getidStmt.executeQuery();
                if (rs.next())
                {
                    id_card=rs.getLong("id");
                }
                else return null;
            }
            List<Duck> members=new java.util.ArrayList<>();
            String selectQuery="SELECT u.username,u.email,u.password,d.tip,d.viteza,d.rezistenta,d.id_card FROM users u LEFT JOIN ducks d ON u.id = d.id WHERE d.id_card = ?";
            try(PreparedStatement getmembersStmt=connection.prepareStatement(selectQuery))
            {
                getmembersStmt.setLong(1,id_card);
                ResultSet rs=getmembersStmt.executeQuery();
                while (rs.next())
                {
                    String uname = rs.getString("username");
                    String email = rs.getString("email");
                    String passwd = rs.getString("password");
                    DuckType tip = DuckType.valueOf(rs.getString("tip"));
                    double viteza = rs.getDouble("viteza");
                    double rezistenta = rs.getDouble("rezistenta");
                    int idc=rs.getInt("id_card");
                    if (tip.equals(DuckType.SWIMMING)) members.add(new SwimmingDuck(uname, email, passwd, tip, viteza, rezistenta, idc));
                    else members.add(new FlyingDuck(uname, email, passwd, tip, viteza, rezistenta, idc));
                }
            }
            return members;
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la cautare: " + e.getMessage());
            return null;
        }
    }
}
