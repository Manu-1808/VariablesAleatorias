package variables.variablesaleatorias;

public class FilaResumenFX {
    private final String estadistico;
    private final String teorico;
    private final String obtenido;
    private final String diferencia;

    public FilaResumenFX(String estadistico, String teorico, String obtenido, String diferencia) {
        this.estadistico = estadistico;
        this.teorico     = teorico;
        this.obtenido    = obtenido;
        this.diferencia  = diferencia;
    }

    public String getEstadistico() { return estadistico; }
    public String getTeorico()     { return teorico; }
    public String getObtenido()    { return obtenido; }
    public String getDiferencia()  { return diferencia; }
}
