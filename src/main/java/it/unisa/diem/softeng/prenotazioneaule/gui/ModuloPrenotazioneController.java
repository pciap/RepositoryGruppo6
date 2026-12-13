/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import java.time.LocalDate;
import java.util.Map;
import javafx.fxml.FXML;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.LocalTime;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import java.time.format.DateTimeFormatter;
import javafx.util.StringConverter;
import it.unisa.diem.softeng.prenotazioneaule.modello.GrigliaOraria;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import it.unisa.diem.softeng.prenotazioneaule.servizi.ConflittoException;
import it.unisa.diem.softeng.prenotazioneaule.servizi.OperazioneNonValidaException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.SelectionMode;

/**
 *
 * @author paolo
 * @brief Modulo della prenotazione, in sovrimpressione: nuova o modifica (UC10,
 * UC14, IU2.5).
 */
public class ModuloPrenotazioneController {

    @FXML
    private Label riepilogo, messaggio;
    @FXML
    private ComboBox<Docente> sceltaDocente;
    @FXML
    private ComboBox<TipoAttivita> sceltaTipo;
    @FXML
    private TextField campoDenominazione;
    @FXML
    private VBox campiModifica;
    @FXML
    private ComboBox<Aula> sceltaAula;
    @FXML
    private DatePicker sceltaData;
    @FXML
    private ComboBox<LocalTime> sceltaInizio, sceltaFine;
    @FXML
    private ListView<Prenotazione> conflitti;

    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private Prenotazione daModificare;   // null = nuova prenotazione
    private Map<FasciaOraria, Aula> scelte;
    private LocalDate dataFine;
    private boolean confermato = false;
    private static final StringConverter<Aula> CONVERTITORE_AULA = new StringConverter<Aula>() {

        @Override
        public String toString(Aula a) {
            return a == null ? "" : a.getCodice() + " - " + a.getNome();
        }

        @Override
        public Aula fromString(String testo) {
            return null;
        }
    };
    /**
     * @brief Crea il controller del modulo di inserimento e modifica prenotazione.
     * @param gestorePrenotazioni servizio per inserire o modificare le prenotazioni
     * @param gestoreDocenti servizio per gestire l'elenco dei docenti
     * @param gestoreAule servizio per gestire l'elenco delle aule
     */
    public ModuloPrenotazioneController(GestorePrenotazioni gestorePrenotazioni, GestoreDocenti gestoreDocenti,
            GestoreAule gestoreAule) {
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
    }

    @FXML
    private void initialize() {
        sceltaDocente.getItems().setAll(gestoreDocenti.elenco());

        sceltaDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente d) {
                return d == null ? "" : d.getNomeCompleto();
            }

