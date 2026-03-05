package Domain;

import Repo.IEventRepository;
import Repo.IUserRepository;
import Repo.RepoEvent;

import java.sql.Connection;
import java.util.*;

public class RaceEvent extends Event
{
    IUserRepository repoUser;
    public RaceEvent(String nume, Connection connection)
    {
        super(nume,connection);
        this.repoUser=Repo.RepoUser.getInstance(connection);
        this.connection=connection;
    }
    public void start_event(Map<String,Object> params)
    {
        repoEvent.notify_subscribers(this.nume,"Cursa de rate a inceput!");
        int m=(int) params.get("M");
        List<Integer> balize=(List<Integer>) params.get("Balize");
        List<SwimmingDuck> rate=new java.util.ArrayList<>();
        List<User> users=repoUser.get_users();
        for (User user : users)
        {
            if (user instanceof SwimmingDuck) rate.add((SwimmingDuck) user);
        }
        rate.sort(Comparator.comparingDouble(SwimmingDuck::getRezistenta));
        List<Integer> sortedBalize=new java.util.ArrayList<>(balize);
        sortedBalize.sort(Integer::compareTo);
        Map<String,Object> optimalConfig=findOptimalConfiguration(rate,balize);
        if (optimalConfig==null)
        {
            repoEvent.notify_subscribers(this.nume,"Cursa finalizata fara rezultat!");
            return;
        }
        displayResults(optimalConfig);
        double totalTime=(double) optimalConfig.get("totalTime");
        repoEvent.notify_subscribers(this.nume,String.format("Cursă finalizată! Timp total: %.3f secunde", totalTime));
    }
    private Map<String,Object> findOptimalConfiguration(List<SwimmingDuck> ducks, List<Integer> balize)
    {
        List<Map<String,Object>> allConfigurations=new ArrayList<>();
        List<Integer> currentAssignment=new ArrayList<>();
        boolean[] usedDucks=new boolean[ducks.size()];
        backtrack(ducks,balize,currentAssignment,usedDucks,allConfigurations);
        if (allConfigurations.isEmpty()) return null;
        Map<String,Object> optimal=allConfigurations.get(0);
        for (Map<String,Object> config : allConfigurations)
        {
            if ((double) config.get("totalTime")<=(double) optimal.get("totalTime")) optimal=config;
        }
        return optimal;
    }
    private void backtrack(List<SwimmingDuck> ducks, List<Integer> balize, List<Integer> currentAssignment, boolean[] usedDucks, List<Map<String,Object>> allConfigurations)
    {
        if (currentAssignment.size() == balize.size())
        {
            List<Double> times = new ArrayList<>();
            double maxTime = 0;

            for (int i = 0; i < currentAssignment.size(); i++)
            {
                int duckIndex = currentAssignment.get(i);
                SwimmingDuck duck = ducks.get(duckIndex);
                int distance = balize.get(i);
                double time = (double) distance / duck.getViteza();
                times.add(time);

                if (time > maxTime)
                {
                    maxTime = time;
                }
            }
            Map<String, Object> config = new HashMap<>();
            config.put("assignments", new ArrayList<>(currentAssignment));
            config.put("times", times);
            config.put("totalTime", maxTime);
            allConfigurations.add(config);
            return;
        }

        int laneIndex = currentAssignment.size();
        for (int i = 0; i < ducks.size(); i++)
        {
            if (!usedDucks[i])
            {
                if (canAssign(ducks, currentAssignment, i))
                {
                    currentAssignment.add(i);
                    usedDucks[i] = true;
                    backtrack(ducks, balize, currentAssignment, usedDucks, allConfigurations);
                    currentAssignment.remove(currentAssignment.size() - 1);
                    usedDucks[i] = false;
                }
            }
        }
    }
    private boolean canAssign(List<SwimmingDuck> ducks, List<Integer> currentAssignment, int duckIndex)
    {
        if (currentAssignment.isEmpty())
        {
            return true;
        }
        int previousDuckIndex = currentAssignment.get(currentAssignment.size() - 1);
        return ducks.get(duckIndex).getRezistenta() >= ducks.get(previousDuckIndex).getRezistenta();
    }
    private void displayResults(Map<String, Object> config)
    {
        List<Integer> assignments = (List<Integer>) config.get("assignments");
        List<Double> times = (List<Double>) config.get("times");
        double totalTime = (double) config.get("totalTime");

        List<SwimmingDuck> rate = new ArrayList<>();
        List<User> users = repoUser.get_users();
        for (User user : users)
        {
            if (user instanceof SwimmingDuck)
            {
                rate.add((SwimmingDuck) user);
            }
        }

        rate.sort(Comparator.comparingDouble(Duck::getRezistenta));

        double fastestTime = Double.MAX_VALUE;
        int fastestIndex = -1;

        for (int i = 0; i < assignments.size(); i++)
        {
            int duckIndex = assignments.get(i);
            SwimmingDuck duck = rate.get(duckIndex);
            double time = times.get(i);

            System.out.printf("║  Duck (%s) pe culoarul %d: t=%.3f s",
                    duck.getUsername(),
                    i + 1,
                    time);

            if (time < fastestTime)
            {
                fastestTime = time;
                fastestIndex = i;
            }

            System.out.println();
        }

        System.out.println("------------------------------------");

        if (fastestIndex != -1)
        {
            int winnerDuckIndex = assignments.get(fastestIndex);
            SwimmingDuck winner = rate.get(winnerDuckIndex);
            System.out.printf("║  🏆 Castigator: Duck (%s) - %.3f s\n",
                    winner.getUsername(),
                    fastestTime);
        }

        System.out.printf("║  DURATA TOTALA A CURSEI: %.3f secunde\n", totalTime);
        System.out.println("---------------------------------------\n");
    }
}
