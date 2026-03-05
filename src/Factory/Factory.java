package Factory;

import Domain.Event;
import Domain.User;

import java.util.Map;

public interface Factory
{
    public User createUser(String type, Map<String,Object> params);
    public Event createEvent(String type, int id, String nume);
}
