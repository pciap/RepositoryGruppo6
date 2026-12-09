package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import it.unisa.diem.softeng.prenotazioneaule.modello.FasciaOraria;
import it.unisa.diem.softeng.prenotazioneaule.modello.Prenotazione;
import it.unisa.diem.softeng.prenotazioneaule.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di unit test per GestoreDocenti (FI2.1-FI2.5, ED2.2).
 * @author anton
 */
public class GestoreDocentiTest {

    private Archivio archivio;
    private GestoreDocenti gestore;

    /**
     * @brief Prima di ogni test parte da un archivio vuoto.
     */
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        gestore = new GestoreDocenti(archivio);
    }

    /**
     * @brief Un docente valido entra nell'archivio, con l'e-mail ripulita e in minuscolo (FI2.1).
     */
    @Test
    public void testInserisciDocenteValido() throws Exception {
        Docente d = gestore.inserisci(" Mario.Rossi@UNISA.it ", "Mario", "Rossi");
        assertEquals("mario.rossi@unisa.it", d.getEmail());
        assertEquals(1, archivio.getDocenti().size());
        assertSame(d, archivio.getDocenti().get(0));
    }

    /**
     * @brief Un'e-mail già usata viene rifiutata anche se scritta in maiuscolo (ED2.2).
     */
    @Test
    public void testInserisciRifiutaEmailGiaUsataInMaiuscolo() throws Exception {
        gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("MARIO.ROSSI@unisa.it", "Mario", "Rossi"));
        assertEquals(1, archivio.getDocenti().size());
    }

    /**
     * @brief Un'e-mail di un altro dominio viene rifiutata e l'archivio resta vuoto (ED2.3).
     */
    @Test
    public void testInserisciRifiutaEmailAltroDominio() {
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("mario@gmail.com", "Mario", "Rossi"));
        assertTrue(archivio.getDocenti().isEmpty());
    }

    /**
     * @brief Nome o cognome vuoti vengono rifiutati (ED2.1).
     */
    @Test
    public void testInserisciRifiutaCampiVuoti() {
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("a@unisa.it", "", "Rossi"));
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.inserisci("a@unisa.it", "Mario", "   "));
        assertTrue(archivio.getDocenti().isEmpty());
    }

    /**
     * @brief La modifica cambia tutti i dati, e-mail compresa (FI2.2).
     */
    @Test
    public void testModificaCambiaTuttiIDati() throws Exception {
        Docente d = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        gestore.modifica(d, "m.rossi@unisa.it", "Marco", "Rossetti");
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Marco", d.getNome());
        assertEquals("Rossetti", d.getCognome());
    }

    /**
     * @brief Si può modificare un docente lasciando la sua e-mail com'è.
     */
    @Test
    public void testModificaConLaStessaEmail() throws Exception {
        Docente d = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        gestore.modifica(d, "mario.rossi@unisa.it", "Marco", "Rossi");
        assertEquals("Marco", d.getNome());
    }

    /**
     * @brief Con l'e-mail di un altro docente la modifica viene rifiutata e il docente non cambia (ED2.2).
     */
    @Test
    public void testModificaRifiutaEmailDiAltroDocente() throws Exception {
        gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente anna = gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.modifica(anna, "mario.rossi@unisa.it", "Anna", "Verdi"));
        assertEquals("anna.bianchi@unisa.it", anna.getEmail());
        assertEquals("Bianchi", anna.getCognome());
    }

    /**
     * @brief Se un dato non è valido non cambia niente, nemmeno gli altri campi.
     */
    @Test
    public void testModificaDatoNonValidoNonCambiaNiente() throws Exception {
        Docente d = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        assertThrows(OperazioneNonValidaException.class,
                () -> gestore.modifica(d, "mario@gmail.com", "Marco", "Rossetti"));
        assertEquals("mario.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }

    /**
     * @brief Dopo una modifica l'archivio risulta da salvare (FI4.4).
     */
    @Test
    public void testModificaSegnaModificato() throws Exception {
        Docente d = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        archivio.segnaSalvato();
        gestore.modifica(d, "mario.rossi@unisa.it", "Marco", "Rossi");
        assertTrue(archivio.isModificato());
    }

    /**
     * @brief Cancellando un docente spariscono anche le sue prenotazioni, non quelle degli altri (FI2.3).
     */
    @Test
    public void testCancellaTogliePrenotazioni() throws Exception {
        Docente rossi = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        Aula aula = new Aula("P3", "Aula P3", "E", 1, 120);
        archivio.aggiungiAula(aula);
        Prenotazione p1 = prenotazione(aula, rossi, 1, 9);
        Prenotazione p2 = prenotazione(aula, bianchi, 2, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));

        gestore.cancella(rossi);

        assertFalse(archivio.getDocenti().contains(rossi));
        assertEquals(Collections.singletonList(p2), archivio.getPrenotazioni());
    }

    /**
     * @brief contaPrenotazioni conta solo quelle del docente indicato (IU3.2).
     */
    @Test
    public void testContaPrenotazioni() throws Exception {
        Docente rossi = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        Aula aula = new Aula("P3", "Aula P3", "E", 1, 120);
        archivio.aggiungiAula(aula);
        archivio.aggiungiPrenotazioni(Arrays.asList(
                prenotazione(aula, rossi, 1, 9),
                prenotazione(aula, rossi, 2, 9),
                prenotazione(aula, bianchi, 3, 9)));
        assertEquals(2, gestore.contaPrenotazioni(rossi));
        assertEquals(1, gestore.contaPrenotazioni(bianchi));
    }

    /**
     * @brief L'elenco è ordinato per cognome e, a parità di cognome, per nome (FI2.4).
     */
    @Test
    public void testElencoOrdinatoPerCognomeENome() throws Exception {
        gestore.inserisci("anna.verdi@unisa.it", "Anna", "Verdi");
        gestore.inserisci("paolo.rossi@unisa.it", "Paolo", "Rossi");
        gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");

        List<Docente> elenco = gestore.elenco();

        assertEquals("Rossi Mario", elenco.get(0).getNomeCompleto());
        assertEquals("Rossi Paolo", elenco.get(1).getNomeCompleto());
        assertEquals("Verdi Anna", elenco.get(2).getNomeCompleto());
    }

    /**
     * @brief L'elenco restituito è una copia: svuotarla non tocca l'archivio.
     */
    @Test
    public void testElencoEUnaCopia() throws Exception {
        gestore.inserisci("anna.verdi@unisa.it", "Anna", "Verdi");
        gestore.elenco().clear();
        assertEquals(1, archivio.getDocenti().size());
    }

    /**
     * @brief La ricerca trova per parte del cognome, senza badare alle maiuscole (FI2.5).
     */
    @Test
    public void testCercaPerParteDelCognome() throws Exception {
        Docente rossi = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        assertEquals(Collections.singletonList(rossi), gestore.cerca("ROS"));
    }

    /**
     * @brief La ricerca trova anche per parte dell'e-mail (FI2.5).
     */
    @Test
    public void testCercaPerParteDellEmail() throws Exception {
        Docente rossi = gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        assertEquals(Collections.singletonList(rossi), gestore.cerca("rossi@"));
    }

    /**
     * @brief Con testo vuoto o null la ricerca restituisce tutti i docenti.
     */
    @Test
    public void testCercaConTestoVuotoRestituisceTutti() throws Exception {
        gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        gestore.inserisci("anna.bianchi@unisa.it", "Anna", "Bianchi");
        assertEquals(2, gestore.cerca("").size());
        assertEquals(2, gestore.cerca(null).size());
    }

    /**
     * @brief Se nessun docente corrisponde, la lista è vuota (IU3.3).
     */
    @Test
    public void testCercaSenzaRisultati() throws Exception {
        gestore.inserisci("mario.rossi@unisa.it", "Mario", "Rossi");
        assertTrue(gestore.cerca("zzz").isEmpty());
    }

    /**
     * Metodo di aiuto: crea una prenotazione di una lezione a marzo 2027, che
     * comincia di lunedì, quindi i giorni 1-5, 8-12... sono sempre feriali.
     */
    private Prenotazione prenotazione(Aula aula, Docente docente, int giorno, int ora) {
        FasciaOraria fascia = new FasciaOraria(LocalDate.of(2027, 3, giorno),
                LocalTime.of(ora, 30), LocalTime.of(ora + 1, 30));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                fascia, null);
    }
}