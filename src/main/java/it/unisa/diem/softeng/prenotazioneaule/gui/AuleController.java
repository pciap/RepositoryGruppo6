/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.servizi.FiltroAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @author paolo
 * @brief Schermata Gestisci aule: elenco, ricerca, nuova, modifica, cancella (UC1-UC4).
 */
public class AuleController implements Aggiornabile {

    @FXML private TextField campoTesto;
    @FXML private TextField campoEdificio;
    @FXML private TextField campoPiano;
    @FXML private TextField campoCapienza;
    @FXML private TableView<Aula> tabella;
    @FXML private TableColumn<Aula, String> colonnaCodice;
    @FXML private TableColumn<Aula, String> colonnaNome;
    @FXML private TableColumn<Aula, String> colonnaEdificio;
    @FXML private TableColumn<Aula, Integer> colonnaPiano;
    @FXML private TableColumn<Aula, Integer> colonnaCapienza;

    private final GestoreAule gestoreAule;
    private final FinestraPrincipaleController finestra;
    private final ObservableList<Aula> aule = FXCollections.observableArrayList();

    /**
     * @brief Crea il controller della schermata aule.
     * @param gestoreAule servizio per la gestione delle aule
     * @param finestra controller della finestra principale per la navigazione
     */
    public AuleController(GestoreAule gestoreAule, FinestraPrincipaleController finestra) {
        this.gestoreAule = gestoreAule;
        this.finestra = finestra;
    }

    /**
     * @brief Inizializza le colonne della tabella e il messaggio per elenco vuoto (IU3.3).
     */
    @FXML
    private void initialize() {
        colonnaCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colonnaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colonnaPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colonnaCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        tabella.setItems(aule);
        tabella.setPlaceholder(new Label("Nessuna aula trovata"));
    }

    /**
     * @brief Ricarica l'elenco delle aule, ordinato per codice (FI1.4).
     */
    @Override
    public void aggiorna() {
        aule.setAll(gestoreAule.elenco());
    }

    /**
     * @brief Svuota i criteri di ricerca e mostra di nuovo tutte le aule (FI1.4).
     */
    @FXML
    private void mostraTutte() {
        campoTesto.clear();
        campoEdificio.clear();
        campoPiano.clear();
        campoCapienza.clear();
        aggiorna();
    }

    /**
     * @brief Applica i criteri di ricerca inseriti (FI1.5).
     */
    @FXML
    private void cerca() {
        try {
            String piano = campoPiano.getText().trim();
            String capienza = campoCapienza.getText().trim();
            FiltroAule filtro = new FiltroAule(
                    campoTesto.getText(),
                    campoEdificio.getText(),
                    piano.isEmpty() ? null : Integer.valueOf(piano),
                    capienza.isEmpty() ? 0 : Integer.parseInt(capienza));
            aule.setAll(gestoreAule.cerca(filtro));
        } catch (NumberFormatException e) {
            Dialoghi.errore("Piano e capienza minima devono essere numeri interi");
        }
    }

    /**
     * @brief Apre il modulo per una nuova aula (UC1).
     */
    @FXML
    private void nuova() {
        apriModulo(null);
    }

    /**
     * @brief Apre il modulo con i dati dell'aula selezionata (UC2).
     */
    @FXML
    private void modifica() {
        Aula aula = selezionata();
        if (aula != null) {
            apriModulo(aula);
        }
    }

    /**
     * @brief Chiede conferma con il numero di prenotazioni e cancella l'aula (UC3, IU3.2).
     */
    @FXML
    private void cancella() {
        Aula aula = selezionata();
        if (aula == null) {
            return;
        }
        int n = gestoreAule.contaPrenotazioni(aula);
        if (Dialoghi.conferma("Cancellare l'aula " + aula.getCodice()
                + " e le sue " + n + " prenotazioni?")) {
            gestoreAule.cancella(aula);
            aggiorna();
        }
    }

    /**
     * @brief Apre l'occupazione settimanale dell'aula selezionata (FI1.6).
     */
    @FXML
    private void apriOccupazione() {
        Aula aula = selezionata();
        if (aula != null) {
            OccupazioneController occupazione = finestra.apri("Occupazione.fxml");
            occupazione.mostraAula(aula);
        }
    }

    private Aula selezionata() {
        Aula aula = tabella.getSelectionModel().getSelectedItem();
        if (aula == null) {
            Dialoghi.info("Seleziona un'aula nella tabella");
        }
        return aula;
    }

    private void apriModulo(Aula aula) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModuloAula.fxml"));
            loader.setControllerFactory(tipo -> new ModuloAulaController(gestoreAule));
            Parent vista = loader.load();
            if (aula != null) {
                ModuloAulaController modulo = loader.getController();
                modulo.precompila(aula);
            }
            Stage modale = new Stage();
            modale.setTitle(aula == null ? "Nuova aula" : "Modifica aula");
            modale.initOwner(tabella.getScene().getWindow());
            modale.initModality(Modality.WINDOW_MODAL);
            Scene scena = new Scene(vista);
            App.applicaStile(scena);
            modale.setScene(scena);
            modale.showAndWait();
            aggiorna();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}