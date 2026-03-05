package Service;

import Domain.Card;
import Domain.Duck;
import Repo.ICardRepository;
import Repo.RepoCard;

import java.sql.Connection;
import java.util.List;

public class ServiceCard implements ICardService
{
    private static ServiceCard instance;
    private ICardRepository repoCard;
    private Connection connection;
    private ServiceCard(Connection connection)
    {
        this.connection=connection;
        repoCard=RepoCard.getInstance(this.connection);
    }
    public static synchronized ServiceCard getInstance(Connection connection)
    {
        if (instance==null) instance=new ServiceCard(connection);
        return instance;
    }
    public void service_add_card(String nume)
    {
        if (!repoCard.add_card(nume)) System.out.println("Nume card existent");
    }
    public void service_delete_card(String nume)
    {
        if (!repoCard.delete_card(nume)) System.out.println("Nume card inexistent");
    }
    public void service_join_card(String nume_card,String username)
    {
        if(!repoCard.join_card(nume_card,username)) System.out.println("Nume card inexistent");
    }
    public void service_leave_card(String username)
    {
        if (!repoCard.leave_card(username)) System.out.println("Nume utilizator inexistent");
    }
    public List<Double> service_get_performanta(String nume_card)
    {
        return repoCard.get_performanta(nume_card);
    }
    public List<Card> service_get_carduri()
    {
        return repoCard.get_carduri();
    }
    public List<Duck> service_get_members(String nume_card)
    {
        return repoCard.get_members(nume_card);
    }
}
