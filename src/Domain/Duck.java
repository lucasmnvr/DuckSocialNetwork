package Domain;

public abstract class Duck extends User
{
    private DuckType tip;
    private double viteza;
    private double rezistenta;
    private int id_card;
    public Duck(String username,String email,String password,DuckType tip,double viteza,double rezistenta,int id_card)
    {
        super(username,email,password);
        this.tip=tip;
        this.viteza=viteza;
        this.rezistenta=rezistenta;
        this.id_card=id_card;
    }
    public DuckType getTip()
    {
        return tip;
    }
    public double getViteza()
    {
        return viteza;
    }
    public double getRezistenta()
    {
        return rezistenta;
    }
    public int getIdCard()
    {
        return id_card;
    }
    public void setIdCard(int val) { id_card=val; }
    @Override
    public String toString()
    {
        return "Duck [username=" + this.getUsername() + ", email=" + this.getEmail() + ", tip=" + tip + ", viteza=" + viteza + ", rezistenta=" + rezistenta + ", id_card=" + id_card + "]";
    }
}
