package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.servizi.FiltroAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreAule;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestoreDocenti;
import it.unisa.diem.softeng.prenotazioneaule.servizi.GestorePrenotazioni;
import it.unisa.diem.softeng.prenotazioneaule.servizi.RicercaDisponibilita;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * @brief Schermata Nuova prenotazione: fasce dalla griglia, aule libere,
 *        scelta dell'aula (UC9).
 * @author paolo
 */
public class NuovaPrenotazioneController {

    private static final StringConverter<Aula> CONVERTITORE_AULA = new StringConverter<Aula>() {
        @Override
        public String toString(Aula a) {
            return a == null ? "" : a.getCodice() + " - " + a.getNome();
        }

        @Override
        public Aula fromString(String testo) {
            return null; // non si scrive a mano
        }
    };

    @FXML private TextField campoTesto, campoEdificio, campoPiano, campoCapienza;
    @FXML private CheckBox ricorrente;
    @FXML private DatePicker dataTermine;
    @FXML private StackPane contenitoreGriglia;
    @FXML private VBox risultati;

    private final RicercaDisponibilita ricerca;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final GestoreDocenti gestoreDocenti;
    private final GestoreAule gestoreAule;
    private final GrigliaSettimanale griglia = new GrigliaSettimanale();
    private final TreeSet<LocalDateTime> selezionate = new TreeSet<>();
    private final List<FasciaOraria> fasceScelte = new ArrayList<>();
    private final Map<FasciaOraria, Aula> auleScelte = new LinkedHashMap<>();
    private Docente docenteProposto;
    /**
     * @brief Crea il controller della schermata di ricerca aule libere e nuova prenotazione.
     * @param ricerca servizio per cercare le aule libere
     * @param gestorePrenotazioni servizio per registrare le nuove prenotazioni
     * @param gestoreDocenti servizio per gestire i docenti dal modulo di prenotazione
     * @param gestoreAule servizio per ottenere le aule disponibili
     */
    public NuovaPrenotazioneController(RicercaDisponibilita ricerca, GestorePrenotazioni gestorePrenotazioni,
            GestoreDocenti gestoreDocenti, GestoreAule gestoreAule) {
        this.ricerca = ricerca;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreDocenti = gestoreDocenti;
        this.gestoreAule = gestoreAule;
    }

    @FXML
    private void initialize() {
        contenitoreGriglia.getChildren().add(griglia);
        griglia.setOnCasellaCliccata(this::casellaCliccata);
        griglia.setOnSettimanaCambiata(this::ridisegnaSelezione);
        dataTermine.valueProperty().addListener((valore, prima, dopo) -> dimenticaAule());
    }

    @FXML
    private void settimanaPrecedente() {
        griglia.settimanaPrecedente();
    }

    @FXML
    private void settimanaSuccessiva() {
        griglia.settimanaSuccessiva();
    }

    /** @brief Arrivando dall'occupazione di un docente: fascia già selezionata e docente già scelto (FI3.17). */
    public void preimposta(FasciaOraria fascia, Docente docente) {
        for (LocalTime ora = fascia.getInizio(); ora.isBefore(fascia.getFine()); ora = ora.plusHours(1)) {
            selezionate.add(LocalDateTime.of(fascia.getData(), ora));
        }
        docenteProposto = docente;
        ricalcolaFasce();
        griglia.mostraSettimana(fascia.getData()); // ridisegna anche la selezione
    }

    /** @brief Seleziona o deseleziona una casella; caselle consecutive formano una fascia (IU2.6). */
    private void casellaCliccata(LocalDate giorno, LocalTime inizio) {
        LocalDateTime casella = LocalDateTime.of(giorno, inizio);
        if (casella.isBefore(LocalDateTime.now())) {
            Dialoghi.info("Non è possibile prenotare una fascia già passata"); // ED3.6
            return; // IU2.4: le fasce passate non si scelgono
        }
        if (!selezionate.remove(casella)) { // c'era: tolta; non c'era: aggiunta
            selezionate.add(casella);
        }
        ricalcolaFasce();
        ridisegnaSelezione();
        risultati.getChildren().clear(); // le aule trovate prima non valgono più
        auleScelte.clear();
    }

    private void ricalcolaFasce() { // caselle consecutive = una sola fascia
        fasceScelte.clear();
        LocalDateTime inizio = null;
        LocalDateTime ultima = null;
        for (LocalDateTime c : selezionate) {
            if (ultima == null || !c.equals(ultima.plusHours(1))) {
                aggiungiFascia(inizio, ultima);
                inizio = c;
            }
            ultima = c;
        }
        aggiungiFascia(inizio, ultima);
    }

