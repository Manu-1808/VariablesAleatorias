package variables.logica;

import java.util.List;

public class ComposicionInfo {

    private final List<Distribucion> distribuciones;
    private final List<Double>       probabilidades;
    private final GCL                gcl;

    public ComposicionInfo(List<Distribucion> distribuciones,
                           List<Double> probabilidades,
                           GCL gcl) {
        this.distribuciones = distribuciones;
        this.probabilidades = probabilidades;
        this.gcl            = gcl;
    }

    public double[] generarConIndice() {
        double u    = gcl.next();
        double acum = 0;

        for (int i = 0; i < probabilidades.size(); i++) {
            acum += probabilidades.get(i);
            if (u < acum) {
                double valor = distribuciones.get(i).generar();
                return new double[]{ valor, i };
            }
        }

        int ultimo = distribuciones.size() - 1;
        return new double[]{ distribuciones.get(ultimo).generar(), ultimo };
    }
}