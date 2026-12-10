package it.unisa.diem.softeng.prenotazioneaule.gui;

import it.unisa.diem.softeng.prenotazioneaule.modello.GrigliaOraria;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * @brief Griglia lunedì-venerdì × fasce 8:30-18:30, usata da Occupazione e da
 * Nuova prenotazione (IU2.3, IU2.4).
 */
public class GrigliaSettimanale extends GridPane {

    private static final String STILE_LIBERA =
            "-fx-border-color: #c9d0d9; -fx-background-color: white; -fx-padding: 4;";
    private static final String STILE_PASSATA =
            "-fx-border-color: #c9d0d9; -fx-background-color: #e4e7eb; -fx-padding: 4;";
    private static final String STILE_OCCUPATA =
            "-fx-border-color: #c9d0d9; -fx-background-color: #f8d7a8; -fx-padding: 4;";
    private static final DateTimeFormatter GIORNO =
            DateTimeFormatter.ofPattern("EEE dd/MM", Locale.ITALIAN);

    private LocalDate lunedi;
    private final Map<String, Label> caselle = new HashMap<>();
    private final Set<String> passate = new HashSet<>();   // caselle già iniziate: grigie
    private BiConsumer<LocalDate, LocalTime> onCasellaCliccata;
    private Runnable onSettimanaCambiata;

    /**
     * @brief Crea la griglia posizionata sulla settimana corrente (IU2.4).
     */
    public GrigliaSettimanale() {
        setHgap(2);
        setVgap(2);
        mostraSettimana(LocalDate.now());
    }

    /**
     * @brief Il lunedì della settimana mostrata.
     * @return la data del lunedì della settimana visualizzata
     */
    public LocalDate getLunedi() {
        return lunedi;
    }

    /**
     * @brief Porta la griglia sulla settimana che contiene il giorno dato (IU2.4).
     * @param giorno un giorno qualsiasi della settimana da visualizzare
     */
    public void mostraSettimana(LocalDate giorno) {
        lunedi = giorno.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        getChildren().clear();
        caselle.clear();
        passate.clear();
        List<LocalDate> giorni = GrigliaOraria.giorniDellaSettimana(lunedi);
        List<LocalTime> orari = GrigliaOraria.orari(); // 8:30, 9:30, ..., 18:30
        for (int c = 0; c < giorni.size(); c++) {
            add(new Label(giorni.get(c).format(GIORNO)), c + 1, 0);
        }
        for (int r = 0; r < orari.size() - 1; r++) { // 10 fasce
            final LocalTime ora = orari.get(r);
            add(new Label(ora + "-" + orari.get(r + 1)), 0, r + 1);
            for (int c = 0; c < giorni.size(); c++) {
                final LocalDate data = giorni.get(c);
                Label casella = new Label();
                casella.setPrefSize(150, 36);
                casella.setWrapText(true);
                if (LocalDateTime.of(data, ora).isBefore(LocalDateTime.now())) {
                    passate.add(chiave(data, ora));
                }
                casella.setStyle(stileBase(chiave(data, ora)));
                casella.setOnMouseClicked(e -> {
                    if (onCasellaCliccata != null) {
                        onCasellaCliccata.accept(data, ora);
                    }
                });
                add(casella, c + 1, r + 1);
                caselle.put(chiave(data, ora), casella);
            }
        }
        if (onSettimanaCambiata != null) {
            onSettimanaCambiata.run(); // chi la usa ricarica le prenotazioni
        }
    }

    /**
     * @brief Pulsante «: settimana precedente (IU2.4).
     */
    public void settimanaPrecedente() {
        mostraSettimana(lunedi.minusWeeks(1));
    }

    /**
     * @brief Pulsante »: settimana successiva (IU2.4).
     */
    public void settimanaSuccessiva() {
        mostraSettimana(lunedi.plusWeeks(1));
    }

    /**
     * @brief Svuota tutte le caselle riportandole allo stile libero.
     */
    public void svuota() {
        for (Map.Entry<String, Label> voce : caselle.entrySet()) {
            voce.getValue().setText("");
            voce.getValue().setStyle(stileBase(voce.getKey()));
        }
    }

    /**
     * @brief Scrive il testo nella casella del giorno e dell'ora; occupata = colorata (IU2.3).
     * @param giorno la data della casella
     * @param inizio l'ora di inizio della fascia
     * @param testo il testo da visualizzare nella casella
     * @param occupata true per colorare la casella come occupata, false come libera
     */
    public void scriviCasella(LocalDate giorno, LocalTime inizio, String testo, boolean occupata) {
        Label casella = caselle.get(chiave(giorno, inizio));
        if (casella != null) { // fuori dalla settimana mostrata: niente
            casella.setText(testo);
            casella.setStyle(occupata ? STILE_OCCUPATA : stileBase(chiave(giorno, inizio)));
        }
    }

    /**
     * @brief Scrive il testo in una casella occupata colorandola con il colore dato,
     * per esempio un colore diverso per ogni docente.
     * @param giorno la data della casella
     * @param inizio l'ora di inizio della fascia
     * @param testo il testo da visualizzare nella casella
     * @param colore il colore di sfondo in formato CSS, per esempio "#cfe3f7"
     */
    public void scriviCasella(LocalDate giorno, LocalTime inizio, String testo, String colore) {
        Label casella = caselle.get(chiave(giorno, inizio));
        if (casella != null) {
            casella.setText(testo);
            casella.setStyle("-fx-border-color: #c9d0d9; -fx-background-color: " + colore + "; -fx-padding: 4;");
        }
    }

    /**
     * @brief Azione da eseguire quando l'operatore clicca una casella (giorno, ora di inizio).
     * @param azione il gestore del clic che riceve data e ora di inizio
     */
    public void setOnCasellaCliccata(BiConsumer<LocalDate, LocalTime> azione) {
        onCasellaCliccata = azione;
    }

    /**
     * @brief Azione da eseguire quando cambia la settimana mostrata.
     * @param azione l'azione da eseguire al cambio settimana
     */
    public void setOnSettimanaCambiata(Runnable azione) {
        onSettimanaCambiata = azione;
    }

    /** @brief Stile di una casella non occupata: grigio se la fascia è già iniziata (ED3.6). */
    private String stileBase(String chiave) {
        return passate.contains(chiave) ? STILE_PASSATA : STILE_LIBERA;
    }

    private static String chiave(LocalDate data, LocalTime ora) {
        return data + " " + ora;
    }
}
