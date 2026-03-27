package variables.variablesaleatorias;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import variables.logica.*;
import variables.logica.ComposicionInfo;

import java.util.*;

public class MainController {

    //mti
    @FXML private TextField mtiTxtA, mtiTxtC, mtiTxtM;
    @FXML private TextField mtiTxtSemilla, mtiTxtExperimentos;
    @FXML private TextField mtiTxtValores, mtiTxtProbabilidades;

    @FXML private TableView<ResultadoMTI>             mtiTablaResultados;
    @FXML private TableColumn<ResultadoMTI, Integer>  mtiColNo;
    @FXML private TableColumn<ResultadoMTI, Double>   mtiColRi;
    @FXML private TableColumn<ResultadoMTI, Integer>  mtiColX;

    @FXML private TableView<Frecuencia>               mtiTablaFrecuencias;
    @FXML private TableColumn<Frecuencia, Integer>    mtiColValor;
    @FXML private TableColumn<Frecuencia, Integer>    mtiColCantidad;

    //convol
    @FXML private TextField convTxtA, convTxtC, convTxtM;
    @FXML private TextField convTxtSemilla, convTxtN;
    @FXML private VBox      convDistribuciones;

    @FXML private TableView<ResultadoSimple>            convTablaResultados;
    @FXML private TableColumn<ResultadoSimple, Integer> convColNo;
    @FXML private TableColumn<ResultadoSimple, Double>  convColValor;

    //composicion
    @FXML private TextField compTxtA, compTxtC, compTxtM;
    @FXML private TextField compTxtSemilla, compTxtN;
    @FXML private VBox      compDistribuciones;

    @FXML private TableView<ResultadoComp>             compTablaResultados;
    @FXML private TableColumn<ResultadoComp, Integer>  compColNo;
    @FXML private TableColumn<ResultadoComp, Double>   compColValor;
    @FXML private TableColumn<ResultadoComp, String>   compColDist;

    //analisis
    @FXML private Label analisisMetodoLabel;
    @FXML private Label analisisDescripcion;
    @FXML private Label analisisSinDatos;

    @FXML private TableView<FilaResumenFX>              analisisTablaResumen;
    @FXML private TableColumn<FilaResumenFX, String>    analisisColEstadistico;
    @FXML private TableColumn<FilaResumenFX, String>    analisisColTeorico;
    @FXML private TableColumn<FilaResumenFX, String>    analisisColObtenido;
    @FXML private TableColumn<FilaResumenFX, String>    analisisColDiferencia;

    @FXML private TableView<FilaHistogramaFX>            analisisTablaHistograma;
    @FXML private TableColumn<FilaHistogramaFX, String>  analisisColIntervalo;
    @FXML private TableColumn<FilaHistogramaFX, Integer> analisisColFrecObs;
    @FXML private TableColumn<FilaHistogramaFX, String>  analisisColFrecTeo;
    @FXML private TableColumn<FilaHistogramaFX, String>  analisisColProbTeo;

    //datos internos
    private int[]    _mtiX;
    private int[]    _mtiValores;
    private double[] _mtiProbs;

    private double[]       _convDatos;
    private List<String>   _convTipos;
    private List<double[]> _convParams;

    private double[]       _compDatos;
    private List<String>   _compTipos;
    private List<double[]> _compParams;
    private List<Double>   _compProbsSel;