            @Override
            public Docente fromString(String testo) {
                return null;
            }
        });

        sceltaTipo.getItems().setAll(TipoAttivita.values());
        sceltaAula.getItems().setAll(gestoreAule.elenco());
        sceltaAula.setConverter(CONVERTITORE_AULA);
        sceltaInizio.getItems().setAll(GrigliaOraria.orari());
        sceltaFine.getItems().setAll(GrigliaOraria.orari());

        campiModifica.setVisible(false);
        campiModifica.setManaged(false);
        conflitti.setVisible(false);
    }

    /**
     * @brief Nuova prenotazione: un'aula per ogni fascia; dataFine null =
     * singola (UC10).
     */
    public void precompila(Map<FasciaOraria, Aula> scelte, LocalDate dataFine) {
        this.scelte = scelte;
        this.dataFine = dataFine;

        StringBuilder testo = new StringBuilder();

        for (Map.Entry<FasciaOraria, Aula> voce : scelte.entrySet()) {
            testo.append(voce.getKey())
                    .append(" aula ")
                    .append(voce.getValue().getCodice())
                    .append('\n');
        }

        if (dataFine != null) {
            testo.append("Ogni settimana fino al ")
                    .append(dataFine.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }

        riepilogo.setText(testo.toString());
    }

    /**
     * @brief Modifica: riempie il modulo con i dati della prenotazione (UC14).
     */
    public void precompila(Prenotazione p) {
        daModificare = p;
        riepilogo.setText("Modifica di: " + p);
        sceltaDocente.setValue(p.getDocente());
        sceltaTipo.setValue(p.getTipo());
        campoDenominazione.setText(p.getDenominazione());
        sceltaAula.setValue(p.getAula());
        sceltaData.setValue(p.getFascia().getData());
        sceltaInizio.setValue(p.getFascia().getInizio());
        sceltaFine.setValue(p.getFascia().getFine());
        campiModifica.setVisible(true);
        campiModifica.setManaged(true);
    }
    /**
     * @brief Preseleziona il docente indicato nel modulo della prenotazione.
     * @param docente il docente da proporre
     */
    public void proponiDocente(Docente docente) {
        if (docente != null) {
            sceltaDocente.setValue(docente);
        }
    }
    /**
     * @brief Indica se l'operatore ha confermato il modulo della prenotazione.
     * @return true se l'operazione è stata confermata, false se è stata annullata
     */
    public boolean isConfermato() {
        return confermato;
    }

    /**
     * @brief Apre il modulo docente per un docente non ancora in archivio
     * (FI3.14).
     */
    @FXML
    private void nuovoDocente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModuloDocente.fxml"));
            loader.setControllerFactory(tipo -> new ModuloDocenteController(gestoreDocenti));

            Parent vista = loader.load();
            ModuloDocenteController modulo = loader.getController();

            Stage modale = new Stage();
            modale.initOwner(messaggio.getScene().getWindow());
            modale.initModality(Modality.WINDOW_MODAL);
            Scene scena = new Scene(vista);
            App.applicaStile(scena);
            modale.setScene(scena);
            modale.showAndWait();

            if (modulo.getDocente() != null) {
                sceltaDocente.getItems().setAll(gestoreDocenti.elenco());
                sceltaDocente.setValue(modulo.getDocente());
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @FXML
    private void annulla() {
        chiudi();
    }

    private void chiudi() {
        ((Stage) messaggio.getScene().getWindow()).close();
    }

    /**
     * @brief Conferma; se rifiutata mostra la regola violata o le prenotazioni
     * in conflitto (FI3.9).
     */
    @FXML
    private void conferma() {
        try {
            if (daModificare == null) {
                inserisci();
            } else {
                modifica();
            }

            confermato = true;
            chiudi();

        } catch (ConflittoException e) {
            conflitti.getItems().setAll(e.getConflitti());
            conflitti.setVisible(true);
            messaggio.setText(e.getMessage());

        } catch (OperazioneNonValidaException | IllegalArgumentException e) {
            messaggio.setText(e.getMessage());
        }
    }

    private void inserisci() throws OperazioneNonValidaException {
        List<Prenotazione> prime = new ArrayList<>();

        for (Map.Entry<FasciaOraria, Aula> voce : scelte.entrySet()) {
            prime.add(new Prenotazione(
                    voce.getValue(),
                    sceltaDocente.getValue(),
                    sceltaTipo.getValue(),
                    campoDenominazione.getText(),
                    voce.getKey(),
                    null));
        }

        if (dataFine == null) {
            gestorePrenotazioni.inserisci(prime);
        } else {
            gestorePrenotazioni.inserisciRicorrente(prime, dataFine);
        }
    }

    private void modifica() throws OperazioneNonValidaException {
        FasciaOraria fascia = new FasciaOraria(
                sceltaData.getValue(),
                sceltaInizio.getValue(),
                sceltaFine.getValue());

        Prenotazione nuova = new Prenotazione(
                sceltaAula.getValue(),
                sceltaDocente.getValue(),
                sceltaTipo.getValue(),
                campoDenominazione.getText(),
                fascia,
                daModificare.getSerie());

        if (!daModificare.isRicorrente()) {
            gestorePrenotazioni.modifica(daModificare, nuova);
            return;
        }

        ButtonType soloQuesta = new ButtonType("Solo questa");
        ButtonType piuGiorni = new ButtonType("Più giorni della serie");

        Optional<ButtonType> scelta = Dialoghi.stile(new Alert(
                Alert.AlertType.CONFIRMATION,
                "La prenotazione fa parte di una serie.",
                soloQuesta, piuGiorni,
                ButtonType.CANCEL)).showAndWait();

        if (scelta.isPresent() && scelta.get() == soloQuesta) {
            gestorePrenotazioni.modifica(daModificare, nuova);
        } else if (scelta.isPresent() && scelta.get() == piuGiorni) {
            gestorePrenotazioni.modificaOccorrenze(scegliOccorrenze(), nuova);
        } else {
            throw new OperazioneNonValidaException("Modifica annullata");
        }
    }

    private List<Prenotazione> scegliOccorrenze() throws OperazioneNonValidaException {
        ListView<Prenotazione> elenco = new ListView<>();

        elenco.getItems().setAll(
                gestorePrenotazioni.occorrenzeDa(
                        daModificare.getSerie(), LocalDate.now()));

        elenco.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Alert finestra = Dialoghi.stile(new Alert(Alert.AlertType.CONFIRMATION));
        finestra.setHeaderText("Scegli i giorni da modificare (Ctrl+clic)");
        finestra.getDialogPane().setContent(elenco);

        Optional<ButtonType> scelta = finestra.showAndWait();

        List<Prenotazione> giorni = new ArrayList<>(
                elenco.getSelectionModel().getSelectedItems());

        if (!scelta.isPresent() || scelta.get() != ButtonType.OK || giorni.isEmpty()) {
            throw new OperazioneNonValidaException("Nessun giorno scelto");
        }

        return giorni;
    }
}