package variables.variablesaleatorias;

import java.util.*;

public class Estadisticas {

    public static class FilaResumen {
        public final String estadistico;
        public final String teorico;
        public final String obtenido;
        public final String diferencia;

        public FilaResumen(String estadistico, double teorico, double obtenido) {
            this.estadistico = estadistico;
            this.teorico     = String.format("%.6f", teorico);
            this.obtenido    = String.format("%.6f", obtenido);
            double diff      = Math.abs(obtenido - teorico);
            if (Math.abs(teorico) > 1e-12) {
                this.diferencia = String.format("%.4f%%", (diff / Math.abs(teorico)) * 100.0);
            } else {
                this.diferencia = String.format("%.6f", diff);
            }
        }
    }
    public static class FilaHistograma {
        public final String intervalo;
        public final int    frecObtenida;
        public final double frecTeorica;
        public final double probTeorica;

        public FilaHistograma(String intervalo, int frecObtenida, double frecTeorica, double probTeorica) {
            this.intervalo    = intervalo;
            this.frecObtenida = frecObtenida;
            this.frecTeorica  = Math.round(frecTeorica * 10000d) / 10000d;
            this.probTeorica  = Math.round(probTeorica * 10000d) / 10000d;
        }
    }

    public static class Analisis {
        public final String                metodo;
        public final List<FilaResumen>     resumen;
        public final List<FilaHistograma>  histograma;
        public final String                descripcionDistribucion;

        public Analisis(String metodo, List<FilaResumen> resumen,
                        List<FilaHistograma> histograma, String descripcionDistribucion) {
            this.metodo                  = metodo;
            this.resumen                 = resumen;
            this.histograma              = histograma;
            this.descripcionDistribucion = descripcionDistribucion;
        }
    }

    public static double media(double[] datos) {
        double s = 0;
        for (double d : datos) s += d;
        return s / datos.length;
    }

    public static double varianza(double[] datos) {
        double mu = media(datos);
        double s  = 0;
        for (double d : datos) s += (d - mu) * (d - mu);
        return s / datos.length;
    }

    public static double desvEst(double[] datos) {
        return Math.sqrt(varianza(datos));
    }

    public static double minimo(double[] datos) {
        double m = datos[0];
        for (double d : datos) if (d < m) m = d;
        return m;
    }

    public static double maximo(double[] datos) {
        double m = datos[0];
        for (double d : datos) if (d > m) m = d;
        return m;
    }


    /**
     * @param x
     * @param valores
     * @param probs
     */
    public static Analisis analizarMTI(int[] x, int[] valores, double[] probs) {
        int n = x.length;

        double[] xd = new double[n];
        for (int i = 0; i < n; i++) xd[i] = x[i];

        double mediaT = 0, e2T = 0;
        for (int i = 0; i < valores.length; i++) {
            mediaT += valores[i] * probs[i];
            e2T    += (double) valores[i] * valores[i] * probs[i];
        }
        double varT   = e2T - mediaT * mediaT;
        double desvT  = Math.sqrt(varT);

        double mediaO  = media(xd);
        double varO    = varianza(xd);
        double desvO   = desvEst(xd);

        List<FilaResumen> resumen = new ArrayList<>();
        resumen.add(new FilaResumen("Media (E[X])",      mediaT, mediaO));
        resumen.add(new FilaResumen("Varianza (Var[X])", varT,   varO));
        resumen.add(new FilaResumen("Desv. Estándar",    desvT,  desvO));

        Map<Integer, Integer> conteo = new LinkedHashMap<>();
        for (int v : valores) conteo.put(v, 0);
        for (int v : x) conteo.merge(v, 1, Integer::sum);

        List<FilaHistograma> hist = new ArrayList<>();
        for (int i = 0; i < valores.length; i++) {
            int    v        = valores[i];
            int    fo       = conteo.getOrDefault(v, 0);
            double probT    = probs[i];
            double frecTeo  = probT * n;
            hist.add(new FilaHistograma(String.valueOf(v), fo, frecTeo, probT));
        }

        StringBuilder sb = new StringBuilder("Distribución discreta: ");
        for (int i = 0; i < valores.length; i++) {
            sb.append("P(X=").append(valores[i]).append(")=").append(String.format("%.4f", probs[i]));
            if (i < valores.length - 1) sb.append("  |  ");
        }

        return new Analisis("Transformada Inversa (MTI)", resumen, hist, sb.toString());
    }

