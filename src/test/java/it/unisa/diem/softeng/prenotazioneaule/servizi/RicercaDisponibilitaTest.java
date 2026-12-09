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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

/**
 *
 * @author paolo
 */
public class RicercaDisponibilitaTest {

    private final Aula p3 = new Aula("P3", "Aula P3", "E", 1, 120);
    private final Aula p4 = new Aula("P4", "Aula P4", "E", 1, 80);
    private final Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    private final Docente bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
    private final Archivio archivio = new Archivio();
    private final RicercaDisponibilita ricerca = new RicercaDisponibilita(archivio);

    @BeforeEach
    public void setUp() {
        archivio.aggiungiAula(p3);
        archivio.aggiungiAula(p4);
    }

// fascia del <giorno> marzo 2027 dalle <ora>:30 alle <ora+1>:30 (il 1° marzo 2027 è lunedì)
    private FasciaOraria fascia(int giorno, int ora) {
        return new FasciaOraria(LocalDate.of(2027, 3, giorno), LocalTime.of(ora, 30), LocalTime.of(ora + 1, 30));
    }

    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I", fascia(giorno, ora), null);
    }

    @Test
    public void testPrenotazioniAulaSoloQuellaSettimanaInOrdine() {
        Prenotazione mercoledi = prenotazione(p3, rossi, 3, 9);
        Prenotazione lunedi = prenotazione(p3, rossi, 1, 11);
        Prenotazione venerdi = prenotazione(p3, bianchi, 5, 16);
        Prenotazione altraAula = prenotazione(p4, rossi, 2, 9);
        Prenotazione lunediDopo = prenotazione(p3, rossi, 8, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(mercoledi, lunedi, venerdi, altraAula, lunediDopo));

        List<Prenotazione> trovate = ricerca.prenotazioniAula(p3, LocalDate.of(2027, 3, 1));

        assertEquals(Arrays.asList(lunedi, mercoledi, venerdi), trovate);
    }

    @Test
    public void testPrenotazioniDocenteSoloLeSue() {
        Prenotazione diRossi = prenotazione(p3, rossi, 2, 9);
        Prenotazione diBianchi = prenotazione(p4, bianchi, 2, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(diRossi, diBianchi));

        assertEquals(Collections.singletonList(diRossi),
                ricerca.prenotazioniDocente(rossi, LocalDate.of(2027, 3, 1)));
    }

    @Test
    public void testAuleLibereSenzaRicorrenzaContaSoloQuellaData() {
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione(p3, rossi, 8, 9)));  // lunedì 8/3
        FasciaOraria lunedi1 = fascia(1, 9);

        Map<FasciaOraria, List<Aula>> libere
                = ricerca.auleLibere(Collections.singletonList(lunedi1), null, FiltroAule.NESSUNO);

        assertEquals(Arrays.asList(p3, p4), libere.get(lunedi1));
    }

    @Test
    public void testAulaOccupataUnaSettimanaDopoNonELibera() {
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione(p3, rossi, 8, 9)));  // lunedì 8/3
        FasciaOraria lunedi1 = fascia(1, 9);

        Map<FasciaOraria, List<Aula>> libere = ricerca.auleLibere(
                Collections.singletonList(lunedi1), LocalDate.of(2027, 3, 15), FiltroAule.NESSUNO);

        assertEquals(Collections.singletonList(p4), libere.get(lunedi1));
    }

    @Test
    public void testApplicaIlFiltro() {
        FasciaOraria lunedi1 = fascia(1, 9);
        FiltroAule almenoCento = new FiltroAule(null, null, null, 100);

        Map<FasciaOraria, List<Aula>> libere
                = ricerca.auleLibere(Collections.singletonList(lunedi1), null, almenoCento);

        assertEquals(Collections.singletonList(p3), libere.get(lunedi1));
    }

    @Test
    public void testUnaVocePerOgniFasciaNellOrdineScelto() {
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione(p4, rossi, 2, 9)));
        FasciaOraria lunedi = fascia(1, 9);
        FasciaOraria martedi = fascia(2, 9);

        Map<FasciaOraria, List<Aula>> libere
                = ricerca.auleLibere(Arrays.asList(lunedi, martedi), null, FiltroAule.NESSUNO);

        assertEquals(Arrays.asList(lunedi, martedi), new ArrayList<>(libere.keySet()));
        assertEquals(Arrays.asList(p3, p4), libere.get(lunedi));
        assertEquals(Collections.singletonList(p3), libere.get(martedi));
    }

}
