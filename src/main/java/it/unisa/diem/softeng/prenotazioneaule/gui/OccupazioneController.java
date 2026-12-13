/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 *
 * @author paolo
 * @brief Schermata Visualizza occupazione: settimana di un'aula o di un docente
 * (UC18).
 */
public class OccupazioneController implements Aggiornabile {

    private static final StringConverter<Aula> CONVERTITORE_AULA = new StringConverter<Aula>() {
        @Override
        public String toString(Aula a) {
            return a == null ? "" : a.getCodice() + " - " + a.getNome();
        }

        @Override
        public Aula fromString(String testo) {
            return null;                                    // l'aula non si scrive a mano
        }
    };

    @FXML
    private Label titolo;
    @FXML
    private ComboBox<Aula> sceltaAula;
    @FXML
    private DatePicker sceltaData;
    @FXML
    private StackPane contenitoreGriglia;

    private final RicercaDisponibilita ricerca;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private final FinestraPrincipaleController finestra;
    private final GrigliaSettimanale griglia = new GrigliaSettimanale();

    private final Map<String, Prenotazione> occupate = new HashMap<>();
    /** Colori delle prenotazioni: uno per docente, nell'ordine dell'elenco dei docenti. */
    private static final String[] COLORI_DOCENTI = {
        "#f8d7a8", "#cfe3f7", "#d4edda", "#f5c6cb", "#e2d5f1", "#fff3b0", "#c8ece9", "#f1d3c1"};
    private Aula aula;
    private Docente docente;
    /**
     * @brief Crea il controller della schermata di visualizzazione dell'occupazione settimanale.
     * @param ricerca servizio per recuperare l'occupazione di aule e docenti
     * @param gestorePrenotazioni servizio per modificare o cancellare le prenotazioni
     * @param gestoreDocenti servizio per l'elenco dei docenti
     * @param gestoreAule servizio per l'elenco delle aule
     * @param finestra controller della finestra principale per la navigazione
     */
    public OccupazioneController(RicercaDisponibilita ricerca, GestorePrenotazioni gestorePrenotazioni,
            GestoreDocenti gestoreDocenti, GestoreAule gestoreAule, FinestraPrincipaleController finestra) {
        this.ricerca = ricerca;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
        this.finestra = finestra;

    }

    @FXML
    private void initialize() {
        contenitoreGriglia.getChildren().add(griglia);
        griglia.setOnCasellaCliccata(this::casellaCliccata);
        griglia.setOnSettimanaCambiata(this::aggiorna);
        sceltaAula.getItems().setAll(gestoreAule.elenco());
        sceltaAula.setConverter(CONVERTITORE_AULA);
        sceltaAula.setOnAction(e -> mostraAula(sceltaAula.getValue()));
    }

    @FXML
    private void settimanaPrecedente() {
        griglia.settimanaPrecedente();
    }

    @FXML
    private void settimanaSuccessiva() {
        griglia.settimanaSuccessiva();
    }

    @FXML
    private void vaiAllaData() {
        if (sceltaData.getValue() != null) {
            griglia.mostraSettimana(sceltaData.getValue());
        }
    }

    /**
     * @brief Mostra l'occupazione settimanale di un'aula (FI1.6, FI3.11).
     */
    public void mostraAula(Aula aula) {
        this.aula = aula;
        this.docente = null;
        titolo.setText("Occupazione aula " + aula.getCodice());
        griglia.mostraSettimana(LocalDate.now());

    }

    /**
     * @brief Mostra l'occupazione settimanale di un docente (IU1.3, FI3.11).
     */
    public void mostraDocente(Docente docente) {
        this.docente = docente;
        this.aula = null;
        titolo.setText("Occupazione di " + docente.getNomeCompleto());
        sceltaAula.setVisible(false);                       // la tendina delle aule non serve
        griglia.mostraSettimana(LocalDate.now());

    }

    /**
     * @brief Ricarica le prenotazioni della settimana mostrata.
     */
    @Override
    public void aggiorna() {
        griglia.svuota();
        occupate.clear();
        if (aula == null && docente == null) {
            return;
        }
        List<Docente> docenti = gestoreDocenti.elenco();
        List<Prenotazione> settimana = aula != null
                ? ricerca.prenotazioniAula(aula, griglia.getLunedi())
                : ricerca.prenotazioniDocente(docente, griglia.getLunedi());
        for (Prenotazione p : settimana) {
            FasciaOraria f = p.getFascia();
            for (LocalTime ora = f.getInizio(); ora.isBefore(f.getFine()); ora = ora.plusHours(1)) {
                String colore = COLORI_DOCENTI[Math.max(0, docenti.indexOf(p.getDocente())) % COLORI_DOCENTI.length];
                griglia.scriviCasella(f.getData(), ora, testo(p), colore);
                occupate.put(f.getData() + " " + ora, p);
            }
        }

    }

