/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 *
 * @author paolo
 * @brief Schermata Gestisci docenti: elenco, ricerca, nuovo, modifica, cancella
 * (UC5-UC8).
 */
public class DocentiController implements Aggiornabile {

    @FXML
    private TextField campoRicerca;
    @FXML
    private TableView<Docente> tabella;
    @FXML
    private TableColumn<Docente, String> colonnaEmail, colonnaCognome, colonnaNome;

    private final GestoreDocenti gestoreDocenti;
    private final FinestraPrincipaleController finestra;
    private final ObservableList<Docente> docenti = FXCollections.observableArrayList();
    /**
     * @brief Crea il controller della schermata di gestione docenti.
     * @param gestoreDocenti servizio per le operazioni sui docenti
     * @param finestra controller della finestra principale per la navigazione
     */
    public DocentiController(GestoreDocenti gestoreDocenti, FinestraPrincipaleController finestra) {
        this.gestoreDocenti = gestoreDocenti;
        this.finestra = finestra;
    }

    @FXML
    private void initialize() {
        colonnaEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colonnaCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colonnaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        tabella.setItems(docenti);
        tabella.setPlaceholder(new Label("Nessun docente trovato"));
    }

    /**
     * @brief Ricarica l'elenco dei docenti, per cognome e nome (FI2.4).
     */
    @Override
    public void aggiorna() {
        docenti.setAll(gestoreDocenti.elenco());
    }

    /**
     * @brief Svuota il campo di ricerca e mostra di nuovo tutti i docenti (FI2.4).
     */
    @FXML
    private void mostraTutti() {
        campoRicerca.clear();
        aggiorna();
    }

    /**
     * @brief Cerca per cognome o e-mail (FI2.5).
     */
    @FXML
    private void cerca() {
        docenti.setAll(gestoreDocenti.cerca(campoRicerca.getText()));
    }

    /**
     * @brief Apre il modulo per un nuovo docente (UC5).
     */
    @FXML
    private void nuovo() {
        apriModulo(null);
    }

    /**
     * @brief Apre il modulo con i dati del docente selezionato (UC6).
     */
    @FXML
    private void modifica() {
        Docente docente = selezionato();
        if (docente != null) {
            apriModulo(docente);
        }
    }

    /**
     * @brief Chiede conferma con il numero di prenotazioni e cancella il
     * docente (UC7, IU3.2).
     */
    @FXML
    private void cancella() {
        Docente docente = selezionato();
        if (docente == null) {
            return;
        }
        int n = gestoreDocenti.contaPrenotazioni(docente);
        if (Dialoghi.conferma("Cancellare " + docente.getNomeCompleto()
                + " e le sue " + n + " prenotazioni?")) {
            gestoreDocenti.cancella(docente);
            aggiorna();
        }
    }

    /**
     * @brief Apre l'occupazione settimanale del docente selezionato (IU1.3).
     */
    @FXML
    private void apriOccupazione() {
        Docente docente = selezionato();
        if (docente != null) {
            OccupazioneController occupazione = finestra.apri("Occupazione.fxml");
            occupazione.mostraDocente(docente);
        }
    }

    private Docente selezionato() {
        Docente docente = tabella.getSelectionModel().getSelectedItem();
        if (docente == null) {
            Dialoghi.info("Seleziona un docente nella tabella");
        }
        return docente;
    }

    private void apriModulo(Docente docente) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModuloDocente.fxml"));
            loader.setControllerFactory(tipo -> new ModuloDocenteController(gestoreDocenti));
            Parent vista = loader.load();
            if (docente != null) {
                ModuloDocenteController modulo = loader.getController();
                modulo.precompila(docente);
            }
            Stage modale = new Stage();
            modale.setTitle(docente == null ? "Nuovo docente" : "Modifica docente");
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