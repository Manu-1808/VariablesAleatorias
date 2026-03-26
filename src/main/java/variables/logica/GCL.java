package variables.logica;

public class GCL {
    private long a, c, m, semilla;

    public GCL(long a, long c, long m, long semilla) {
        this.a = a;
        this.c = c;
        this.m = m;
        this.semilla = semilla;
    }

    public double next() {
        semilla = (a * semilla + c) % m;
        return (double) semilla / m;
    }
}