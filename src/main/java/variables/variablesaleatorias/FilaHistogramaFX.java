package variables.variablesaleatorias;

public class FilaHistogramaFX {
    private final String  intervalo;
    private final int     frecObtenida;
    private final String  frecTeorica;
    private final String  probTeorica;

    public FilaHistogramaFX(String intervalo, int frecObtenida,
                            String frecTeorica, String probTeorica) {
        this.intervalo    = intervalo;
        this.frecObtenida = frecObtenida;
        this.frecTeorica  = frecTeorica;
        this.probTeorica  = probTeorica;
    }

    public String  getIntervalo()    { return intervalo; }
    public int     getFrecObtenida() { return frecObtenida; }
    public String  getFrecTeorica()  { return frecTeorica; }
    public String  getProbTeorica()  { return probTeorica; }
}
