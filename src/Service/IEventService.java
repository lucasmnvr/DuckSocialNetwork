package Service;

import Domain.Event;
import Domain.User;

import java.util.List;
import java.util.Map;

public interface IEventService
{
    void service_add_event(String type,String nume);
    void service_delete_event(String nume);
    List<Event> service_get_events();
    void service_subscribe(String nume, String username);
    void service_unsubscribe(String nume, String username);
    void service_notify_subscribers(String nume, String message);
    void service_start_event(String nume, Map<String,Object> params);
}
