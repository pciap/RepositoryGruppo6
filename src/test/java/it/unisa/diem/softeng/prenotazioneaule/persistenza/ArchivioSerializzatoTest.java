/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di unit test per ArchivioSerializzato (FI4.1, FI4.2, NF10).
 * @author anton
 */
public class ArchivioSerializzatoTest {

    @TempDir
    Path cartella;

    public ArchivioSerializzatoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
    }

    /**
     * @brief Verifica salvataggio, caricamento e rimozione del file temporaneo .tmp.
     * @throws IOException in caso di errore di I/O nella cartella temporanea
     */
    @Test
    public void testSalvaECarica() throws IOException {
        ArchivioSerializzato file = new ArchivioSerializzato(
                cartella.resolve("archivio.obj"), new FormatoSerializzato());
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("P3", "Aula P3", "E", 1, 120));

        assertFalse(file.esiste());
        file.salva(archivio);
        assertTrue(file.esiste());
        assertEquals("P3", file.carica().getAule().get(0).getCodice());
        assertFalse(Files.exists(cartella.resolve("archivio.obj.tmp")));
    }

    /**
     * @brief Verifica che un secondo salvataggio sostituisca il contenuto precedente.
     * @throws IOException in caso di errore di I/O nella cartella temporanea
     */
    @Test
    public void testSecondoSalvaSostituisceIlPrimo() throws IOException {
        ArchivioSerializzato file = new ArchivioSerializzato(
                cartella.resolve("archivio.obj"), new FormatoSerializzato());

        Archivio primo = new Archivio();
        primo.aggiungiAula(new Aula("A1", "Aula 1", "E", 0, 50));
        file.salva(primo);

        Archivio secondo = new Archivio();
        secondo.aggiungiAula(new Aula("B2", "Aula 2", "F", 2, 100));
        file.salva(secondo);

        Archivio letto = file.carica();
        assertEquals(1, letto.getAule().size());
        assertEquals("B2", letto.getAule().get(0).getCodice());
    }
}