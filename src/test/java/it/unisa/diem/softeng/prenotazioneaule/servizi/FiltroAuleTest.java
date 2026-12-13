package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FiltroAuleTest {

    private final Aula p3 = new Aula("P3", "Aula Magna P3", "E", 1, 120);

    @Test
    public void testNessunoAccettaTutto() {
        assertTrue(FiltroAule.NESSUNO.accetta(p3));
    }

    @Test
    public void testCriteriCombinati() {
        assertTrue(new FiltroAule("magna", "e", 1, 100).accetta(p3));
        assertFalse(new FiltroAule("magna", "e", 2, 100).accetta(p3));
        assertFalse(new FiltroAule("magna", "e", 1, 121).accetta(p3));
        assertTrue(new FiltroAule("magna", "e", 1, 120).accetta(p3));
    }

    @Test
    public void testSoloTestoPerNome() {
        assertTrue(new FiltroAule("Magna", null, null, 0).accetta(p3));
        assertTrue(new FiltroAule("aula", null, null, 0).accetta(p3));
        assertFalse(new FiltroAule("Laboratorio", null, null, 0).accetta(p3));
    }

    @Test
    public void testSoloTestoPerCodiceMinuscolo() {
        assertTrue(new FiltroAule("p3", null, null, 0).accetta(p3));
        assertTrue(new FiltroAule("  p3  ", null, null, 0).accetta(p3));
        assertFalse(new FiltroAule("p4", null, null, 0).accetta(p3));
    }

    @Test
    public void testSoloEdificio() {
        assertTrue(new FiltroAule(null, "e", null, 0).accetta(p3));
        assertTrue(new FiltroAule(null, " E ", null, 0).accetta(p3));
        assertFalse(new FiltroAule(null, "F", null, 0).accetta(p3));
    }

    @Test
    public void testSoloPiano() {
        assertTrue(new FiltroAule(null, null, 1, 0).accetta(p3));
        assertFalse(new FiltroAule(null, null, 0, 0).accetta(p3));
    }

    @Test
    public void testSoloCapienzaMinima() {
        assertTrue(new FiltroAule(null, null, null, 100).accetta(p3));
        assertTrue(new FiltroAule(null, null, null, 120).accetta(p3));
        assertFalse(new FiltroAule(null, null, null, 121).accetta(p3));
    }

    @Test
    public void testStringheVuoteNonFiltrano() {
        assertTrue(new FiltroAule("   ", "", null, 0).accetta(p3));
    }
}