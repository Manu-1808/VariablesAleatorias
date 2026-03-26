package variables.logica;

public class MTI {
    private int cantidadVariables, a, c, m, semilla, numeroExperimentos;
    private int[] listaNumeros;
    private double[] listaProbabilidades;

    private double[] riCache = null;

    public MTI(int cantidadVariables, int a, int c, int m, int semilla,
               int numeroExperimentos,
               int[] listaNumeros,
               double[] listaProbabilidades) {

        this.cantidadVariables  = cantidadVariables;
        this.a                  = a;
        this.c                  = c;
        this.m                  = m;
        this.semilla            = semilla;
        this.numeroExperimentos = numeroExperimentos;
        this.listaNumeros       = listaNumeros;
        this.listaProbabilidades = listaProbabilidades;
    }

    private double[] FDA() {
        double[] proba = new double[cantidadVariables];
        proba[0] = listaProbabilidades[0];
        for (int i = 1; i < cantidadVariables; i++) {
            proba[i] = proba[i - 1] + listaProbabilidades[i];
        }
        return proba;
    }

    public double[] generarRi() {
        if (riCache != null) return riCache;

        riCache = new double[numeroExperimentos];
        long xi = semilla;

        for (int i = 0; i < numeroExperimentos; i++) {
            xi        = (a * xi + c) % m;
            riCache[i] = (double) xi / m;
        }
        return riCache;
    }

    public int[] listaProb() {
        double[] fda = FDA();
        double[] ri  = generarRi();

        int[] resultados = new int[numeroExperimentos];

        for (int i = 0; i < numeroExperimentos; i++) {
            double r = ri[i];
            for (int j = 0; j < cantidadVariables; j++) {
                if (r <= fda[j]) {
                    resultados[i] = listaNumeros[j];
                    break;
                }
            }
        }
        return resultados;
    }
}