    @FXML
    public void initialize() {
        mtiColNo.setCellValueFactory(c -> c.getValue().noProperty().asObject());
        mtiColRi.setCellValueFactory(c -> c.getValue().riProperty().asObject());
        mtiColX.setCellValueFactory(c -> c.getValue().xProperty().asObject());
        mtiColValor.setCellValueFactory(c -> c.getValue().valorProperty().asObject());
        mtiColCantidad.setCellValueFactory(c -> c.getValue().cantidadProperty().asObject());

        convColNo.setCellValueFactory(c -> c.getValue().noProperty().asObject());
        convColValor.setCellValueFactory(c -> c.getValue().valorProperty().asObject());

        compColNo.setCellValueFactory(c -> c.getValue().noProperty().asObject());
        compColValor.setCellValueFactory(c -> c.getValue().valorProperty().asObject());
        compColDist.setCellValueFactory(c -> c.getValue().distribucionProperty());

        analisisColEstadistico.setCellValueFactory(new PropertyValueFactory<>("estadistico"));
        analisisColTeorico    .setCellValueFactory(new PropertyValueFactory<>("teorico"));
        analisisColObtenido   .setCellValueFactory(new PropertyValueFactory<>("obtenido"));
        analisisColDiferencia .setCellValueFactory(new PropertyValueFactory<>("diferencia"));

        analisisColIntervalo.setCellValueFactory(new PropertyValueFactory<>("intervalo"));
        analisisColFrecObs  .setCellValueFactory(new PropertyValueFactory<>("frecObtenida"));
        analisisColFrecTeo  .setCellValueFactory(new PropertyValueFactory<>("frecTeorica"));
        analisisColProbTeo  .setCellValueFactory(new PropertyValueFactory<>("probTeorica"));

        agregarDistribucionConv();
        agregarDistribucionConv();
        agregarDistribucionComp();
        agregarDistribucionComp();
    }

    //operaciones del mti
    @FXML
    private void calcularMTI() {
        try {
            int a   = Integer.parseInt(mtiTxtA.getText().trim());
            int c   = Integer.parseInt(mtiTxtC.getText().trim());
            int m   = Integer.parseInt(mtiTxtM.getText().trim());
            int sem = Integer.parseInt(mtiTxtSemilla.getText().trim());
            int exp = Integer.parseInt(mtiTxtExperimentos.getText().trim());

            int[]    valores = parseIntArray(mtiTxtValores.getText());
            double[] probs   = parseDoubleArray(mtiTxtProbabilidades.getText());

            if (valores.length != probs.length) {
                mostrarError("Error en MTI", "La cantidad de valores y probabilidades debe ser igual."); return;
            }
            double sumProbs = Arrays.stream(probs).sum();
            if (Math.abs(sumProbs - 1.0) > 0.0001) {
                mostrarError("Error en MTI",
                        String.format("Las probabilidades deben sumar 1.0 (suma actual: %.4f).", sumProbs)); return;
            }

            MTI mti = new MTI(valores.length, a, c, m, sem, exp, valores, probs);
            double[] ri = mti.generarRi();
            int[]    x  = mti.listaProb();

            ObservableList<ResultadoMTI> datos = FXCollections.observableArrayList();
            for (int i = 0; i < exp; i++) datos.add(new ResultadoMTI(i + 1, ri[i], x[i]));
            mtiTablaResultados.setItems(datos);

            Map<Integer, Integer> conteo = new LinkedHashMap<>();
            for (int v : x) conteo.merge(v, 1, Integer::sum);
            ObservableList<Frecuencia> frec = FXCollections.observableArrayList();
            for (Map.Entry<Integer, Integer> e : conteo.entrySet())
                frec.add(new Frecuencia(e.getKey(), e.getValue()));
            mtiTablaFrecuencias.setItems(frec);

            _mtiX      = x;
            _mtiValores = valores;
            _mtiProbs   = probs;

        } catch (NumberFormatException e) {
            mostrarError("Error en MTI", "Verifica que todos los campos tengan valores numéricos válidos.");
        }
    }

    //operaciones de convloucion
    @FXML private void agregarDistribucionConv() {
        int idx = convDistribuciones.getChildren().size() + 1;
        convDistribuciones.getChildren().add(crearFilaDistribucion("D" + idx, false));
    }

