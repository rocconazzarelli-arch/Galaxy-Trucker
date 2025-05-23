package Model;

import java.io.Serializable;

// Rappresenta un alieno presente a bordo della nave, associato a una HousingUnit e caratterizzato da un colore
public class Alien implements Serializable {
    // HousingUnit a cui è assegnato l'alieno
    private HousingUnit housingUnit;
    // Colore dell'alieno: può essere PURPLE o BROWN
    private AlienColor color;

    /**
     * Costruisce un oggetto Alien associandolo a una HousingUnit e assegnandogli un colore specifico.
     * @param housingUnit L'unità abitativa in cui l'alieno è collocato
     * @param color Il colore dell'alieno (PURPLE o BROWN)
     */
    public Alien(HousingUnit housingUnit, AlienColor color) {
        this.housingUnit = housingUnit;
        this.color = color;
    }

    // Restituisce il colore dell'alieno
    public AlienColor getColor() {
        return color;
    }

    // Restituisce la HousingUnit a cui è assegnato l'alieno
    public HousingUnit getHousingUnit() {
        return housingUnit;
    }
}
