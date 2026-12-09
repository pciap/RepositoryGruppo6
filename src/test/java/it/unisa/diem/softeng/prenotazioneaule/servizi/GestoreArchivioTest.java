/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.prenotazioneaule.servizi;

import it.unisa.diem.softeng.prenotazioneaule.modello.Archivio;
import it.unisa.diem.softeng.prenotazioneaule.modello.Aula;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author paolo
 */
public class GestoreArchivioTest {
    
    private final Clock orologio=
    Clock.fixed(Instant.parse("2027-03-01T08:00:00Z"),
    ZoneId.of("Europe/Rome"));
    
    private static class FileFinto implements ArchivioPersistente{
    
        boolean esiste;
        Archivio contenuto = new Archivio();
        int salvataggi;

        @Override
        public boolean esiste() {
            return esiste;
        }

        @Override
        public void salva(Archivio archivio) throws IOException {
            contenuto = archivio;
            salvataggi++;
            esiste = true;
        
        }

        @Override
        public Archivio carica() throws IOException {
           return contenuto;
        }
    
    }
    
    private static class FonteFinta implements FonteArchivio{
        
        Archivio contenuto = new Archivio();
        
        @Override
        public Archivio carica() throws IOException{
        
            return contenuto;
        
        }
    
    }
    
    @Test
    public void testCaricaDallInizialeSeIlFileManca() throws IOException{
        FonteFinta iniziale  = new FonteFinta();
        FileFinto ff = new FileFinto();
        GestoreArchivio ga = new GestoreArchivio(ff, iniziale, orologio);
        Archivio caricato = ga.carica();
        assertSame(iniziale.contenuto, caricato);
        assertTrue(ga.isPartitoDaIniziale());
        
    }
    
    @Test
    public void testCaricaDalFileSeEsiste() throws IOException{
    
        FonteFinta iniziale = new FonteFinta();
        FileFinto ff = new FileFinto();
        ff.esiste = true;
        GestoreArchivio ga = new GestoreArchivio(ff, iniziale, orologio);
        Archivio caricato = ga.carica();
        assertSame(ff.contenuto, caricato);
        assertFalse(ga.isPartitoDaIniziale());
        
    }
    
    @Test
    public void testSalvatoSoloSeModificato()throws IOException{
    
        FileFinto ff = new FileFinto();
        ff.esiste = true;
        GestoreArchivio ga = new GestoreArchivio(ff, new FonteFinta(), orologio);
        Archivio archivio = ga.carica();
        assertFalse(ga.salvaSeModificato());
        assertEquals(0, ff.salvataggi);
        archivio.aggiungiAula(new Aula("P3", "Aula P3", "E", 1, 120));
        assertTrue(ga.salvaSeModificato());
        assertEquals(1, ff.salvataggi);
        assertFalse(ga.haModificheNonSalvate());
        assertEquals(LocalDateTime.of(2027, 3, 1, 9, 0), ga.getUltimoSalvataggio().get());
   
    
    }
    
    @Test
    public void testStatoInizialeSenzaSalvataggi() throws IOException {
        
        GestoreArchivio ga = new GestoreArchivio(new FileFinto(), new FonteFinta(), orologio);
        assertFalse(ga.haModificheNonSalvate());           
        ga.carica();
        assertFalse(ga.getUltimoSalvataggio().isPresent()); 
}

    @Test
    
        public void testSalvaScriveAncheSenzaModifiche() throws IOException {
        FileFinto ff = new FileFinto();                    
        GestoreArchivio ga = new GestoreArchivio(ff, new FonteFinta(), orologio);
        ga.carica();                                        
        ga.salva();                                         
        assertEquals(1, ff.salvataggi);
        assertTrue(ff.esiste);                              
}
    
    
    
}
