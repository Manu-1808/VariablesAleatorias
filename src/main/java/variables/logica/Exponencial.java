package variables.logica;

public class Exponencial implements Distribucion {
    private double lambda;
    private GCL gcl;

    public Exponencial(double lambda, GCL gcl) {
        this.lambda = lambda;
        this.gcl = gcl;
    }

    @Override
    public double generar() {
        double u = gcl.next();
        return -Math.log(1 - u) / lambda;
    }
}