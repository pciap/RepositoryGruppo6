/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author paolo
 */
public class VerificaPrenotazioniTest {

    // per il programma "adesso" è lunedì 1 marzo 2027, ore 9:00
    private final Clock orologio
            = Clock.fixed(Instant.parse("2027-03-01T08:00:00Z"), ZoneId.of("Europe/Rome"));
    private final Aula aula = new Aula("P3", "Aula P3", "E", 1, 120);
    private final Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    private final Docente bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");

    // prenotazione il giorno <giorno> di marzo 2027, dalle <ora>:30 alle <ora+1>:30
    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora) {
        FasciaOraria fascia = new FasciaOraria(LocalDate.of(2027, 3, giorno),
                LocalTime.of(ora, 30), LocalTime.of(ora + 1, 30));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I", fascia, null);
    }

    @Test
    public void testRifiutaFasciaGiaIniziata() {
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(new Archivio(), orologio);
        // oggi alle 8:30: per l'orologio sono le 9:00, quindi è già iniziata
        FasciaOraria alleOttoETrenta = new FasciaOraria(LocalDate.of(2027, 3, 1),
                LocalTime.of(8, 30), LocalTime.of(9, 30));

        assertThrows(OperazioneNonValidaException.class,
                () -> verifica.verificaNonPassata(alleOttoETrenta));
    }

    @Test
    public void testConflittoStessaAula() {
        Archivio archivio = new Archivio();
        Prenotazione esistente = prenotazione(aula, rossi, 2, 9);
        archivio.aggiungiPrenotazioni(Collections.singletonList(esistente));
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(archivio, orologio);

        // Bianchi vuole la stessa aula alla stessa ora
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> verifica.verifica(Collections.singletonList(prenotazione(aula, bianchi, 2, 9)),
                        Collections.<Prenotazione>emptyList()));
        assertEquals(Collections.singletonList(esistente), e.getConflitti());
    }

    @Test
    public void testAccettaFasciaDiDomani() {
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(new Archivio(), orologio);
        assertDoesNotThrow(() -> verifica.verifica(
                Collections.singletonList(prenotazione(aula, rossi, 2, 9)),
                Collections.<Prenotazione>emptyList()));
    }

    @Test
    public void testConflittoStessoDocenteInAuleDiverse() {
        Archivio archivio = new Archivio();
        Prenotazione esistente = prenotazione(aula, rossi, 2, 9);
        archivio.aggiungiPrenotazioni(Collections.singletonList(esistente));
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(archivio, orologio);
        Aula p4 = new Aula("P4", "Aula P4", "E", 1, 80);

        // Rossi non può essere in P3 e in P4 alla stessa ora
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> verifica.verifica(Collections.singletonList(prenotazione(p4, rossi, 2, 9)),
                        Collections.<Prenotazione>emptyList()));
        assertEquals(Collections.singletonList(esistente), e.getConflitti());
    }

    @Test
    public void testAulaEDocenteDiversiAllaStessaOra() {
        Archivio archivio = new Archivio();
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione(aula, rossi, 2, 9)));
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(archivio, orologio);
        Aula p4 = new Aula("P4", "Aula P4", "E", 1, 80);

        assertDoesNotThrow(() -> verifica.verifica(
                Collections.singletonList(prenotazione(p4, bianchi, 2, 9)),
                Collections.<Prenotazione>emptyList()));
    }

    @Test
    public void testPrenotazioneDaIgnorareNonConta() {
        Archivio archivio = new Archivio();
        Prenotazione vecchia = prenotazione(aula, rossi, 2, 9);
        archivio.aggiungiPrenotazioni(Collections.singletonList(vecchia));
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(archivio, orologio);

        // modifica: stessa aula e ora, cambia il docente; la vecchia versione si ignora
        assertDoesNotThrow(() -> verifica.verifica(
                Collections.singletonList(prenotazione(aula, bianchi, 2, 9)),
                Collections.singletonList(vecchia)));
    }

    @Test
    public void testConflittoTraLeCandidate() {
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(new Archivio(), orologio);
        Prenotazione prima = prenotazione(aula, rossi, 2, 9);
        Prenotazione seconda = prenotazione(aula, bianchi, 2, 9);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> verifica.verifica(Arrays.asList(prima, seconda),
                        Collections.<Prenotazione>emptyList()));
        assertEquals(Collections.singletonList(seconda), e.getConflitti());
    }

    @Test
    public void testRaccoglieTuttiIConflitti() {
        Archivio archivio = new Archivio();
        Prenotazione martedi = prenotazione(aula, rossi, 2, 9);
        Prenotazione mercoledi = prenotazione(aula, rossi, 3, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(martedi, mercoledi));
        VerificaPrenotazioni verifica = new VerificaPrenotazioni(archivio, orologio);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> verifica.verifica(Arrays.asList(prenotazione(aula, bianchi, 2, 9),
                        prenotazione(aula, bianchi, 3, 9)), Collections.<Prenotazione>emptyList()));
        assertEquals(Arrays.asList(martedi, mercoledi), e.getConflitti());
    }

}
