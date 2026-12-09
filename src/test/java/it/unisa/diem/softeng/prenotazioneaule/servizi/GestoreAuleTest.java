package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class GestoreAuleTest {

    @Test
    public void testInserisciAulaValida() throws Exception {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        Aula aula = gestore.inserisci("P3", "Aula P3", "E", 1, 120);

        assertEquals("P3", aula.getCodice());
        assertTrue(archivio.getAule().contains(aula));
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testInserisciRifiutaCodiceGiaUsato() throws Exception {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        gestore.inserisci("P3", "Aula P3", "E", 1, 120);

        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("P3", "Altra aula", "E", 1, 80));

        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void testInserisciRifiutaCapienzaZero() {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("P3", "Aula P3", "E", 1, 0));

        assertTrue(archivio.getAule().isEmpty());
    }

    @Test
    public void testInserisciRifiutaNomeVuoto() {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("P3", "", "E", 1, 120));

        assertTrue(archivio.getAule().isEmpty());
    }

    @Test
    public void testModificaRifiutaCodiceDiAltraAula() throws Exception {
        GestoreAule gestore = new GestoreAule(new Archivio());
        gestore.inserisci("P3", "Aula P3", "E", 1, 120);
        Aula p4 = gestore.inserisci("P4", "Aula P4", "E", 1, 80);

        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.modifica(p4, "P3", "Aula P4", "E", 1, 80));

        assertEquals("P4", p4.getCodice());
    }

    @Test
    public void testModificaConLoStessoCodice() throws Exception {
        GestoreAule gestore = new GestoreAule(new Archivio());
        Aula p3 = gestore.inserisci("P3", "Aula P3", "E", 1, 120);

        gestore.modifica(p3, "P3", "Aula Magna", "E", 1, 150);

        assertEquals("Aula Magna", p3.getNome());
    }

    @Test
    public void testModificaConDatoNonValido() throws Exception {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);
        Aula p3 = gestore.inserisci("P3", "Aula P3", "E", 1, 120);

        archivio.segnaSalvato();

        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.modifica(p3, "P5", "Aula Magna", "F", 2, 0));

        assertEquals("P3", p3.getCodice());
        assertEquals("Aula P3", p3.getNome());
        assertEquals("E", p3.getEdificio());
        assertEquals(1, p3.getPiano());
        assertEquals(120, p3.getCapienza());
        assertFalse(archivio.isModificato());
    }

    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora) {
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2027, 3, giorno),
                LocalTime.of(ora, 30),
                LocalTime.of(ora + 1, 30));

        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Analisi I", fascia, null);
    }

    @Test
    public void testContaPrenotazioni() throws Exception {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        Aula p3 = gestore.inserisci("P3", "Aula P3", "E", 1, 120);
        Aula p4 = gestore.inserisci("P4", "Aula P4", "E", 1, 80);

        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiDocente(docente);

        archivio.aggiungiPrenotazioni(Arrays.asList(
                prenotazione(p3, docente, 1, 9),
                prenotazione(p3, docente, 2, 9),
                prenotazione(p4, docente, 3, 9)));

        assertEquals(2, gestore.contaPrenotazioni(p3));
        assertEquals(1, gestore.contaPrenotazioni(p4));
    }

    @Test
    public void testCancellaTogliePrenotazioni() throws Exception {
        Archivio archivio = new Archivio();
        GestoreAule gestore = new GestoreAule(archivio);

        Aula p3 = gestore.inserisci("P3", "Aula P3", "E", 1, 120);
        Aula p4 = gestore.inserisci("P4", "Aula P4", "E", 1, 80);

        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiDocente(docente);

        Prenotazione prima = prenotazione(p3, docente, 1, 9);
        Prenotazione seconda = prenotazione(p4, docente, 2, 9);

        archivio.aggiungiPrenotazioni(Arrays.asList(prima, seconda));
        archivio.segnaSalvato();

        gestore.cancella(p3);

        assertFalse(archivio.getAule().contains(p3));
        assertTrue(archivio.getAule().contains(p4));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(seconda, archivio.getPrenotazioni().get(0));
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testElencoOrdinatoPerCodice() throws Exception {
        GestoreAule gestore = new GestoreAule(new Archivio());
        gestore.inserisci("P4", "Aula P4", "E", 1, 80);
        gestore.inserisci("P3", "Aula P3", "E", 1, 120);

        assertEquals("P3", gestore.elenco().get(0).getCodice());
    }

    @Test
    public void testCercaConFiltro() throws Exception {
        GestoreAule gestore = new GestoreAule(new Archivio());

        Aula p3 = gestore.inserisci("P3", "Aula P3", "E", 1, 120);
        gestore.inserisci("P4", "Aula P4", "E", 1, 80);

        FiltroAule filtro = new FiltroAule("", "", null, 100);

        List<Aula> risultato = gestore.cerca(filtro);

        assertEquals(1, risultato.size());
        assertSame(p3, risultato.get(0));
    }
}
