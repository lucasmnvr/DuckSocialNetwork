package Repo;

import Domain.Event;
import Domain.RaceEvent;
import Domain.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class RepoEvent implements IEventRepository
{
    private static RepoEvent instance;
    private Connection connection;
    private RepoEvent(Connection connection)
    {
        this.connection=connection;
    }
    public static RepoEvent getInstance(Connection connection)
    {
        if (instance==null) instance=new RepoEvent(connection);
        return instance;
    }
    public void add_event(Event event)
    {
        try
        {
            String typeEvent;
            if (event instanceof RaceEvent) typeEvent="RaceEvent";
            else typeEvent="Event";
            String insertQuery="INSERT INTO events (nume,tip) VALUES (?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setString(1,event.getNume());
                insertStmt.setString(2,typeEvent);
                insertStmt.executeUpdate();
            }
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la adaugarea evenimentului: " + e.getMessage());
        }
    }
    public void delete_event(String nume)
    {
        String deleteQuery="DELETE FROM events WHERE nume=?";
        try(PreparedStatement deleteStmt=connection.prepareStatement(deleteQuery))
        {
            deleteStmt.setString(1,nume);
            deleteStmt.executeUpdate();
        }
        catch(SQLException e)
        {
            System.err.println("Eroare la stergerea evenimentului: " + e.getMessage());
        }
    }
    public List<Event> get_events()
    {
        try
        {
            List<Event> events=new ArrayList<>();
            String selectQuery="SELECT nume,tip FROM events";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                ResultSet rs=selectStmt.executeQuery();
                while (rs.next())
                {
                    String nume=rs.getString("nume");
                    String tip=rs.getString("tip");
                    if (tip.equals("RaceEvent")) events.add(new RaceEvent(nume,connection));
                    else events.add(new Event(nume,connection));
                }
                return events;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la preluarea evenimentelor: " + e.getMessage());
            return null;
        }
    }
    public void subscribe(String nume, String username)
    {
        try
        {
            int eventId=-1;
            int userId=-1;
            String getEventQuery="SELECT id FROM events WHERE nume=?";
            try(PreparedStatement getStmt=connection.prepareStatement(getEventQuery))
            {
                getStmt.setString(1,nume);
                ResultSet rs=getStmt.executeQuery();
                if (rs.next())
                {
                    eventId=rs.getInt("id");
                }
            }
            String getUserQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement getStmt=connection.prepareStatement(getUserQuery))
            {
                getStmt.setString(1,username);
                ResultSet rs=getStmt.executeQuery();
                if (rs.next())
                {
                    userId=rs.getInt("id");
                }
            }
            String insertQuery="INSERT INTO subscribers(event_id,user_id) VALUES(?,?)";
            try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1,eventId);
                insertStmt.setInt(2,userId);
                insertStmt.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la abonarea utilizatorului: " + e.getMessage());
        }
    }
    public void unsubscribe(String nume, String username)
    {
        try
        {
            int eventId=-1;
            int userId=-1;
            String getEventQuery="SELECT id FROM events WHERE nume=?";
            try(PreparedStatement getStmt=connection.prepareStatement(getEventQuery))
            {
                getStmt.setString(1,nume);
                ResultSet rs=getStmt.executeQuery();
                if (rs.next())
                {
                    eventId=rs.getInt("id");
                }
            }
            String getUserQuery="SELECT id FROM users WHERE username=?";
            try(PreparedStatement getStmt=connection.prepareStatement(getUserQuery))
            {
                getStmt.setString(1,username);
                ResultSet rs=getStmt.executeQuery();
                if (rs.next())
                {
                    userId=rs.getInt("id");
                }
            }
            String deleteQuery="DELETE FROM subscribers WHERE event_id=? AND user_id=?";
            try(PreparedStatement deleteStmt=connection.prepareStatement(deleteQuery))
            {
                deleteStmt.setInt(1,eventId);
                deleteStmt.setInt(2,userId);
                deleteStmt.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la dezabonarea utilizatorului: " + e.getMessage());
        }
    }
    public void notify_subscribers(String nume, String message)
    {
        try
        {
            int eventId=-1;
            String selectQuery="SELECT id FROM events WHERE nume=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,nume);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) eventId=rs.getInt("id");
            }
            String getQuery="SELECT user_id FROM subscribers WHERE event_id=?";
            String insertQuery="INSERT INTO notifications(receiver_id,event_id,content) VALUES(?,?,?)";
            try(PreparedStatement getStmt=connection.prepareStatement(getQuery))
            {
                getStmt.setInt(1,eventId);
                ResultSet rs=getStmt.executeQuery();
                while (rs.next())
                {
                    int receiverId=rs.getInt("user_id");
                    try(PreparedStatement insertStmt=connection.prepareStatement(insertQuery))
                    {
                        insertStmt.setInt(1,receiverId);
                        insertStmt.setInt(2,eventId);
                        insertStmt.setString(3,message);
                        insertStmt.executeUpdate();
                    }
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la notificarea abonatilor: " + e.getMessage());
        }
    }
    public void start_event(String nume,Map<String,Object> params)
    {
        try
        {
            Map<String,Object> mutableParams=new HashMap<>();
            if (params!=null) mutableParams.putAll(params);
            String typeEvent="";
            String selectQuery="SELECT tip FROM events WHERE nume=?";
            try(PreparedStatement selectStmt=connection.prepareStatement(selectQuery))
            {
                selectStmt.setString(1,nume);
                ResultSet rs=selectStmt.executeQuery();
                if (rs.next()) typeEvent=rs.getString("tip");
            }
            if (typeEvent.equals("Event"))
            {
                Event event=new Event(nume,connection);
                event.start_event(params);
            }
            else if (typeEvent.equals("RaceEvent"))
            {
                RaceEvent raceEvent=new RaceEvent(nume,connection);
                int m=3;
                List<Integer> balize=new java.util.ArrayList<>();
                balize.add(5);
                balize.add(7);
                balize.add(10);
                mutableParams.put("M",m);
                mutableParams.put("Balize",balize);
                raceEvent.start_event(mutableParams);
            }
            else
            {
                System.out.println("Tipul evenimentului nu este valid!");
                return;
            }
        }
        catch (SQLException e)
        {
            System.err.println("Eroare la pornirea evenimentului: " + e.getMessage());
        }
    }
}
