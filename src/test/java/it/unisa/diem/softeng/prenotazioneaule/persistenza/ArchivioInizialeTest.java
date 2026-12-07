/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.persistenza;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import it.unisa.diem.softeng.prenotazioneaule.modello.Docente;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di unit test per ArchivioIniziale (ED1.5, ED2.4, FI4.2, NF11).
 * @author anton
 */
public class ArchivioInizialeTest {

    public ArchivioInizialeTest() {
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
     * @brief Verifica che una risorsa inesistente nel classpath sollevi IOException (NF11).
     */
    @Test
    public void testRisorsaMancante() {
        ArchivioIniziale iniziale = new ArchivioIniziale("/non-esiste.obj", new FormatoSerializzato());
        assertThrows(IOException.class, iniziale::carica);
    }

    /**
     * @brief Verifica il caricamento corretto di un archivio serializzato dalle risorse di test (FI4.2).
     * @throws IOException in caso di errore di scrittura o lettura del file di prova
     */
    @Test
    public void testCaricaRisorsaValida() throws IOException {
        Path dirTestResources = Paths.get("target", "test-classes");
        Files.createDirectories(dirTestResources);
        Path fileProva = dirTestResources.resolve("test-archivio-iniziale.obj");

        try {
            Archivio originale = new Archivio();
            originale.aggiungiAula(new Aula("P3", "Aula P3", "E", 1, 120));
            originale.aggiungiDocente(new Docente("mario.rossi@unisa.it", "Mario", "Rossi"));

            try (OutputStream out = Files.newOutputStream(fileProva)) {
                new FormatoSerializzato().scrivi(originale, out);
            }

            ArchivioIniziale iniziale = new ArchivioIniziale(
                    "/test-archivio-iniziale.obj", new FormatoSerializzato());
            Archivio caricato = iniziale.carica();

            assertNotNull(caricato);
            assertEquals(1, caricato.getAule().size());
            assertEquals("P3", caricato.getAule().get(0).getCodice());
            assertEquals(1, caricato.getDocenti().size());
            assertEquals("mario.rossi@unisa.it", caricato.getDocenti().get(0).getEmail());
        } finally {
            Files.deleteIfExists(fileProva);
        }
    }

    /**
     * @brief Verifica che una risorsa corrotta sollevi IOException (NF11).
     * @throws IOException in caso di errore nella creazione del file di prova
     */
    @Test
    public void testCaricaRisorsaCorrotta() throws IOException {
        Path dirTestResources = Paths.get("target", "test-classes");
        Files.createDirectories(dirTestResources);
        Path fileCorrotto = dirTestResources.resolve("test-archivio-corrotto.obj");

        try {
            Files.write(fileCorrotto, new byte[]{1, 2, 3, 4});

            ArchivioIniziale iniziale = new ArchivioIniziale(
                    "/test-archivio-corrotto.obj", new FormatoSerializzato());
            assertThrows(IOException.class, iniziale::carica);
        } finally {
            Files.deleteIfExists(fileCorrotto);
        }
    }
}