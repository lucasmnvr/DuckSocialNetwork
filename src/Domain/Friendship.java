package Domain;

public class Friendship
{
    String username1;
    String username2;
    public Friendship(String username1,String username2)
    {
        this.username1=username1;
        this.username2=username2;
    }
    public String getUser1()
    {
        return username1;
    }
    public String getUser2()
    {
        return username2;
    }
}