    // ══════════════════════════════════════════════════════════════
    //  ANÁLISIS CONVOLUCIÓN
    // ══════════════════════════════════════════════════════════════

    /**
     * @param datos
     * @param tipos
     * @param params
     */
    public static Analisis analizarConvolucion(double[] datos,
                                               List<String> tipos,
                                               List<double[]> params) {
        int    n      = datos.length;
        double mediaT = 0, varT = 0;

        StringBuilder descSB = new StringBuilder("Suma de: ");
        for (int i = 0; i < tipos.size(); i++) {
            if ("Exp".equals(tipos.get(i))) {
                double lam  = params.get(i)[0];
                mediaT += 1.0 / lam;
                varT   += 1.0 / (lam * lam);
                descSB.append("Exp(λ=").append(String.format("%.4f", lam)).append(")");
            } else {
                double a = params.get(i)[0], b = params.get(i)[1];
                mediaT += (a + b) / 2.0;
                varT   += (b - a) * (b - a) / 12.0;
                descSB.append("Unif(").append(String.format("%.4f", a))
                        .append(", ").append(String.format("%.4f", b)).append(")");
            }
            if (i < tipos.size() - 1) descSB.append(" + ");
        }
        double desvT = Math.sqrt(varT);

        double mediaO = media(datos);
        double varO   = varianza(datos);
        double desvO  = desvEst(datos);

        List<FilaResumen> resumen = new ArrayList<>();
        resumen.add(new FilaResumen("Media (E[X])",      mediaT, mediaO));
        resumen.add(new FilaResumen("Varianza (Var[X])", varT,   varO));
        resumen.add(new FilaResumen("Desv. Estándar",    desvT,  desvO));
        resumen.add(new FilaResumen("Mínimo observado",  mediaT - 4 * desvT, minimo(datos)));
        resumen.add(new FilaResumen("Máximo observado",  mediaT + 4 * desvT, maximo(datos)));

        List<FilaHistograma> hist = histogramaIntervalos(datos, n, mediaT, varT, tipos, params);

        return new Analisis("Convolución", resumen, hist, descSB.toString());
    }

    /**
     * @param datos
     * @param tipos
     * @param params
     * @param probsSel
     */
    public static Analisis analizarComposicion(double[] datos,
                                               List<String> tipos,
                                               List<double[]> params,
                                               List<Double> probsSel) {
        int    n      = datos.length;

        double mediaT = 0, e2T = 0;
        StringBuilder descSB = new StringBuilder("Mezcla: ");

        for (int i = 0; i < tipos.size(); i++) {
            double pi = probsSel.get(i);
            double mi, vi;
            if ("Exp".equals(tipos.get(i))) {
                double lam = params.get(i)[0];
                mi = 1.0 / lam;
                vi = 1.0 / (lam * lam);
                descSB.append(String.format("%.0f%%", pi * 100))
                        .append(" Exp(λ=").append(String.format("%.4f", lam)).append(")");
            } else {
                double a = params.get(i)[0], b = params.get(i)[1];
                mi = (a + b) / 2.0;
                vi = (b - a) * (b - a) / 12.0;
                descSB.append(String.format("%.0f%%", pi * 100))
                        .append(" Unif(").append(String.format("%.4f", a))
                        .append(", ").append(String.format("%.4f", b)).append(")");
            }
            mediaT += pi * mi;
            e2T    += pi * (vi + mi * mi);
            if (i < tipos.size() - 1) descSB.append(" + ");
        }
        double varT  = e2T - mediaT * mediaT;
        double desvT = Math.sqrt(varT);

        double mediaO = media(datos);
        double varO   = varianza(datos);
        double desvO  = desvEst(datos);

        List<FilaResumen> resumen = new ArrayList<>();
        resumen.add(new FilaResumen("Media (E[X])",      mediaT, mediaO));
        resumen.add(new FilaResumen("Varianza (Var[X])", varT,   varO));
        resumen.add(new FilaResumen("Desv. Estándar",    desvT,  desvO));
        resumen.add(new FilaResumen("Mínimo observado",  mediaT - 4 * desvT, minimo(datos)));
        resumen.add(new FilaResumen("Máximo observado",  mediaT + 4 * desvT, maximo(datos)));

        List<FilaHistograma> hist = histogramaIntervalos(datos, n, mediaT, varT, tipos, params, probsSel);

        return new Analisis("Composición", resumen, hist, descSB.toString());
    }


