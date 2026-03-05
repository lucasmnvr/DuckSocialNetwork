package Service;

import Domain.Friendship;
import Domain.User;

import java.util.ArrayList;
import java.util.List;

public class ServiceComunitati
{
    private static ServiceComunitati instance;
    private ServiceUser serviceUser;
    private ServiceFriendship serviceFriendship;
    private ServiceComunitati(ServiceUser serviceUser, ServiceFriendship serviceFriendship)
    {
        this.serviceUser=serviceUser;
        this.serviceFriendship=serviceFriendship;
    }
    public static synchronized ServiceComunitati getInstance(ServiceUser serviceUser, ServiceFriendship serviceFriendship)
    {
        if (instance==null) instance=new ServiceComunitati(serviceUser,serviceFriendship);
        return instance;
    }
    public int nr_comunitati()
    {
        List<User> users=serviceUser.service_get_users();
        if (users.isEmpty()) return 0;
        List<String> vizitati=new ArrayList<>();
        int nr=0;
        for (User user : users)
        {
            if (!vizitati.contains(user.getUsername()))
            {
                nr++;
                dfs(user.getUsername(),vizitati,null);
            }
        }
        return nr;
    }
    private void dfs(String user, List<String> vizitati, List<String> componentaCurenta)
    {
        vizitati.add(user);
        if (componentaCurenta!=null) componentaCurenta.add(user);

        List<Friendship> friendships=serviceFriendship.service_get_friendships();
        for (Friendship f : friendships)
        {
            String prieten=null;
            if (f.getUser1() != null && f.getUser2() != null)
            {
                if (f.getUser1().equals(user)) prieten=f.getUser2();
                else if (f.getUser2().equals(user)) prieten=f.getUser1();
            }
            if (prieten!=null && !vizitati.contains(prieten))
            {
                dfs(prieten,vizitati,componentaCurenta);
            }
        }
    }
    public List<String> sociabila()
    {
        List<User> users=serviceUser.service_get_users();
        if (users.isEmpty()) return null;
        List<String> vizitati = new ArrayList<>();
        List<List<String>> componente = new ArrayList<>();
        for (User user : users)
        {
            if (!vizitati.contains(user.getUsername()))
            {
                List<String> componentaCurenta = new ArrayList<>();
                dfs(user.getUsername(), vizitati, componentaCurenta);
                componente.add(componentaCurenta);
            }
        }
        List<String> componentaOptima = new ArrayList<>();
        int diametruMaxim = 0;
        for (List<String> componenta : componente)
        {
            int diametru = calculeazaDiametru(componenta);
            if (diametru > diametruMaxim)
            {
                diametruMaxim = diametru;
                componentaOptima = componenta;
            }
        }
        return componentaOptima;
    }
    private int calculeazaDiametru(List<String> componenta)
    {
        if (componenta.isEmpty()) return 0;
        int diametruMaxim = 0;
        for (String start : componenta)
        {
            int distantaMaxima = bfs(start, componenta);
            if (distantaMaxima > diametruMaxim)
            {
                diametruMaxim = distantaMaxima;
            }
        }
        return diametruMaxim;
    }
    private int bfs(String start, List<String> componenta)
    {
        List<String> vizitati = new ArrayList<>();
        List<String> coada = new ArrayList<>();
        List<Integer> distante = new ArrayList<>();
        coada.add(start);
        vizitati.add(start);
        distante.add(0);
        int distantaMaxima = 0;
        List<Friendship> friendships=serviceFriendship.service_get_friendships();
        while (!coada.isEmpty())
        {
            String current = coada.remove(0);
            int distantaCurenta = distante.remove(0);
            if (distantaCurenta > distantaMaxima)
            {
                distantaMaxima = distantaCurenta;
            }
            for (Friendship friendship : friendships)
            {
                String vecin = null;

                if (friendship.getUser1().equals(current))
                {
                    vecin = friendship.getUser2();
                }
                else if (friendship.getUser2().equals(current))
                {
                    vecin = friendship.getUser1();
                }

                if (vecin != null && componenta.contains(vecin) && !vizitati.contains(vecin))
                {
                    vizitati.add(vecin);
                    coada.add(vecin);
                    distante.add(distantaCurenta + 1);
                }
            }
        }
        return distantaMaxima;
    }
}
