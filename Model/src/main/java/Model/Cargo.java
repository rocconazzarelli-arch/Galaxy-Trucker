package Model;

import java.io.Serializable;

// Rappresenta un carico posizionato all'interno di uno Storage sulla nave.
// Ogni Cargo ha un valore che può essere utilizzato per confronti o punteggi.
public class Cargo implements Serializable {
        // Storage in cui è collocato il cargo
        private Storage storage; // Magazzino in cui si trova il cargo
        // Valore numerico del cargo, utilizzato ad esempio per determinare quale cargo conservare o scartare
        private int value;       // Valore del carico

        /**
         * Costruisce un oggetto Cargo con uno storage di riferimento e un valore specifico.
         * @param storage Lo storage in cui si trova il cargo
         * @param value Il valore del cargo
         */
        // Costruttore
        public Cargo(Storage storage, int value) {
            this.storage = storage;
            this.value = value;
        }

        // Restituisce il valore del cargo
        // Getter per il valore del cargo
        public int getValue() {
            return value;

        }

    }




