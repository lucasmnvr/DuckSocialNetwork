package Domain;

import java.time.LocalDateTime;
import java.util.List;

public class Message
{
    private int id;
    private User from;
    private List<User> to;
    private String message;
    private LocalDateTime data;
    private Message reply;
    public Message(int id,User from,List<User> to,String message,LocalDateTime data)
    {
        this.id=id;
        this.from=from;
        this.to=to;
        this.message=message;
        this.data=data;
        this.reply=null;
    }
    public Message(int id,User from,List<User> to,String message,LocalDateTime data,Message reply)
    {
        this.id=id;
        this.from=from;
        this.to=to;
        this.message=message;
        this.data=data;
        this.reply=reply;
    }
    public int getId()
    {
        return id;
    }
    public String get_sender()
    {
        return from.getUsername();
    }
    public List<User> get_receiver()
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
    public Message getReply()
    {
        return reply;
    }
    public void setReply(Message reply)
    {
        this.reply=reply;
    }
    @Override
    public String toString()
    {
        return "Message [sender=" + from + ", receiver=" + to + ", content=" + message + ", timestamp=" + data + "]";
    }
}