    /**
     * @brief Testo della casella: per un'aula chi la usa, per un docente dove
     * si trova.
     */
    private String testo(Prenotazione p) {
        return aula != null
                ? p.getDocente().getCognome() + " · " + p.getDenominazione()
                : p.getAula().getCodice() + " · " + p.getDenominazione();
    }

    /**
     * @brief Casella libera e non passata: apre Nuova prenotazione con la
     * fascia già scelta (FI3.17); casella occupata: chiede se modificare o
     * cancellare la prenotazione (FI3.18).
     * @param giorno la data della casella cliccata
     * @param inizio l'ora di inizio della casella cliccata
     */
    private void casellaCliccata(LocalDate giorno, LocalTime inizio) {
        Prenotazione p = occupate.get(giorno + " " + inizio);
        if (p == null) {                                                    // casella libera
            if (!LocalDateTime.of(giorno, inizio).isBefore(LocalDateTime.now())) {
                NuovaPrenotazioneController nuova = finestra.apri("NuovaPrenotazione.fxml");
                nuova.preimposta(new FasciaOraria(giorno, inizio, inizio.plusHours(1)), docente);
            } else {
                Dialoghi.info("Non è possibile prenotare una fascia già passata"); // ED3.6
            }
            return;
        }
        ButtonType modifica = new ButtonType("Modifica");
        ButtonType cancella = new ButtonType("Cancella");
        Optional<ButtonType> scelta = Dialoghi.stile(new Alert(Alert.AlertType.CONFIRMATION, p.toString(),
                modifica, cancella, ButtonType.CANCEL)).showAndWait();
        if (scelta.isPresent() && scelta.get() == modifica) {
            apriModulo(p);                                                  // UC14
        } else if (scelta.isPresent() && scelta.get() == cancella) {
            cancella(p);
        }
        aggiorna();
    }

    /**
     * @brief Cancella la prenotazione dopo conferma (FI3.12); se fa parte di
     * una serie, chiede se cancellare solo questa o tutte le occorrenze da
     * questa data in poi (FI3.13).
     * @param p la prenotazione da cancellare
     */
    private void cancella(Prenotazione p) {
        if (!p.isRicorrente()) {
            if (Dialoghi.conferma("Cancellare la prenotazione " + p + "?")) {
                gestorePrenotazioni.cancella(p);
            }
            return;
        }
        ButtonType soloQuesta = new ButtonType("Solo questa");
        ButtonType daQui = new ButtonType("Da questa data in poi");
        Optional<ButtonType> scelta = Dialoghi.stile(new Alert(Alert.AlertType.CONFIRMATION,
                "La prenotazione fa parte di una serie.", soloQuesta, daQui,
                ButtonType.CANCEL)).showAndWait();
        if (scelta.isPresent() && scelta.get() == soloQuesta) {
            gestorePrenotazioni.cancella(p);
        } else if (scelta.isPresent() && scelta.get() == daQui) {
            gestorePrenotazioni.cancellaOccorrenzeDa(p.getSerie(), p.getFascia().getData());
        }
    }

    /**
     * @brief Apre il modulo di prenotazione in sovrimpressione per modificare p
     * (UC14, IU2.5).
     * @param p la prenotazione da modificare
     */
    private void apriModulo(Prenotazione p) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModuloPrenotazione.fxml"));
            loader.setControllerFactory(tipo -> new ModuloPrenotazioneController(
                    gestorePrenotazioni, gestoreDocenti, gestoreAule));
            Parent vista = loader.load();
            ModuloPrenotazioneController modulo = loader.getController();
            modulo.precompila(p);
            Stage modale = new Stage();
            modale.initOwner(contenitoreGriglia.getScene().getWindow());
            modale.initModality(Modality.WINDOW_MODAL);
            Scene scena = new Scene(vista);
            App.applicaStile(scena);
            modale.setScene(scena);
            modale.showAndWait();
        } catch (IOException e) {
            throw new IllegalStateException("Modulo di prenotazione non trovato", e);
        }
    }
}