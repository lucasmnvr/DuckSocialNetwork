package Domain;

import java.time.LocalDateTime;

public class Notification
{
    private String from;
    private User to;
    private String message;
    private LocalDateTime data;
    private boolean seen;
    public Notification(String from,User to,String message,LocalDateTime data)
    {
        this.from=from;
        this.to=to;
        this.message=message;
        this.data=data;
        this.seen=false;
    }
    public String getFrom()
    {
        return from;
    }
    public User getTo()
    {
        return to;
    }
    public String getMessage()
    {
        return message;
    }
    public LocalDateTime getData()
    {
        return data;
    }
    public boolean isSeen()
    {
        return seen;
    }
    public void setSeen(boolean seen)
    {
        this.seen=seen;
    }
}