    @FXML
    private void calcularConvolucion() {
        try {
            long a = Long.parseLong(convTxtA.getText().trim());
            long c = Long.parseLong(convTxtC.getText().trim());
            long m = Long.parseLong(convTxtM.getText().trim());
            int  n = Integer.parseInt(convTxtN.getText().trim());

            List<HBox> filas = getFilas(convDistribuciones);
            if (filas.isEmpty()) { mostrarError("Error en Convolución", "Agrega al menos una distribución."); return; }

            List<Distribucion> distribuciones = new ArrayList<>();
            List<String>   tipos  = new ArrayList<>();
            List<double[]> params = new ArrayList<>();

            for (HBox fila : filas) {
                ComboBox<String> cmbTipo   = (ComboBox<String>) fila.getProperties().get("cmbTipo");
                TextField        tfParam1  = (TextField)        fila.getProperties().get("tfParam1");
                TextField        tfParam2  = (TextField)        fila.getProperties().get("tfParam2");
                TextField        tfSemilla = (TextField)        fila.getProperties().get("tfSemilla");

                String tipo = cmbTipo.getValue();
                long   semD = Long.parseLong(tfSemilla.getText().trim());
                GCL    gcl  = new GCL(a, c, m, semD);

                if ("Exponencial".equals(tipo)) {
                    double lambda = Double.parseDouble(tfParam1.getText().trim());
                    distribuciones.add(new Exponencial(lambda, gcl));
                    tipos.add("Exp"); params.add(new double[]{lambda});
                } else {
                    double min = Double.parseDouble(tfParam1.getText().trim());
                    double max = Double.parseDouble(tfParam2.getText().trim());
                    if (min >= max) { mostrarError("Error en Convolución", "En Uniforme, mínimo < máximo."); return; }
                    distribuciones.add(new Uniforme(min, max, gcl));
                    tipos.add("Unif"); params.add(new double[]{min, max});
                }
            }

            double[] resultados = new double[n];
            ObservableList<ResultadoSimple> datos = FXCollections.observableArrayList();
            for (int i = 0; i < n; i++) {
                resultados[i] = Convolucion.generar(distribuciones);
                datos.add(new ResultadoSimple(i + 1, resultados[i]));
            }
            convTablaResultados.setItems(datos);

            _convDatos = resultados; _convTipos = tipos; _convParams = params;

        } catch (NumberFormatException e) {
            mostrarError("Error en Convolución", "Verifica que todos los campos tengan valores numéricos válidos.");
        }
    }

    //operaciones de composicion
    @FXML private void agregarDistribucionComp() {
        int idx = compDistribuciones.getChildren().size() + 1;
        compDistribuciones.getChildren().add(crearFilaDistribucion("D" + idx, true));
    }

