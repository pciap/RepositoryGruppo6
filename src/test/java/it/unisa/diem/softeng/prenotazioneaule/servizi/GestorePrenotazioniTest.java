package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.SerieRicorrente;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestorePrenotazioniTest {

    // Lunedì 1 marzo 2027, ore 8:00 (Europe/Rome)
    private final Clock orologio = Clock.fixed(
            Instant.parse("2027-03-01T07:00:00Z"), ZoneId.of("Europe/Rome"));
    private final Aula p3 = new Aula("P3", "Aula P3", "E", 1, 120);
    private final Aula p4 = new Aula("P4", "Aula P4", "E", 1, 80);
    private final Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    private final Docente bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");

    private Archivio archivio;
    private GestorePrenotazioni gestore;

    @BeforeEach
    public void prepara() {
        archivio = new Archivio();
        gestore = new GestorePrenotazioni(archivio, new VerificaPrenotazioni(archivio, orologio));
    }

    @Test
    public void testInserisciRicorrenteDataFineNonSuccessiva() {
        Prenotazione prima = prenotazione(p3, rossi, 8, 9);

        assertThrows(OperazioneNonValidaException.class, () ->
                gestore.inserisciRicorrente(Collections.singletonList(prima),
                        LocalDate.of(2027, 3, 1)));
        assertThrows(OperazioneNonValidaException.class, () ->
                gestore.inserisciRicorrente(Collections.singletonList(prima),
                        LocalDate.of(2027, 3, 8)));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCancellaSingolaPrenotazione() {
        Prenotazione p1 = prenotazione(p3, rossi, 1, 9);
        Prenotazione p2 = prenotazione(p4, bianchi, 2, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        archivio.segnaSalvato();

        gestore.cancella(p1);

        assertEquals(Collections.singletonList(p2), archivio.getPrenotazioni());
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testOccorrenzeDaFiltraEOrdina() {
        SerieRicorrente serie = new SerieRicorrente(
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 22));
        Prenotazione occ1 = prenotazione(p3, rossi, 1, 9, serie);
        Prenotazione occ2 = prenotazione(p3, rossi, 8, 9, serie);
        Prenotazione occ3 = prenotazione(p3, rossi, 15, 9, serie);
        Prenotazione occ4 = prenotazione(p3, rossi, 22, 9, serie);
        Prenotazione altra = prenotazione(p4, bianchi, 15, 11);
        // Inserite in ordine sparso per verificare l'ordinamento cronologico
        archivio.aggiungiPrenotazioni(Arrays.asList(occ4, occ1, altra, occ3, occ2));

        List<Prenotazione> daQuindici = gestore.occorrenzeDa(serie, LocalDate.of(2027, 3, 15));

        assertEquals(Arrays.asList(occ3, occ4), daQuindici);
    }

    @Test
    public void testCancellaOccorrenzeDa() {
        SerieRicorrente serie = new SerieRicorrente(
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 22));
        Prenotazione occ1 = prenotazione(p3, rossi, 1, 9, serie);
        Prenotazione occ2 = prenotazione(p3, rossi, 8, 9, serie);
        Prenotazione occ3 = prenotazione(p3, rossi, 15, 9, serie);
        Prenotazione occ4 = prenotazione(p3, rossi, 22, 9, serie);
        Prenotazione singola = prenotazione(p4, bianchi, 22, 11);
        archivio.aggiungiPrenotazioni(Arrays.asList(occ1, occ2, occ3, occ4, singola));
        archivio.segnaSalvato();

        gestore.cancellaOccorrenzeDa(serie, LocalDate.of(2027, 3, 15));

        assertEquals(Arrays.asList(occ1, occ2, singola), archivio.getPrenotazioni());
        assertTrue(archivio.isModificato());
    }

    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora) {
        return prenotazione(aula, docente, giorno, ora, null);
    }

    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora,
            SerieRicorrente serie) {
        FasciaOraria fascia = new FasciaOraria(LocalDate.of(2027, 3, giorno),
                LocalTime.of(ora, 30), LocalTime.of(ora + 1, 30));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                fascia, serie);
    }
}
