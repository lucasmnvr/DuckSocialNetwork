package Domain;

import Repo.IEventRepository;
import Repo.RepoEvent;

import java.sql.Connection;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Event
{
    protected String nume;
    protected IEventRepository repoEvent;
    protected Connection connection;
    public Event(String nume, Connection connection)
    {
        this.nume=nume;
        this.repoEvent=RepoEvent.getInstance(connection);
        this.connection=connection;
    }
    public String getNume()
    {
        return nume;
    }
    public void start_event(Map<String,Object> params)
    {
        repoEvent.notify_subscribers(this.nume,"Evenimentul "+this.nume+" a inceput!");
    }
    @Override
    public String toString()
    {
        return nume;
    }
}
