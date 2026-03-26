package variables.variablesaleatorias;

import javafx.beans.property.*;

// filas de la tabla: No | Ri | X
class ResultadoMTI {
    private final IntegerProperty no;
    private final DoubleProperty ri;
    private final IntegerProperty x;

    public ResultadoMTI(int no, double ri, int x) {
        this.no = new SimpleIntegerProperty(no);
        this.ri = new SimpleDoubleProperty(Math.round(ri * 1_000_000d) / 1_000_000d);
        this.x = new SimpleIntegerProperty(x);
    }

    public int getNo() { return no.get(); }
    public IntegerProperty noProperty() { return no; }

    public double getRi() { return ri.get(); }
    public DoubleProperty riProperty() { return ri; }

    public int getX() { return x.get(); }
    public IntegerProperty xProperty() { return x; }
}

// fila de la tabla de frecuencias: Valor | Cantidad
class Frecuencia {
    private final IntegerProperty valor;
    private final IntegerProperty cantidad;

    public Frecuencia(int valor, int cantidad) {
        this.valor = new SimpleIntegerProperty(valor);
        this.cantidad = new SimpleIntegerProperty(cantidad);
    }

    public int getValor() { return valor.get(); }
    public IntegerProperty valorProperty() { return valor; }

    public int getCantidad() { return cantidad.get(); }
    public IntegerProperty cantidadProperty() { return cantidad; }
}

// tabla de resultados de convoluci: No | Valor sumado
class ResultadoSimple {
    private final IntegerProperty no;
    private final DoubleProperty valor;

    public ResultadoSimple(int no, double valor) {
        this.no = new SimpleIntegerProperty(no);
        this.valor = new SimpleDoubleProperty(Math.round(valor * 1_000_000d) / 1_000_000d);
    }

    public int getNo() { return no.get(); }
    public IntegerProperty noProperty() { return no; }

    public double getValor() { return valor.get(); }
    public DoubleProperty valorProperty() { return valor; }
}

// tabla de resueltasdp de composicion: No | Valor generado | Distribución elegida
class ResultadoComp {
    private final IntegerProperty no;
    private final DoubleProperty valor;
    private final StringProperty distribucion;

    public ResultadoComp(int no, double valor, String distribucion) {
        this.no = new SimpleIntegerProperty(no);
        this.valor = new SimpleDoubleProperty(Math.round(valor * 1_000_000d) / 1_000_000d);
        this.distribucion = new SimpleStringProperty(distribucion);
    }

    public int getNo() { return no.get(); }
    public IntegerProperty noProperty() { return no; }

    public double getValor() { return valor.get(); }
    public DoubleProperty valorProperty() { return valor; }

    public String getDistribucion() { return distribucion.get(); }
    public StringProperty distribucionProperty() { return distribucion; }
}