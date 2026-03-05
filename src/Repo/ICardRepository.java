package Repo;

import Domain.Card;
import Domain.Duck;

import java.util.List;

public interface ICardRepository
{
    boolean add_card(String nume);
    boolean delete_card(String nume);
    boolean join_card(String nume_card,String username);
    boolean leave_card(String username);
    List<Double> get_performanta(String nume_card);
    List<Card> get_carduri();
    List<Duck> get_members(String nume_card);
}
