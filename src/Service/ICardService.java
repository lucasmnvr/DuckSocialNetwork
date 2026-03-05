package Service;

import Domain.Card;
import Domain.Duck;

import java.util.List;

public interface ICardService
{
    void service_add_card(String nume);
    void service_delete_card(String nume);
    void service_join_card(String nume_card,String username);
    void service_leave_card(String username);
    List<Double> service_get_performanta(String nume_card);
    List<Card> service_get_carduri();
    List<Duck> service_get_members(String nume_card);
}
