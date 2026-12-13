
package it.unisa.diem.softeng.prenotazioneaule.modello;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
/**
 *
 * @author nicolaesposito26
 */
public class SerieRicorrenteTest {
    @Test
    public void testSerieValida() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 12, 14);

        SerieRicorrente serie = new SerieRicorrente(primaData, dataFine);

        assertEquals(primaData, serie.getPrimaData());
        assertEquals(dataFine, serie.getDataFine());
    }
    @Test
    public void testDataFineUgualePrimaData() {
        LocalDate data = LocalDate.of(2026, 11, 30);

        assertThrows(IllegalArgumentException.class, () ->{new SerieRicorrente(data, data);});
    }
    @Test
    public void testDataFinePrimaDiPrimaData() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 11, 29);

        assertThrows(IllegalArgumentException.class, () ->{new SerieRicorrente(primaData, dataFine);});
    }
    @Test
    public void testPrimaDataNull() {
        LocalDate dataFine = LocalDate.of(2026, 12, 14);

        assertThrows(IllegalArgumentException.class, () -> {new SerieRicorrente(null, dataFine);});
    }

    @Test
    public void testDataFineNull() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);

        assertThrows(IllegalArgumentException.class, () -> {new SerieRicorrente(primaData, null);});
    }
    @Test
    public void testDateSettimanaliDaPrimaData() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 12, 14);
        SerieRicorrente serie = new SerieRicorrente(primaData, dataFine);
        List<LocalDate> date = serie.dateSettimanali(primaData);
        assertEquals(3, date.size());
        assertEquals(LocalDate.of(2026, 11, 30), date.get(0));
        assertEquals(LocalDate.of(2026, 12, 7), date.get(1));
        assertEquals(LocalDate.of(2026, 12, 14), date.get(2));
    }

    @Test
    public void testDateSettimanaliDalDueDicembre() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 12, 14);

        SerieRicorrente serie = new SerieRicorrente(primaData, dataFine);

        List<LocalDate> date = serie.dateSettimanali(LocalDate.of(2026, 12, 2));

        assertEquals(2, date.size());
        assertEquals(LocalDate.of(2026, 12, 2), date.get(0));
        assertEquals(LocalDate.of(2026, 12, 9), date.get(1));
    }

    @Test
    public void testDateSettimanaliDopoDataFine() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 12, 14);

        SerieRicorrente serie = new SerieRicorrente(primaData, dataFine);

        List<LocalDate> date = serie.dateSettimanali(LocalDate.of(2026, 12, 15));

        assertTrue(date.isEmpty());
    }

    @Test
    public void testDateSettimanaliNull() {
        LocalDate primaData = LocalDate.of(2026, 11, 30);
        LocalDate dataFine = LocalDate.of(2026, 12, 14);

        SerieRicorrente serie = new SerieRicorrente(primaData, dataFine);

        assertThrows(IllegalArgumentException.class,
        () -> serie.dateSettimanali(null));
    }


}
