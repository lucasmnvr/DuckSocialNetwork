package Domain;

import java.util.List;

public class Card
{
    private String nume;
    public Card(String nume)
    {
        this.nume=nume;
    }
    public String getNume()
    {
        return nume;
    }
    @Override
    public String toString()
    {
        return "Card [nume=" + nume + "]";
    }
}
