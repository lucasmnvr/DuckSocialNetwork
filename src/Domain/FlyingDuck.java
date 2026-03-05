package Domain;

public class FlyingDuck extends Duck implements Zburator
{
    public FlyingDuck(String username,String email,String password,DuckType tip,double viteza,double rezistenta,int id_card)
    {
        super(username,email,password,tip,viteza,rezistenta,id_card);
    }
    public void zboara()
    {
        System.out.println("FlyingDuck zboara");
    }
}
