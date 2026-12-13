package it.unisa.diem.softeng.prenotazioneaule.modello;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

public class ArchivioTest {
    private final Aula aula1 = new Aula("A1", "Aula 1", "Edificio A", 0, 50);
    private final Aula aula2 = new Aula("A2", "Aula 2", "Edificio A", 1, 80);
    private final Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");

    @Test
    public void testArchivioInizialmenteVuoto() {
        Archivio archivio = new Archivio();

        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertFalse(archivio.isModificato());
    }

    @Test
    public void testAggiungiAula() {
        Archivio archivio = new Archivio();
        Aula aula = new Aula(
                "A1",
                "Aula 1",
                "Edificio A",
                0,
                50
        );

        archivio.aggiungiAula(aula);

        assertEquals(1, archivio.getAule().size());
        assertTrue(archivio.getAule().contains(aula));
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testListeNonModificabili() {
        Archivio archivio = new Archivio();

        assertThrows(
                UnsupportedOperationException.class,
                () -> archivio.getAule().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> archivio.getDocenti().clear()
        );
    }

    @Test
    public void testTrovaAulaPresenteEAssente() {
        Archivio archivio = new Archivio();
        Aula aula = new Aula(
                "A1",
                "Aula 1",
                "Edificio A",
                0,
                50
        );

        archivio.aggiungiAula(aula);

        assertTrue(archivio.trovaAula("A1").isPresent());
        assertSame(aula, archivio.trovaAula("A1").get());
        assertFalse(archivio.trovaAula("A2").isPresent());
    }

    @Test
    public void testTrovaDocentePresenteEAssente() {
        Archivio archivio = new Archivio();

        Docente docente = new Docente(
                "mario.rossi@unisa.it",
                "Mario",
                "Rossi"
        );

        archivio.aggiungiDocente(docente);

        assertTrue(
                archivio.trovaDocente("MARIO.ROSSI@UNISA.IT").isPresent()
        );

        assertSame(
                docente,
                archivio.trovaDocente("mario.rossi@unisa.it").get()
        );

        assertFalse(
                archivio.trovaDocente("assente@unisa.it").isPresent()
        );
    }

    @Test
    public void testFlagModificato() {
        Archivio archivio = new Archivio();

        Aula aula = new Aula(
                "A1",
                "Aula 1",
                "Edificio A",
                0,
                50
        );

        assertFalse(archivio.isModificato());

        archivio.aggiungiAula(aula);

        assertTrue(archivio.isModificato());

        archivio.segnaSalvato();

        assertFalse(archivio.isModificato());
    }

    @Test
    public void testGetPrenotazioniNonModificabile() {
        Archivio archivio = new Archivio();

        assertTrue(archivio.getPrenotazioni().isEmpty());

        assertThrows(
                UnsupportedOperationException.class,
                () -> archivio.getPrenotazioni().clear()
        );
    }

    @Test
    public void testPrenotazioniConArchivioVuoto() {
        Archivio archivio = new Archivio();

        assertTrue(archivio.prenotazioniCon(p -> true).isEmpty());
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
    public void testAggiungiPrenotazioniSegnaModificato() {
        Archivio archivio = new Archivio();
        archivio.segnaSalvato();

        archivio.aggiungiPrenotazioni(
                Collections.singletonList(prenotazione(aula1, docente, 1, 9)));

        assertTrue(archivio.isModificato());
    }

    @Test
    public void testPrenotazioniConFiltra() {
        Archivio archivio = new Archivio();
        Prenotazione p1 = prenotazione(aula1, docente, 1, 9);
        Prenotazione p2 = prenotazione(aula2, docente, 2, 9);

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));

        assertEquals(Collections.singletonList(p2),
                archivio.prenotazioniCon(p -> p.getAula() == aula2));
    }

    @Test
    public void testRimuoviPrenotazioni() {
        Archivio archivio = new Archivio();
        Prenotazione p1 = prenotazione(aula1, docente, 1, 9);
        Prenotazione p2 = prenotazione(aula2, docente, 2, 9);

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        archivio.segnaSalvato();

        archivio.rimuoviPrenotazioni(Collections.singletonList(p1));

        assertEquals(Collections.singletonList(p2), archivio.getPrenotazioni());
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testRimuoviAulaTogliePrenotazioni() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);

        Prenotazione p1 = prenotazione(aula1, docente, 1, 9);
        Prenotazione p2 = prenotazione(aula2, docente, 2, 9);

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        archivio.segnaSalvato();

        archivio.rimuoviAula(aula1);

        assertFalse(archivio.getAule().contains(aula1));
        assertEquals(Collections.singletonList(p2), archivio.getPrenotazioni());
        assertTrue(archivio.isModificato());
    }

    @Test
    public void testRimuoviDocenteTogliePrenotazioni() {
        Archivio archivio = new Archivio();

        Docente docente2 = new Docente(
                "anna.bianchi@unisa.it", "Anna", "Bianchi");

        archivio.aggiungiDocente(docente);
        archivio.aggiungiDocente(docente2);

        Prenotazione p1 = prenotazione(aula1, docente, 1, 9);
        Prenotazione p2 = prenotazione(aula2, docente2, 2, 9);

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        archivio.segnaSalvato();

        archivio.rimuoviDocente(docente);

        assertFalse(archivio.getDocenti().contains(docente));
        assertEquals(Collections.singletonList(p2), archivio.getPrenotazioni());
        assertTrue(archivio.isModificato());
    }
}