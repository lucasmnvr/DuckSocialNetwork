package Repo;

import Domain.Event;
import Domain.User;

import java.util.List;
import java.util.Map;

public interface IEventRepository
{
    void add_event(Event event);
    void delete_event(String nume);
    List<Event> get_events();
    void subscribe(String nume, String username);
    void unsubscribe(String nume, String username);
    void notify_subscribers(String nume, String message);
    void start_event(String nume, Map<String,Object> params);
}