    @FXML
    private void calcularComposicion() {
        try {
            long a   = Long.parseLong(compTxtA.getText().trim());
            long c   = Long.parseLong(compTxtC.getText().trim());
            long m   = Long.parseLong(compTxtM.getText().trim());
            long sem = Long.parseLong(compTxtSemilla.getText().trim());
            int  n   = Integer.parseInt(compTxtN.getText().trim());

            List<HBox> filas = getFilas(compDistribuciones);
            if (filas.isEmpty()) { mostrarError("Error en Composición", "Agrega al menos una distribución."); return; }

            List<Distribucion> distribuciones = new ArrayList<>();
            List<Double>       probabilidades = new ArrayList<>();
            List<String>       tipos          = new ArrayList<>();
            List<double[]>     params         = new ArrayList<>();

            for (HBox fila : filas) {
                ComboBox<String> cmbTipo   = (ComboBox<String>) fila.getProperties().get("cmbTipo");
                TextField        tfParam1  = (TextField)        fila.getProperties().get("tfParam1");
                TextField        tfParam2  = (TextField)        fila.getProperties().get("tfParam2");
                TextField        tfSemilla = (TextField)        fila.getProperties().get("tfSemilla");
                TextField        tfProb    = (TextField)        fila.getProperties().get("tfProb");

                String tipo = cmbTipo.getValue();
                long   semD = Long.parseLong(tfSemilla.getText().trim());
                GCL    gcl  = new GCL(a, c, m, semD);

                if ("Exponencial".equals(tipo)) {
                    double lambda = Double.parseDouble(tfParam1.getText().trim());
                    distribuciones.add(new Exponencial(lambda, gcl));
                    tipos.add("Exp"); params.add(new double[]{lambda});
                } else {
                    double min = Double.parseDouble(tfParam1.getText().trim());
                    double max = Double.parseDouble(tfParam2.getText().trim());
                    if (min >= max) { mostrarError("Error en Composición", "En Uniforme, mínimo < máximo."); return; }
                    distribuciones.add(new Uniforme(min, max, gcl));
                    tipos.add("Unif"); params.add(new double[]{min, max});
                }
                probabilidades.add(Double.parseDouble(tfProb.getText().trim()));
            }

            double sumProbs = probabilidades.stream().mapToDouble(Double::doubleValue).sum();
            if (Math.abs(sumProbs - 1.0) > 0.0001) {
                mostrarError("Error en Composición",
                        String.format("Las probabilidades deben sumar 1.0 (suma actual: %.4f).", sumProbs)); return;
            }

            GCL             gclSelector = new GCL(a, c, m, sem);
            ComposicionInfo comp        = new ComposicionInfo(distribuciones, probabilidades, gclSelector);

            double[] resultados = new double[n];
            ObservableList<ResultadoComp> datos = FXCollections.observableArrayList();
            for (int i = 0; i < n; i++) {
                double[] res = comp.generarConIndice();
                resultados[i] = res[0];
                int    idx  = (int) res[1];
                String desc = "D" + (idx + 1) + " - " +
                        (distribuciones.get(idx) instanceof Exponencial ? "Exp" : "Unif");
                datos.add(new ResultadoComp(i + 1, res[0], desc));
            }
            compTablaResultados.setItems(datos);

            _compDatos = resultados; _compTipos = tipos; _compParams = params; _compProbsSel = probabilidades;

        } catch (NumberFormatException e) {
            mostrarError("Error en Composición", "Verifica que todos los campos tengan valores numéricos válidos.");
        }
    }

    //analisis de los resi guardados en los estados
    @FXML
    private void analizarMTI() {
        if (_mtiX == null) { sinDatos("Calcula primero el método MTI."); return; }
        mostrarAnalisis(Estadisticas.analizarMTI(_mtiX, _mtiValores, _mtiProbs));
    }

    @FXML
    private void analizarConvolucion() {
        if (_convDatos == null) { sinDatos("Calcula primero el método Convolución."); return; }
        mostrarAnalisis(Estadisticas.analizarConvolucion(_convDatos, _convTipos, _convParams));
    }

    @FXML
    private void analizarComposicion() {
        if (_compDatos == null) { sinDatos("Calcula primero el método Composición."); return; }
        mostrarAnalisis(Estadisticas.analizarComposicion(_compDatos, _compTipos, _compParams, _compProbsSel));
    }

    private void sinDatos(String msg) {
        analisisSinDatos.setVisible(true);
        analisisMetodoLabel.setText("Sin datos");
        analisisDescripcion.setText(msg);
        analisisTablaResumen.setItems(FXCollections.observableArrayList());
        analisisTablaHistograma.setItems(FXCollections.observableArrayList());
    }

    private void mostrarAnalisis(Estadisticas.Analisis a) {
        analisisSinDatos.setVisible(false);
        analisisMetodoLabel.setText(a.metodo);
        analisisDescripcion.setText(a.descripcionDistribucion);

        ObservableList<FilaResumenFX> resumen = FXCollections.observableArrayList();
        for (Estadisticas.FilaResumen f : a.resumen)
            resumen.add(new FilaResumenFX(f.estadistico, f.teorico, f.obtenido, f.diferencia));
        analisisTablaResumen.setItems(resumen);

        ObservableList<FilaHistogramaFX> hist = FXCollections.observableArrayList();
        for (Estadisticas.FilaHistograma f : a.histograma)
            hist.add(new FilaHistogramaFX(f.intervalo, f.frecObtenida,
                    String.format("%.2f", f.frecTeorica),
                    String.format("%.4f", f.probTeorica)));
        analisisTablaHistograma.setItems(hist);
    }