    private static List<FilaHistograma> histogramaIntervalos(double[] datos, int n,
                                                             double mediaT, double varT,
                                                             List<String> tipos,
                                                             List<double[]> params) {
        return histogramaIntervalos(datos, n, mediaT, varT, tipos, params, null);
    }

    private static List<FilaHistograma> histogramaIntervalos(double[] datos, int n,
                                                             double mediaT, double varT,
                                                             List<String> tipos,
                                                             List<double[]> params,
                                                             List<Double> probsSel) {
        int k = Math.max(5, (int) Math.ceil(1 + Math.log(n) / Math.log(2)));
        k = Math.min(k, 20);

        double minD = minimo(datos);
        double maxD = maximo(datos);
        double ancho = (maxD - minD) / k;
        if (ancho < 1e-12) ancho = 1.0;

        int[] frecObs = new int[k];
        for (double d : datos) {
            int bin = (int) ((d - minD) / ancho);
            if (bin >= k) bin = k - 1;
            frecObs[bin]++;
        }

        List<FilaHistograma> hist = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            double lo  = minD + i * ancho;
            double hi  = lo + ancho;
            double pT  = integrarPDF(lo, hi, 200, tipos, params, probsSel);
            String etq = String.format("[%.4f, %.4f)", lo, hi);
            hist.add(new FilaHistograma(etq, frecObs[i], pT * n, pT));
        }
        return hist;
    }

    private static double integrarPDF(double lo, double hi, int steps,
                                      List<String> tipos, List<double[]> params,
                                      List<Double> probsSel) {
        double h   = (hi - lo) / steps;
        double sum = 0;
        for (int i = 0; i <= steps; i++) {
            double x = lo + i * h;
            double w = (i == 0 || i == steps) ? 0.5 : 1.0;
            sum += w * pdfMezclaOSuma(x, tipos, params, probsSel);
        }
        return sum * h;
    }

    private static double pdfMezclaOSuma(double x,
                                         List<String> tipos, List<double[]> params,
                                         List<Double> probsSel) {
        if (probsSel != null) {
            double val = 0;
            for (int i = 0; i < tipos.size(); i++) {
                val += probsSel.get(i) * pdfIndividual(x, tipos.get(i), params.get(i));
            }
            return val;
        } else {
            double mediaT = 0, varT = 0;
            for (int i = 0; i < tipos.size(); i++) {
                if ("Exp".equals(tipos.get(i))) {
                    double lam = params.get(i)[0];
                    mediaT += 1.0 / lam;
                    varT   += 1.0 / (lam * lam);
                } else {
                    double a = params.get(i)[0], b = params.get(i)[1];
                    mediaT += (a + b) / 2.0;
                    varT   += (b - a) * (b - a) / 12.0;
                }
            }
            if (tipos.size() == 1) {
                return pdfIndividual(x, tipos.get(0), params.get(0));
            }
            double sigma = Math.sqrt(varT);
            double z     = (x - mediaT) / sigma;
            return Math.exp(-0.5 * z * z) / (sigma * Math.sqrt(2 * Math.PI));
        }
    }

    private static double pdfIndividual(double x, String tipo, double[] p) {
        if ("Exp".equals(tipo)) {
            double lam = p[0];
            return x >= 0 ? lam * Math.exp(-lam * x) : 0;
        } else {
            double a = p[0], b = p[1];
            return (x >= a && x <= b) ? 1.0 / (b - a) : 0;
        }
    }
}
