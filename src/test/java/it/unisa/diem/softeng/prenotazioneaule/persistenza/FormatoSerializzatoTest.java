package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di unit test per la classe FormatoSerializzato (NF7, NF11).
 * @author anton
 */
public class FormatoSerializzatoTest {

    /**
     * @brief Verifica che scrivi e leggi preservino aule, docenti, prenotazioni e relativi riferimenti.
     * @throws IOException in caso di errore sullo stream in memoria
     */
    @Test
    public void testScriviELeggi() throws IOException {
        Archivio archivio = new Archivio();
        Aula aula = new Aula("P3", "Aula P3", "E", 1, 120);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2027, 3, 1), LocalTime.of(9, 30), LocalTime.of(10, 30));
        Prenotazione p = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", fascia, null);

        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(docente);
        archivio.aggiungiPrenotazioni(Collections.singletonList(p));
        archivio.segnaSalvato();

        FormatoSerializzato formato = new FormatoSerializzato();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        formato.scrivi(archivio, out);

        Archivio letto = formato.leggi(new ByteArrayInputStream(out.toByteArray()));
        assertEquals("P3", letto.getAule().get(0).getCodice());
        assertEquals(1, letto.getDocenti().size());
        assertSame(letto.getAule().get(0), letto.getPrenotazioni().get(0).getAula());
        assertFalse(letto.isModificato());
    }
    /**
     * @brief Verifica che leggere byte non validi sollevi IOException (NF11).
     */
    @Test
    public void testLeggiByteNonValidi() {
        FormatoSerializzato formato = new FormatoSerializzato();
        assertThrows(IOException.class,
                () -> formato.leggi(new ByteArrayInputStream(new byte[]{1, 2, 3})));
    }
}