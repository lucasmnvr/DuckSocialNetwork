package Validari;

import Domain.*;

import java.util.List;
import java.util.Map;

public class Validari
{
    public static boolean valid_user(String type, Map<String,Object> params)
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
            if (persoana.getUsername().equals("")) return false;
            if (persoana.getEmail().equals("")) return false;
            if (persoana.getPassword().equals("")) return false;
            if (persoana.getNume().equals("")) return false;
            if (persoana.getPrenume().equals("")) return false;
            if (persoana.getDataNasterii().equals("")) return false;
            if (persoana.getOcupatie().equals("")) return false;
            if (persoana.getNivelEmpatie()<0) return false;
            return true;
        }
        else if (type.equals("Rata")) {
            Duck duck=null;
            DuckType tiprata=(DuckType) params.get("tip");
            if (tiprata.equals(DuckType.FLYING))
            {
                duck = new FlyingDuck(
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
                duck = new SwimmingDuck(
                        (String) params.get("username"),
                        (String) params.get("email"),
                        (String) params.get("password"),
                        (DuckType) params.get("tip"),
                        (double) params.get("viteza"),
                        (double) params.get("rezistenta"),
                        (int) params.get("id_card")
                );
            }
            if (duck.getUsername().equals("")) return false;
            if (duck.getEmail().equals("")) return false;
            if (duck.getPassword().equals("")) return false;
            if (!duck.getTip().equals(DuckType.FLYING) && !duck.getTip().equals(DuckType.SWIMMING)) return false;
            if (duck.getViteza()<0) return false;
            if (duck.getRezistenta()<0) return false;
            return true;
        }
        return false;
    }

}
