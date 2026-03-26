package variables.logica;

public class Uniforme implements Distribucion {
    private final double x, y;
    private final GCL gcl;

    public Uniforme(double x, double y, GCL gcl) {
        this.x   = x;
        this.y   = y;
        this.gcl = gcl;
    }

    @Override
    public double generar() {
        double u = gcl.next();
        return x + (y - x) * u;
    }
}
