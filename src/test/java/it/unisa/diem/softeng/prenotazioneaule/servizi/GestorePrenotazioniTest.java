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
    public void testInserisciPiuFasceValide() throws Exception {
        archivio.segnaSalvato();
        Prenotazione p1 = prenotazione(p3, rossi, 1, 9);
        Prenotazione p2 = prenotazione(p4, rossi, 2, 11);

        gestore.inserisci(Arrays.asList(p1, p2));

        assertEquals(2, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(p1));
        assertTrue(archivio.getPrenotazioni().contains(p2));
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testInserisciConConflittoNonInserisceNessuna() throws Exception {
        Prenotazione esistente = prenotazione(p3, bianchi, 2, 9);
        gestore.inserisci(Collections.singletonList(esistente));

        Prenotazione valida = prenotazione(p4, rossi, 1, 9);
        Prenotazione inConflitto = prenotazione(p3, rossi, 2, 9);

        assertThrows(ConflittoException.class, () ->
                gestore.inserisci(Arrays.asList(valida, inConflitto)));
        assertEquals(Collections.singletonList(esistente), archivio.getPrenotazioni());
    }

    @Test
    public void testInserisciRicorrenteQuattroSettimane() throws Exception {
        List<Prenotazione> occorrenze = gestore.inserisciRicorrente(
                Collections.singletonList(prenotazione(p3, rossi, 1, 9)),
                LocalDate.of(2027, 3, 22));

        assertEquals(4, occorrenze.size()); // 1, 8, 15 e 22 marzo
        assertSame(occorrenze.get(0).getSerie(), occorrenze.get(3).getSerie());
        assertEquals(4, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciRicorrenteDueFasceUnicaSerie() throws Exception {
        Prenotazione lunedi = prenotazione(p3, rossi, 1, 9);
        Prenotazione mercoledi = prenotazione(p4, rossi, 3, 14);

        List<Prenotazione> occorrenze = gestore.inserisciRicorrente(
                Arrays.asList(lunedi, mercoledi), LocalDate.of(2027, 3, 17));

        // Lunedì: 1, 8, 15 marzo; Mercoledì: 3, 10, 17 marzo
        assertEquals(6, occorrenze.size());
        assertEquals(6, archivio.getPrenotazioni().size());
        SerieRicorrente serie = occorrenze.get(0).getSerie();
        assertNotNull(serie);
        for (Prenotazione occ : occorrenze) {
            assertSame(serie, occ.getSerie());
        }
        assertEquals(LocalDate.of(2027, 3, 1), occorrenze.get(0).getFascia().getData());
        assertEquals(LocalDate.of(2027, 3, 3), occorrenze.get(1).getFascia().getData());
        assertEquals(LocalDate.of(2027, 3, 17), occorrenze.get(5).getFascia().getData());
    }

    @Test
    public void testSerieRifiutataSeUnaSettimanaEOccupata() throws Exception {
        gestore.inserisci(Collections.singletonList(prenotazione(p3, bianchi, 15, 9))); // lun 15/3

        assertThrows(ConflittoException.class, () ->
                gestore.inserisciRicorrente(
                        Collections.singletonList(prenotazione(p3, rossi, 1, 9)),
                        LocalDate.of(2027, 3, 22)));
        assertEquals(1, archivio.getPrenotazioni().size()); // nessuna occorrenza inserita (FI3.8)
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
    public void testModificaSuFasciaLibera() throws Exception {
        Prenotazione p = prenotazione(p3, rossi, 1, 9);
        gestore.inserisci(Collections.singletonList(p));
        archivio.segnaSalvato();

        FasciaOraria nuovaFascia = new FasciaOraria(
                LocalDate.of(2027, 3, 2), LocalTime.of(11, 30), LocalTime.of(13, 30));
        Prenotazione nuova = new Prenotazione(
                p4, bianchi, TipoAttivita.ESAME, "Fisica", nuovaFascia, null);

        gestore.modifica(p, nuova);

        assertSame(p4, p.getAula());
        assertSame(bianchi, p.getDocente());
        assertEquals(TipoAttivita.ESAME, p.getTipo());
        assertEquals("Fisica", p.getDenominazione());
        assertSame(nuovaFascia, p.getFascia());
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testModificaSuFasciaOccupataLasciaInvariata() throws Exception {
        Prenotazione p1 = prenotazione(p3, rossi, 1, 9);
        Prenotazione occupante = prenotazione(p4, bianchi, 2, 9);
        gestore.inserisci(Arrays.asList(p1, occupante));

        FasciaOraria fasciaOriginale = p1.getFascia();
        Prenotazione nuovaInConflitto = prenotazione(p4, rossi, 2, 9);

        assertThrows(ConflittoException.class, () -> gestore.modifica(p1, nuovaInConflitto));
        assertSame(p3, p1.getAula());
        assertSame(rossi, p1.getDocente());
        assertSame(fasciaOriginale, p1.getFascia());
    }

    @Test
    public void testModificaSovrappostaSoloASeStessaAccettata() throws Exception {
        FasciaOraria iniziale = new FasciaOraria(
                LocalDate.of(2027, 3, 1), LocalTime.of(9, 30), LocalTime.of(11, 30));
        Prenotazione p = new Prenotazione(
                p3, rossi, TipoAttivita.LEZIONE, "Analisi I", iniziale, null);
        gestore.inserisci(Collections.singletonList(p));

        FasciaOraria spostata = new FasciaOraria(
                LocalDate.of(2027, 3, 1), LocalTime.of(10, 30), LocalTime.of(12, 30));
        Prenotazione nuova = new Prenotazione(
                p3, rossi, TipoAttivita.LEZIONE, "Analisi I", spostata, null);

        gestore.modifica(p, nuova);

        assertEquals(LocalTime.of(10, 30), p.getFascia().getInizio());
        assertEquals(LocalTime.of(12, 30), p.getFascia().getFine());
    }

    @Test
    public void testModificaOccorrenzeCambiaSoloScelte() throws Exception {
        List<Prenotazione> occ = gestore.inserisciRicorrente(
                Collections.singletonList(prenotazione(p3, rossi, 1, 9)),
                LocalDate.of(2027, 3, 22));
        archivio.segnaSalvato();

        FasciaOraria nuovaOra = new FasciaOraria(
                LocalDate.of(2027, 3, 1), LocalTime.of(14, 30), LocalTime.of(15, 30));
        Prenotazione modello = new Prenotazione(
                p4, bianchi, TipoAttivita.SEMINARIO, "Seminario", nuovaOra, null);

        gestore.modificaOccorrenze(Arrays.asList(occ.get(1), occ.get(2)), modello);

        // 1 marzo e 22 marzo restano invariate
        assertSame(p3, occ.get(0).getAula());
        assertEquals(LocalTime.of(9, 30), occ.get(0).getFascia().getInizio());
        assertSame(p3, occ.get(3).getAula());
        assertEquals(LocalTime.of(9, 30), occ.get(3).getFascia().getInizio());

        // 8 marzo e 15 marzo cambiano aula, docente, attività e ora, mantenendo la propria data
        assertSame(p4, occ.get(1).getAula());
        assertSame(bianchi, occ.get(1).getDocente());
        assertEquals(TipoAttivita.SEMINARIO, occ.get(1).getTipo());
        assertEquals("Seminario", occ.get(1).getDenominazione());
        assertEquals(LocalDate.of(2027, 3, 8), occ.get(1).getFascia().getData());
        assertEquals(LocalTime.of(14, 30), occ.get(1).getFascia().getInizio());

        assertSame(p4, occ.get(2).getAula());
        assertEquals(LocalDate.of(2027, 3, 15), occ.get(2).getFascia().getData());
        assertEquals(LocalTime.of(14, 30), occ.get(2).getFascia().getInizio());
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testModificaOccorrenzeConConflittoNonCambiaNessuna() throws Exception {
        List<Prenotazione> occ = gestore.inserisciRicorrente(
                Collections.singletonList(prenotazione(p3, rossi, 1, 9)),
                LocalDate.of(2027, 3, 22));
        gestore.inserisci(Collections.singletonList(prenotazione(p4, bianchi, 15, 14)));

        Prenotazione modello = prenotazione(p4, rossi, 1, 14);

        assertThrows(ConflittoException.class, () ->
                gestore.modificaOccorrenze(Arrays.asList(occ.get(1), occ.get(2)), modello));

        // Né l'8 marzo né il 15 marzo devono essere cambiati
        assertSame(p3, occ.get(1).getAula());
        assertEquals(LocalTime.of(9, 30), occ.get(1).getFascia().getInizio());
        assertSame(p3, occ.get(2).getAula());
        assertEquals(LocalTime.of(9, 30), occ.get(2).getFascia().getInizio());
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