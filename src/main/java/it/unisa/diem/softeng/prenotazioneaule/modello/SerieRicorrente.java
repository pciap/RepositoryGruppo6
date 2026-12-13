
package it.unisa.diem.softeng.prenotazioneaule.modello;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


/**
 * @brief Rappresenta una serie di occorrenze ricorrenti settimanali,
 * con una prima data e una data di termine (ED3.2, ED3.7).
 *
 * @author nicolaesposito26
 */
public class SerieRicorrente implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LocalDate primaData;
    private final LocalDate dataFine;

    /**
     * @brief Crea una serie ricorrente con una prima data e una data di termine.
     * @param primaData la data della prima occorrenza
     * @param dataFine la data di termine della serie
     * @throws IllegalArgumentException se la data di termine non è successiva alla prima data
     */
    public SerieRicorrente(LocalDate primaData, LocalDate dataFine) {
        this.primaData = Controlli.richiediPresente(primaData, "primaData");
        this.dataFine = Controlli.richiediPresente(dataFine, "dataFine");
        if (!this.dataFine.isAfter(this.primaData)) {
            throw new IllegalArgumentException("La data di termine deve essere successiva alla data della prima occorrenza");
        }
    }
    /**
     * @brief Restituisce la data della prima occorrenza.
     * @return la data della prima occorrenza
     */
    public LocalDate getPrimaData() {
        return primaData;
    }
    /**
     * @brief Restituisce la data di termine della serie.
     * @return la data di termine della serie
     */
    public LocalDate getDataFine() {
        return dataFine;
    }
    /**
     * @brief Restituisce tutte le date della serie ricorrente, dalla prima data
     * fino alla data di termine, con intervalli di una settimana.
     * @return la lista delle date della serie ricorrente
     */
    public List<LocalDate> dateSettimanali(LocalDate primoGiorno) {
        primoGiorno = Controlli.richiediPresente(primoGiorno, "primoGiorno");

        List<LocalDate> date = new ArrayList<>();

        LocalDate d = primoGiorno;

        while (!d.isAfter(dataFine)) {
            date.add(d);
            d = d.plusWeeks(1);
        }

        return date;
    }
                                                     }

