package it.unisa.diem.softeng.prenotazioneaule.modello;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ControlliTest {

    @Test
    public void testRichiediTestoValido() {
        assertEquals("Analisi I", Controlli.richiediTesto("Analisi I", "denominazione"));
        assertEquals("Analisi I", Controlli.richiediTesto("  Analisi I  ", "denominazione"));
    }

    @Test
    public void testRichiediTestoNonValido() {
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediTesto(null, "nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediTesto("", "nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediTesto("   ", "nome"));
    }

    @Test
    public void testRichiediPositivoValido() {
        assertEquals(1, Controlli.richiediPositivo(1, "capienza"));
        assertEquals(120, Controlli.richiediPositivo(120, "capienza"));
    }

    @Test
    public void testRichiediPositivoNonValido() {
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediPositivo(0, "capienza"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediPositivo(-1, "capienza"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediPositivo(-50, "capienza"));
    }

    @Test
    public void testRichiediEmailUnisaValida() {
        assertEquals("mario.rossi@unisa.it",
                Controlli.richiediEmailUnisa("mario.rossi@unisa.it"));
        assertEquals("mario.rossi@unisa.it",
                Controlli.richiediEmailUnisa("  Mario.Rossi@UNISA.IT  "));
    }

    @Test
    public void testRichiediEmailUnisaNonValida() {
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa(null));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa(""));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("   "));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("@unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("mario.rossi@gmail.com"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("mario.rossi@studenti.unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("mario rossi@unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("mario@rossi@unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediEmailUnisa("mario.rossi@unisa.it.com"));
    }

    @Test
    public void testRichiediPresenteValido() {
        Object oggetto = new Object();
        assertSame(oggetto, Controlli.richiediPresente(oggetto, "aula"));
    }

    @Test
    public void testRichiediPresenteNull() {
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediPresente(null, "aula"));
    }

    @Test
    public void testRichiediNomeValido() {
        assertEquals("Nicolò", Controlli.richiediNome("Nicolò", "nome"));
        assertEquals("De Luca", Controlli.richiediNome("  De Luca  ", "cognome"));
        assertEquals("D'Amico", Controlli.richiediNome("D'Amico", "cognome"));
        assertEquals("Rossi-Bianchi", Controlli.richiediNome("Rossi-Bianchi", "cognome"));
    }

    @Test
    public void testRichiediNomeConNumeriOSimboliRifiutato() {
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediNome("13", "nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediNome("Rossi2", "cognome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediNome("Mario!", "nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediNome("De  Luca", "cognome"));
        assertThrows(IllegalArgumentException.class,
                () -> Controlli.richiediNome("", "nome"));
    }
}
