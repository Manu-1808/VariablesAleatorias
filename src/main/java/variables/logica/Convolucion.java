package variables.logica;

import java.util.List;

public class Convolucion {
    public static double generar(List<Distribucion> distribuciones){
        double suma=0;

        for(Distribucion d: distribuciones){
            suma+= d.generar();
        }
        return suma;
    }
}
