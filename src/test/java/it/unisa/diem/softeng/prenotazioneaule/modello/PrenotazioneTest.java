package it.unisa.diem.softeng.prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private final Aula aulaP3 = new Aula("P3", "Aula P3", "E", 1, 120);
    private final Aula aulaP4 = new Aula("P4", "Aula P4", "E", 1, 80);
    private final Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    private final Docente bianchi = new Docente("luca.bianchi@unisa.it", "Luca", "Bianchi");

    private final FasciaOraria fasciaMattina = new FasciaOraria(
            LocalDate.of(2027, 3, 10), LocalTime.of(9, 30), LocalTime.of(11, 30));
    private final FasciaOraria fasciaSovrapposta = new FasciaOraria(
            LocalDate.of(2027, 3, 10), LocalTime.of(10, 30), LocalTime.of(12, 30));
    private final FasciaOraria fasciaContigua = new FasciaOraria(
            LocalDate.of(2027, 3, 10), LocalTime.of(11, 30), LocalTime.of(13, 30));
    private final FasciaOraria fasciaAltroGiorno = new FasciaOraria(
            LocalDate.of(2027, 3, 11), LocalTime.of(9, 30), LocalTime.of(11, 30));

    @Test
    public void testCostruttoreSingola() {
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);

        assertSame(aulaP3, p.getAula());
        assertSame(rossi, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals("Analisi I", p.getDenominazione());
        assertSame(fasciaMattina, p.getFascia());
        assertNull(p.getSerie());
        assertFalse(p.isRicorrente());
    }

    @Test
    public void testCostruttoreRicorrente() {
        SerieRicorrente serie = new SerieRicorrente(
                LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 24));
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, serie);

        assertSame(serie, p.getSerie());
        assertTrue(p.isRicorrente());
    }

    @Test
    public void testCostruttoreParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(null, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(aulaP3, null, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(aulaP3, rossi, null, "Analisi I", fasciaMattina, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(aulaP3, rossi, TipoAttivita.LEZIONE, null, fasciaMattina, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(aulaP3, rossi, TipoAttivita.LEZIONE, "   ", fasciaMattina, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", null, null));
    }

    @Test
    public void testConfliggeConSeStessa() {
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);

        assertFalse(p.confliggeCon(p));
    }

    @Test
    public void testConfliggeConStessaAula() {
        Prenotazione p1 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);
        Prenotazione p2 = new Prenotazione(
                aulaP3, bianchi, TipoAttivita.ESAME, "Fisica", fasciaSovrapposta, null);

        assertTrue(p1.confliggeCon(p2));
        assertTrue(p2.confliggeCon(p1));
    }

    @Test
    public void testConfliggeConStessoDocente() {
        Prenotazione p1 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);
        Prenotazione p2 = new Prenotazione(
                aulaP4, rossi, TipoAttivita.SEMINARIO, "Seminario", fasciaSovrapposta, null);

        assertTrue(p1.confliggeCon(p2));
        assertTrue(p2.confliggeCon(p1));
    }

    @Test
    public void testNonConfliggeAulaEDocenteDiversi() {
        Prenotazione p1 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);
        Prenotazione p2 = new Prenotazione(
                aulaP4, bianchi, TipoAttivita.ESAME, "Fisica", fasciaSovrapposta, null);

        assertFalse(p1.confliggeCon(p2));
    }

    @Test
    public void testNonConfliggeFasceNonSovrapposte() {
        Prenotazione p1 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);
        Prenotazione pContigua = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi II", fasciaContigua, null);
        Prenotazione pAltroGiorno = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaAltroGiorno, null);

        assertFalse(p1.confliggeCon(pContigua));
        assertFalse(p1.confliggeCon(pAltroGiorno));
    }

    @Test
    public void testModificaValidaMantieneLaSerie() {
        SerieRicorrente serie = new SerieRicorrente(
                LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 24));
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, serie);

        p.modifica(aulaP4, bianchi, TipoAttivita.ESAME, "Esame Fisica", fasciaAltroGiorno);

        assertSame(aulaP4, p.getAula());
        assertSame(bianchi, p.getDocente());
        assertEquals(TipoAttivita.ESAME, p.getTipo());
        assertEquals("Esame Fisica", p.getDenominazione());
        assertSame(fasciaAltroGiorno, p.getFascia());
        assertSame(serie, p.getSerie());
        assertTrue(p.isRicorrente());
    }

    @Test
    public void testModificaNonValidaLasciaDatiInvariati() {
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);

        assertThrows(IllegalArgumentException.class, () ->
                p.modifica(aulaP4, bianchi, TipoAttivita.ESAME, "Nuovo Titolo", null));

        assertSame(aulaP3, p.getAula());
        assertSame(rossi, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals("Analisi I", p.getDenominazione());
        assertSame(fasciaMattina, p.getFascia());
    }

    @Test
    public void testOrdineCronologico() {
        Prenotazione p3 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Terza", fasciaAltroGiorno, null);
        Prenotazione p2 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Seconda", fasciaContigua, null);
        Prenotazione p1 = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Prima", fasciaMattina, null);

        List<Prenotazione> lista = Arrays.asList(p3, p2, p1);
        lista.sort(Prenotazione.ORDINE_CRONOLOGICO);

        assertEquals(Arrays.asList(p1, p2, p3), lista);
    }

    @Test
    public void testToString() {
        Prenotazione p = new Prenotazione(
                aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", fasciaMattina, null);

        assertEquals(fasciaMattina + " | P3 | Rossi Mario | Analisi I", p.toString());
    }
}
