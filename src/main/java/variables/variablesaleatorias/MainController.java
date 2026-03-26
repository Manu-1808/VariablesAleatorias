package variables.variablesaleatorias;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import variables.logica.MTI;

import java.util.HashMap;
import java.util.Map;

public class MTIController {

    @FXML private TextField txtA, txtC, txtM, txtSemilla, txtExperimentos, txtValores, txtProbabilidades;

    @FXML private TableView<Resultado> tablaResultados;
    @FXML private TableColumn<Resultado, Integer> colNo;
    @FXML private TableColumn<Resultado, Double> colRi;
    @FXML private TableColumn<Resultado, Integer> colX;

    @FXML private TableView<Frecuencia> tablaFrecuencias;
    @FXML private TableColumn<Frecuencia, Integer> colValor;
    @FXML private TableColumn<Frecuencia, Integer> colCantidad;

    @FXML
    public void initialize() {
        colNo.setCellValueFactory(new PropertyValueFactory<>("no"));
        colRi.setCellValueFactory(new PropertyValueFactory<>("ri"));
        colX.setCellValueFactory(new PropertyValueFactory<>("x"));

        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
    }

    @FXML
    private void calcular() {
        int a = Integer.parseInt(txtA.getText());
        int c = Integer.parseInt(txtC.getText());
        int m = Integer.parseInt(txtM.getText());
        int semilla = Integer.parseInt(txtSemilla.getText());
        int exp = Integer.parseInt(txtExperimentos.getText());

        int[] valores = parseIntArray(txtValores.getText());
        double[] probs = parseDoubleArray(txtProbabilidades.getText());

        MTI mti = new MTI(valores.length, a, c, m, semilla, exp, valores, probs);

        double[] ri = mti.generarRi();
        int[] x = mti.listaProb();

        ObservableList<Resultado> datos = FXCollections.observableArrayList();

        for (int i = 0; i < exp; i++) {
            datos.add(new Resultado(i + 1, ri[i], x[i]));
        }

        tablaResultados.setItems(datos);

        // Frecuencias
        Map<Integer, Integer> conteo = new HashMap<>();

        for (int valor : x) {
            conteo.put(valor, conteo.getOrDefault(valor, 0) + 1);
        }

        ObservableList<Frecuencia> frec = FXCollections.observableArrayList();

        for (int v : conteo.keySet()) {
            frec.add(new Frecuencia(v, conteo.get(v)));
        }

        tablaFrecuencias.setItems(frec);
    }

    private int[] parseIntArray(String t) {
        String[] p = t.split(",");
        int[] r = new int[p.length];
        for (int i = 0; i < p.length; i++) r[i] = Integer.parseInt(p[i].trim());
        return r;
    }

    private double[] parseDoubleArray(String t) {
        String[] p = t.split(",");
        double[] r = new double[p.length];
        for (int i = 0; i < p.length; i++) r[i] = Double.parseDouble(p[i].trim());
        return r;
    }
}