    private void aggiungiFascia(LocalDateTime inizio, LocalDateTime ultima) {
        if (inizio != null) {
            fasceScelte.add(new FasciaOraria(inizio.toLocalDate(), inizio.toLocalTime(),
                    ultima.toLocalTime().plusHours(1)));
        }
    }

    private void ridisegnaSelezione() {
        griglia.svuota();
        for (LocalDateTime c : selezionate) {
            griglia.scriviCasella(c.toLocalDate(), c.toLocalTime(), "scelta", true);
        }
    }

    /**
     * @brief Casella "Ricorrente": il calendario del termine si usa solo per le prenotazioni
     * ricorrenti (FI3.5, ED3.7); togliendo la spunta il termine si cancella.
     */
    @FXML
    private void ricorrenteCambiato() {
        dataTermine.setDisable(!ricorrente.isSelected());
        if (!ricorrente.isSelected()) {
            dataTermine.setValue(null);
        }
        dimenticaAule();
    }

    /** @brief Le aule trovate valgono solo per le scelte fatte prima: si devono cercare di nuovo. */
    private void dimenticaAule() {
        risultati.getChildren().clear();
        auleScelte.clear();
    }

    /** @brief Cerca le aule libere per ogni fascia scelta, con data di termine e filtri (FI3.1, FI3.2). */
    @FXML
    private void cerca() {
        if (fasceScelte.isEmpty()) {
            Dialoghi.info("Scegli almeno una fascia nella griglia");
            return;
        }
        FiltroAule filtro;
        try {
            String piano = campoPiano.getText().trim();
            String capienza = campoCapienza.getText().trim();
            filtro = new FiltroAule(campoTesto.getText(), campoEdificio.getText(),
                    piano.isEmpty() ? null : Integer.valueOf(piano),
                    capienza.isEmpty() ? 0 : Integer.parseInt(capienza));
        } catch (NumberFormatException e) {
            Dialoghi.errore("Piano e capienza minima devono essere numeri interi");
            return;
        }
        if (ricorrente.isSelected() && dataTermine.getValue() == null) {
            Dialoghi.errore("Scegli la data di termine della ricorrenza");
            return;
        }
        LocalDate dataFine = dataTermine.getValue();
        LocalDate ultimaData = fasceScelte.get(fasceScelte.size() - 1).getData();
        if (dataFine != null && !dataFine.isAfter(ultimaData)) {
            Dialoghi.errore("La data di termine deve essere successiva al " + ultimaData.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))); // ED3.7
            return;
        }
        risultati.getChildren().clear();
        auleScelte.clear();
        Map<FasciaOraria, List<Aula>> libere = ricerca.auleLibere(fasceScelte, dataFine, filtro);
        for (Map.Entry<FasciaOraria, List<Aula>> voce : libere.entrySet()) {
            FasciaOraria fascia = voce.getKey();
            risultati.getChildren().add(new Label(fascia.toString()));
            if (voce.getValue().isEmpty()) {
                risultati.getChildren().add(new Label("Nessuna aula libera")); // IU3.3
                continue;
            }
            ComboBox<Aula> scelta = new ComboBox<>();
            scelta.getItems().setAll(voce.getValue());
            scelta.setConverter(CONVERTITORE_AULA);
            scelta.setOnAction(e -> scegliAula(fascia, scelta.getValue()));
            risultati.getChildren().add(scelta);
        }
    }

    /** @brief Sceglie l'aula per una fascia, anche diversa da quella delle altre (FI3.3, FI3.19). */
    private void scegliAula(FasciaOraria fascia, Aula aula) {
        auleScelte.put(fascia, aula);
    }

    /** @brief Apre il modulo della prenotazione con fasce, aule e data di termine (UC10). */
    @FXML
    private void prenota() {
        if (fasceScelte.isEmpty() || !auleScelte.keySet().containsAll(fasceScelte)) {
            Dialoghi.info("Scegli un'aula per ogni fascia");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModuloPrenotazione.fxml"));
            loader.setControllerFactory(tipo -> new ModuloPrenotazioneController(
                    gestorePrenotazioni, gestoreDocenti, gestoreAule));
            Parent vista = loader.load();
            ModuloPrenotazioneController modulo = loader.getController();
            modulo.precompila(new LinkedHashMap<>(auleScelte), dataTermine.getValue());
            modulo.proponiDocente(docenteProposto);
            Stage modale = new Stage();
            modale.setTitle("Nuova prenotazione");
            modale.initOwner(risultati.getScene().getWindow());
            modale.initModality(Modality.WINDOW_MODAL); // IU2.5
            Scene scena = new Scene(vista);
            App.applicaStile(scena);
            modale.setScene(scena);
            modale.showAndWait();
            if (modulo.isConfermato()) { // si ricomincia da capo
                selezionate.clear();
                fasceScelte.clear();
                auleScelte.clear();
                risultati.getChildren().clear();
                ridisegnaSelezione();
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}