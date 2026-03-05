package Domain;

public class SwimmingDuck extends Duck implements Inotator
{
    public SwimmingDuck(String username,String email,String password,DuckType tip,double viteza,double rezistenta,int id_card)
    {
        super(username,email,password,tip,viteza,rezistenta,id_card);
    }
    public void inotata()
    {
        System.out.println("SwimmingDuck inotata");
    }
}
