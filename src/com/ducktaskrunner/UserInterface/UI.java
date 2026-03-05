package com.ducktaskrunner.UserInterface;

import Domain.*;
import Service.*;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class UI
{
    private ServiceUser serviceUser;
    private ServiceFriendship serviceFriendship;
    private ServiceCard serviceCard;
    private ServiceComunitati serviceComunitati;
    private ServiceEvent serviceEvent;
    public UI(Connection connection)
    {
        serviceUser=ServiceUser.getInstance(connection);
        serviceFriendship=ServiceFriendship.getInstance(connection);
        serviceCard=ServiceCard.getInstance(connection);
        serviceComunitati=ServiceComunitati.getInstance(serviceUser,serviceFriendship);
        serviceEvent=ServiceEvent.getInstance(connection);
    }
    public void add_user()
    {
        Map<String,Object> params=new HashMap<>();
        System.out.println("Tipul utilizatorului: ");
        Scanner sc=new Scanner(System.in);
        String type=sc.nextLine();
        if (type.equals("Persoana"))
        {
            System.out.println("username: ");
            String username=sc.nextLine();
            System.out.println("email: ");
            String email=sc.nextLine();
            System.out.println("password: ");
            String password=sc.nextLine();
            System.out.println("nume: ");
            String nume=sc.nextLine();
            System.out.println("prenume: ");
            String prenume=sc.nextLine();
            System.out.println("data nasterii: ");
            String dataNasterii=sc.nextLine();
            System.out.println("ocupatie: ");
            String ocupatie=sc.nextLine();
            System.out.println("nivel empatie: ");
            int nivelEmpatie=sc.nextInt();
            sc.nextLine();
            params.put("username",username);
            params.put("email",email);
            params.put("password",password);
            params.put("nume",nume);
            params.put("prenume",prenume);
            params.put("dataNasterii",dataNasterii);
            params.put("ocupatie",ocupatie);
            params.put("nivelEmpatie",nivelEmpatie);
            serviceUser.service_add_user(type,params);
        }
        else if (type.equals("Rata"))
        {
            System.out.println("username: ");
            String username=sc.nextLine();
            System.out.println("email: ");
            String email=sc.nextLine();
            System.out.println("password: ");
            String password=sc.nextLine();
            System.out.println("tip: ");
            DuckType tip=DuckType.valueOf(sc.nextLine());
            System.out.println("viteza: ");
            double viteza=sc.nextDouble();
            sc.nextLine();
            System.out.println("rezistenta: ");
            double rezistenta=sc.nextDouble();
            sc.nextLine();
            params.put("username",username);
            params.put("email",email);
            params.put("password",password);
            params.put("tip",tip);
            params.put("viteza",viteza);
            params.put("rezistenta",rezistenta);
            params.put("id_card",-1);
            serviceUser.service_add_user(type,params);
        }
        else
        {
            System.out.println("Tipul utilizatorului nu exista");
            return;
        }
    }
    public void delete_user()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("username: ");
        String username=sc.nextLine();
        serviceUser.service_delete_user(username);
    }
    public void search_user()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("username: ");
        String username=sc.nextLine();
        User user=serviceUser.service_search_user(username);
        if (user==null) System.out.println("Nu exista nici un utilizator cu acest username");
        else System.out.println(user.toString());
    }
    public void add_friendship(String username1)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("username: ");
        String username2=sc.nextLine();
        serviceFriendship.service_add_friendship(username1,username2);
    }
    public void delete_friendship(String username1)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("username2: ");
        String username2=sc.nextLine();
        serviceFriendship.service_delete_friendship(username1,username2);
    }
    public void add_card()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume: ");
        String name=sc.nextLine();
        serviceCard.service_add_card(name);
    }
    public void delete_card()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume: ");
        String name=sc.nextLine();
        serviceCard.service_delete_card(name);
    }
    public void join_card(String username)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume card: ");
        String nume=sc.nextLine();
        serviceCard.service_join_card(nume,username);
    }
    public void leave_card(String username)
    {
        serviceCard.service_leave_card(username);
    }
    public void get_performanta()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume card: ");
        String nume=sc.nextLine();
        List<Double> performanta=serviceCard.service_get_performanta(nume);
        if (performanta==null) System.out.println("Nu exista nici o comunitate cu acest id");
        else
        {
            System.out.println("Viteza medie: ");
            System.out.println(performanta.get(0));
            System.out.println("Rezistenta medie: ");
            System.out.println(performanta.get(1));
        }
    }
    public void nr_comunitati()
    {
        System.out.println("Numarul comunitatilor este: ");
        System.out.println(serviceComunitati.nr_comunitati());
    }
    public void sociabila()
    {
        List<String> comunitate=serviceComunitati.sociabila();
        if (comunitate==null) System.out.println("Nu exista nici o comunitate");
        else
        {
            for (String user : comunitate)
            {
                System.out.println(user);
            }
        }
    }
    public void add_event()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("Tipul evenimentului: ");
        String type=sc.nextLine();
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        serviceEvent.service_add_event(type,nume);
    }
    public void delete_event()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        serviceEvent.service_delete_event(nume);
    }
    public void subscribe_event(String username)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        serviceEvent.service_subscribe(nume,username);
    }
    public void unsubscribe_event(String username)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        serviceEvent.service_unsubscribe(nume,username);
    }
    public void notify_subscribers()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        System.out.println("mesaj: ");
        String message=sc.nextLine();
        serviceEvent.service_notify_subscribers(nume,message);
    }
    public void show_inbox(User user)
    {
        List<Object> mesaje=serviceUser.service_get_inbox(user);
        if (mesaje==null) System.out.println("Nu exista nici un mesaj");
        else
        {
            for (Object message : mesaje)
            {
                System.out.println(message.toString());
            }
        }
    }
    public void start_event()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("tipul evenimentului: ");
        String type=sc.nextLine();
        System.out.println("nume eveniment: ");
        String nume=sc.nextLine();
        Map<String,Object> params=new HashMap<>();
        if (type.equals("RaceEvent"))
        {
            System.out.println("M: ");
            int m=sc.nextInt();
            sc.nextLine();
            System.out.println("Balize: ");
            List<Integer> balize=new java.util.ArrayList<>();
            for (int i=0;i<m;i++)
            {
                int bal=sc.nextInt();
                sc.nextLine();
                balize.add(bal);
            }
            params.put("M",m);
            params.put("Balize",balize);
        }
        serviceEvent.service_start_event(nume,params);
    }
    public void afiseaza_useri()
    {
        List<User> users=serviceUser.service_get_users();
        if (users==null) System.out.println("Nu exista nici un utilizator");
        else
        {
            for (User user : users)
            {
                System.out.println(user.toString());
            }
        }
    }
    public void afiseaza_prietenii()
    {
        List<Friendship> friendships=serviceFriendship.service_get_friendships();
        if (friendships==null) System.out.println("Nu exista prietenii");
        else
        {
            for (Friendship friendship : friendships)
            {
                String user1=friendship.getUser1();
                String user2=friendship.getUser2();
                System.out.println(user1+" "+user2);
            }
        }
    }
    public void afiseaza_carduri()
    {
        List<Card> cards=serviceCard.service_get_carduri();
        if (cards==null) System.out.println("Nu exista nici un card");
        else
        {
            for (Card card : cards)
            {
                System.out.println(card.toString());
                List<Duck> members= serviceCard.service_get_members(card.getNume());
                for (Duck duck : members)
                {
                    System.out.println(duck.toString());
                }
            }
        }
    }
    public void afiseaza_evenimente()
    {
        List<Event> events=serviceEvent.service_get_events();
        if (events==null) System.out.println("Nu exista nici un eveniment");
        else
        {
            for (Event event : events)
            {
                System.out.println(event.toString());
            }
        }
    }
    public void GUI()
    {
        com.ducktaskrunner.UserInterface.MainApp.setService(serviceUser,serviceFriendship,serviceComunitati,serviceEvent);
        new Thread(()->{
            try
            {
                javafx.application.Application.launch(com.ducktaskrunner.UserInterface.MainApp.class);
            }
            catch(IllegalStateException e)
            {
                System.out.println("Eroare");
            }
        }).start();
    }
    public void login()
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("username: ");
        String username=sc.nextLine();
        System.out.println("password: ");
        String password=sc.nextLine();
        User user=serviceUser.service_login(username,password);
        if (user!=null)
        {
            System.out.println("Login succesful");
            interfata(user);
        }
        else
        {
            System.out.println("Wrong username or password");
        }
    }
    private void shutdownApp()
    {
        try
        {
            javafx.application.Platform.exit();
        }
        catch(IllegalStateException ignore)
        {
            ///
        }
        System.exit(0);
    }
    public void interfata(User user)
    {
        Scanner sc=new Scanner(System.in);
        System.out.println("Bine ai venit "+user.getUsername()+"\n");
        while(true)
        {
            if (user instanceof Persoana)
            {
                System.out.println("1. Adauga un prieten\n2. Sterge un prieten\n3. Cauta utilizatori\n4. Numarul comunitatilor\n5. Cea mai sociabila comunitate\n6. Adauga eveniment\n7. Sterge eveniment\n8. Notifica abonati\n9. Subscribe eveniment\n10. Unsubscribe eveniment\n11. Start eveniment\n12. Vizualizeaza inbox\n13. Logout");
                int n;
                n=sc.nextInt();
                if (n==1) add_friendship(user.getUsername());
                if (n==2) delete_friendship(user.getUsername());
                if (n==3) search_user();
                if (n==4) nr_comunitati();
                if (n==5) sociabila();
                if (n==6) add_event();
                if (n==7) delete_event();
                if (n==8) notify_subscribers();
                if (n==9) subscribe_event(user.getUsername());
                if (n==10) unsubscribe_event(user.getUsername());
                if (n==11) start_event();
                if (n==12) show_inbox(user);
                if (n==13)
                {
                    serviceUser.service_logout();
                    break;
                }
            }
            if (user instanceof Duck)
            {
                System.out.println("1. Adauga un prieten\n2. Sterge un prieten\n3. Cauta utilizatori\n4. Numarul comunitatilor\n5. Cea mai sociabila comunitate\n6. Alatura-te unui card\n7. Paraseste un card\n8. Performanta card\n9. Afiseaza carduri\n10. Subsribe eveniment\n11. Unsubscribe eveniment\n12. Vizualizeaza inbox\n13. Logout");
                int n;
                n=sc.nextInt();
                if (n==1) add_friendship(user.getUsername());
                if (n==2) delete_friendship(user.getUsername());
                if (n==3) search_user();
                if (n==4) nr_comunitati();
                if (n==5) sociabila();
                if (n==6) join_card(user.getUsername());
                if (n==7) leave_card(user.getUsername());
                if (n==8) get_performanta();
                if (n==9) afiseaza_carduri();
                if (n==10) subscribe_event(user.getUsername());
                if (n==11) unsubscribe_event(user.getUsername());
                if (n==12) show_inbox(user);
                if (n==13)
                {
                    serviceUser.service_logout();
                    break;
                }
            }
        }
    }
    public void run()
    {
        Scanner sc=new Scanner(System.in);
        while(true)
        {
            System.out.println("Alegeti una dintre urmatoarele optiuni:\n");
            System.out.println("1. Adauga un nou utilizator\n2. Sterge un utilizator\n3. Adauga un card\n4. Sterge un card\n5. Login\n6. Afiseaza utilizatori\n7. Afiseaza prietenii\n8. Afiseaza carduri\n9. Afiseaza evenimente\n10. Afiseaza GUI\n11. Iesire");
            int n;
            n=sc.nextInt();
            if (n==1) add_user();
            if (n==2) delete_user();
            if (n==3) add_card();
            if (n==4) delete_card();
            if (n==5) login();
            if (n==6) afiseaza_useri();
            if (n==7) afiseaza_prietenii();
            if (n==8) afiseaza_carduri();
            if (n==9) afiseaza_evenimente();
            if (n==10) GUI();
            if (n==11) shutdownApp();
        }
    }
}
