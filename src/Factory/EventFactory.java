package Factory;

import Domain.Event;
import Domain.RaceEvent;

import java.sql.Connection;

public class EventFactory
{
    public Event createEvent(String type, String nume, Connection connection)
    {
        if (type.equals("Event"))
        {
            return new Event(nume,connection);
        }
        else if (type.equals("RaceEvent"))
        {
            return new RaceEvent(nume,connection);
        }
        return null;
    }
}