    //auxiliares
    private void renombrarFilas(VBox contenedor) {
        int i = 1;
        for (var node : contenedor.getChildren())
            if (node instanceof HBox hb && !hb.getChildren().isEmpty())
                if (hb.getChildren().get(0) instanceof Label lbl) lbl.setText("D" + i++);
    }

    private List<HBox> getFilas(VBox contenedor) {
        List<HBox> lista = new ArrayList<>();
        for (var node : contenedor.getChildren())
            if (node instanceof HBox hb) lista.add(hb);
        return lista;
    }

    private int[] parseIntArray(String t) {
        String[] p = t.split(","); int[] r = new int[p.length];
        for (int i = 0; i < p.length; i++) r[i] = Integer.parseInt(p[i].trim()); return r;
    }

    private double[] parseDoubleArray(String t) {
        String[] p = t.split(","); double[] r = new double[p.length];
        for (int i = 0; i < p.length; i++) r[i] = Double.parseDouble(p[i].trim()); return r;
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo); alert.setHeaderText(null);
        alert.setContentText(mensaje); alert.showAndWait();
    }

    private HBox crearFilaDistribucion(String nombre, boolean conProb) {
        HBox fila = new HBox(10);
        fila.getStyleClass().add("dist-row");
        fila.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(nombre);
        lbl.getStyleClass().add("dist-row-label");

        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll("Exponencial", "Uniforme");
        cmbTipo.setValue("Exponencial");
        cmbTipo.setPrefWidth(110);

        TextField tfParam1  = new TextField(); tfParam1.setPromptText("λ (lambda)");
        TextField tfParam2  = new TextField(); tfParam2.setPromptText("b (máximo)");
        tfParam2.setVisible(false); tfParam2.setManaged(false);
        TextField tfSemilla = new TextField(); tfSemilla.setPromptText("Semilla dist.");

        cmbTipo.setOnAction(e -> {
            if ("Exponencial".equals(cmbTipo.getValue())) {
                tfParam1.setPromptText("λ (lambda)");
                tfParam2.setVisible(false); tfParam2.setManaged(false);
            } else {
                tfParam1.setPromptText("a (mínimo)");
                tfParam2.setPromptText("b (máximo)");
                tfParam2.setVisible(true); tfParam2.setManaged(true);
            }
        });

        fila.getChildren().addAll(lbl, cmbTipo, tfParam1, tfParam2, tfSemilla);
        fila.getProperties().put("cmbTipo",   cmbTipo);
        fila.getProperties().put("tfParam1",  tfParam1);
        fila.getProperties().put("tfParam2",  tfParam2);
        fila.getProperties().put("tfSemilla", tfSemilla);

        if (conProb) {
            TextField tfProb = new TextField(); tfProb.setPromptText("Probabilidad");
            fila.getChildren().add(tfProb);
            fila.getProperties().put("tfProb", tfProb);
        }

        Button btnEliminar = new Button("✕");
        btnEliminar.getStyleClass().add("btn-danger");
        btnEliminar.setOnAction(e -> {
            VBox parent = (VBox) fila.getParent();
            parent.getChildren().remove(fila);
            renombrarFilas(parent);
        });

        HBox.setHgrow(tfParam1, Priority.ALWAYS);
        HBox.setHgrow(tfParam2, Priority.ALWAYS);
        HBox.setHgrow(tfSemilla, Priority.ALWAYS);
        fila.getChildren().add(btnEliminar);
        return fila;
    }
}
