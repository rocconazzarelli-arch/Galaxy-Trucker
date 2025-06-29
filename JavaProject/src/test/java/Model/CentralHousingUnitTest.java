package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentralHousingUnitTest {

    @Test
    void removeAstronauts_Success() {
        // Inizializzo una CentralHousingUnit con 2 astronauti
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);

        // Verifica che inizialmente ci siano 2 astronauti
        assertEquals(2, centralHousingUnit.countPassengers());

        // Rimuove 1 astronauta
        boolean result = centralHousingUnit.removeAstronauts();

        // Verifica che la rimozione sia avvenuta con successo
        assertTrue(result);
        assertEquals(1, centralHousingUnit.countPassengers());  // Dovrebbero esserci 1 astronauta dopo la rimozione
    }
    @Test
    void removeAstronauts_Failure() {
        // Inizializzo una CentralHousingUnit con 2 astronauti
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);

        // Rimuovo entrambi gli astronauti
        centralHousingUnit.removeAstronauts();
        centralHousingUnit.removeAstronauts();

        // Ora ci sono 0 astronauti
        assertEquals(0, centralHousingUnit.countPassengers());

        // Provo a rimuovere un astronauta quando non ci sono più astronauti
        boolean result = centralHousingUnit.removeAstronauts();

        // Verifica che la rimozione fallisca
        assertFalse(result);
        assertEquals(0, centralHousingUnit.countPassengers());  // Non dovrebbe cambiare il numero di astronauti
    }

    @Test
    public void testEpidemicAstronauts_Success() {
        // Inizializzo una CentralHousingUnit con 2 astronauti
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);

        Controller controller = new Controller();

        // Verifica che inizialmente ci siano 2 astronauti
        assertEquals(2, centralHousingUnit.countPassengers());

        // Simula un'epidemia che rimuove un astronauta
        centralHousingUnit.epidemicAstronauts(controller);

        // Verifica che un astronauta sia stato rimosso e il messaggio venga stampato
        assertEquals(1, centralHousingUnit.countPassengers());
    }

    @Test
    public void testEpidemicAstronauts_Failure() {
        // Inizializzo una CentralHousingUnit con 2 astronauti
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);
        Controller controller = new Controller();

        // Rimuovo entrambi gli astronauti
        centralHousingUnit.removeAstronauts();
        centralHousingUnit.removeAstronauts();

        // Ora ci sono 0 astronauti
        assertEquals(0, centralHousingUnit.countPassengers());

        // Provo a rimuovere un astronauta a causa di un'epidemia
        centralHousingUnit.epidemicAstronauts(controller);

        // Verifica che non siano stati rimossi astronauti e il messaggio di errore venga stampato
        assertEquals(0, centralHousingUnit.countPassengers());
    }
    @Test
    public void testSetAstronauts_AddsTwoAstronauts() {
        CentralHousingUnit unit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 0, 0, null, null);
        assertEquals(2, unit.countPassengers()); // partenza

        unit.setAstronauts();  // +2
        assertEquals(4, unit.countPassengers());

        unit.setAstronauts();  // +2
        assertEquals(6, unit.countPassengers());
    }
    @Test
    public void testGetSymbol_ReturnsH() {
        CentralHousingUnit unit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 0, 0, null, null);
        assertEquals("H", unit.getSymbol());
    }

}