package Domain;

import java.time.LocalDateTime;

public class FriendRequest
{
    private User from;
    private User to;
    private String message;
    private LocalDateTime data;
    private String status;
    public FriendRequest(User from, User to, String message, LocalDateTime data)
    {
        this.from=from;
        this.to=to;
        this.message=message;
        this.data=data;
        this.status="pending";
    }
    public String get_sender()
    {
        return from.getUsername();
    }
    public User get_receiver()
    {
        return to;
    }
    public String getContent()
    {
        return message;
    }
    public LocalDateTime getTimestamp()
    {
        return data;
    }
    public String getStatus()
    {
        return status;
    }
    public void setStatus(String status)
    {
        this.status=status;
    }
}
