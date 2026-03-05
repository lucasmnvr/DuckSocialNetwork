package Factory;

import Domain.*;

import java.util.Map;

public class UserFactory implements Factory
{
    public User createUser(String type, Map<String,Object> params)
    {
        if (type.equals("Persoana"))
        {
            Persoana persoana=new Persoana(
                    (String) params.get("username"),
                    (String) params.get("email"),
                    (String) params.get("password"),
                    (String) params.get("nume"),
                    (String) params.get("prenume"),
                    (String) params.get("dataNasterii"),
                    (String) params.get("ocupatie"),
                    (int) params.get("nivelEmpatie")
            );
            return persoana;
        }
        else if (type.equals("Rata"))
        {
            DuckType tiprata=(DuckType) params.get("tip");
            Duck duck=null;
            if (tiprata.equals(DuckType.FLYING))
            {
                duck=new FlyingDuck(
                        (String) params.get("username"),
                        (String) params.get("email"),
                        (String) params.get("password"),
                        (DuckType) params.get("tip"),
                        (double) params.get("viteza"),
                        (double) params.get("rezistenta"),
                        (int) params.get("id_card")
                );
            }
            else if (tiprata.equals(DuckType.SWIMMING))
            {
                duck=new SwimmingDuck(
                        (String) params.get("username"),
                        (String) params.get("email"),
                        (String) params.get("password"),
                        (DuckType) params.get("tip"),
                        (double) params.get("viteza"),
                        (double) params.get("rezistenta"),
                        (int) params.get("id_card")
                );
            }
            return duck;
        }
        return null;
    }

    @Override
    public Event createEvent(String type, int id, String nume) {
        return null;
    }
}
