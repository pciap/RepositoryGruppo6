package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConflittoExceptionTest {

    @Test
    public void testGetConflitti() {
        Aula aula = new Aula("P3", "Aula P3", "E", 1, 120);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione p = prenotazione(aula, docente, 1, 9);
        ConflittoException e = new ConflittoException(
                "Conflitto", Collections.singletonList(p));

        assertEquals("Conflitto", e.getMessage());
        assertSame(p, e.getConflitti().get(0));
        assertThrows(UnsupportedOperationException.class,
                () -> e.getConflitti().clear());
    }

    private Prenotazione prenotazione(Aula aula, Docente docente,
            int giorno, int ora) {
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2027, 3, giorno),
                LocalTime.of(ora, 30),
                LocalTime.of(ora + 1, 30));

        return new Prenotazione(aula, docente,
                TipoAttivita.LEZIONE, "Analisi I", fascia, null);
    }
}