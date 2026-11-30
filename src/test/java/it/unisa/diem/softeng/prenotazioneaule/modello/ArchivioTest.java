package it.unisa.diem.softeng.prenotazioneaule.modello;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ArchivioTest {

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
}