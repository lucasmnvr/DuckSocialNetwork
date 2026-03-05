package Service;

import Domain.Event;
import Domain.User;
import Factory.EventFactory;
import Repo.IEventRepository;
import Repo.RepoEvent;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

public class ServiceEvent implements IEventService
{
    private static ServiceEvent instance;
    private IEventRepository repoEvent;
    private EventFactory factory;
    private Connection connection;
    private ServiceEvent(Connection connection)
    {
        this.connection=connection;
        repoEvent= RepoEvent.getInstance(this.connection);
        factory=new EventFactory();
    }
    public static synchronized ServiceEvent getInstance(Connection connection)
    {
        if (instance==null) instance=new ServiceEvent(connection);
        return instance;
    }
    public void service_add_event(String type,String nume)
    {
        Event event=factory.createEvent(type,nume,connection);
        repoEvent.add_event(event);
    }
    public void service_delete_event(String nume)
    {
        repoEvent.delete_event(nume);
    }
    public List<Event> service_get_events()
    {
        return repoEvent.get_events();
    }
    public void service_subscribe(String nume, String username)
    {
        repoEvent.subscribe(nume,username);
    }
    public void service_unsubscribe(String nume, String username)
    {
        repoEvent.unsubscribe(nume,username);
    }
    public void service_notify_subscribers(String nume, String message)
    {
        repoEvent.notify_subscribers(nume,message);
    }
    public void service_start_event(String nume, Map<String,Object> params)
    {
        repoEvent.start_event(nume,params);
    }
}
