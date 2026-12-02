package it.unisa.diem.softeng.prenotazioneaule.servizi;

/** @brief Criteri opzionali per filtrare le aule (FI3.2). */
public class FiltroAule {

    private Integer capienzaMin;
    private Boolean proiettore;

    public Integer getCapienzaMin() {
        return capienzaMin;
    }

    public void setCapienzaMin(Integer capienzaMin) {
        this.capienzaMin = capienzaMin;
    }

    public Boolean getProiettore() {
        return proiettore;
    }

    public void setProiettore(Boolean proiettore) {
        this.proiettore = proiettore;
    }
}