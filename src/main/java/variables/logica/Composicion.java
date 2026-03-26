package variables.logica;

import java.util.List;

public class Composicion {
    private List<Distribucion> distribuciones;
    private List<Double> probabilidades;
    private GCL gcl;

    public Composicion(List<Distribucion> distribuciones, List<Double> probabilidades, GCL gcl) {
        this.distribuciones = distribuciones;
        this.probabilidades = probabilidades;
        this.gcl = gcl;
    }

    public double generar() {
        double u = gcl.next();

        double acum = 0;
        for (int i = 0; i < probabilidades.size(); i++) {
            acum += probabilidades.get(i);
            if (u < acum) {
                return distribuciones.get(i).generar();
            }
        }

        return distribuciones.get(distribuciones.size() - 1).generar();
    }
}