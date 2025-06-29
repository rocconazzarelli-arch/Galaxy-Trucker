package Model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory class that creates Tile instances based on image filenames.
 * Stores prototypes for each tile type and clones them with the right position and board.
 */
public class TileFactory implements Serializable {
    private static final Map<String, Tile> tilePrototypes = new HashMap<>();

    static {
        // PowerCenter
        tilePrototypes.put("GT-new_tiles_16_for web.jpg",
                new PowerCenter(new int[]{0, 3, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web2.jpg",
                new PowerCenter(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web2.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web3.jpg",
                new PowerCenter(new int[]{0, 3, 2, 1}, -1, -1, null, "GT-new_tiles_16_for web3.jpg",2));
        tilePrototypes.put("GT-new_tiles_16_for web4.jpg",
                new PowerCenter(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web4.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web5.jpg",
                new PowerCenter(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web5.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web6.jpg",
                new PowerCenter(new int[]{1, 3, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web6.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web7.jpg",
                new PowerCenter(new int[]{2, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web7.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web8.jpg",
                new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web8.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web9.jpg",
                new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web9.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web10.jpg",
                new PowerCenter(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web10.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web11.jpg",
                new PowerCenter(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web11.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web12.jpg",
                new PowerCenter(new int[]{0, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web12.jpg", 3));
        tilePrototypes.put("GT-new_tiles_16_for web13.jpg",
                new PowerCenter(new int[]{0, 1, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web13.jpg", 3));
        tilePrototypes.put("GT-new_tiles_16_for web14.jpg",
                new PowerCenter(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web14.jpg", 3));
        tilePrototypes.put("GT-new_tiles_16_for web15.jpg",
                new PowerCenter(new int[]{0, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web15.jpg", 3));
        tilePrototypes.put("GT-new_tiles_16_for web16.jpg",
                new PowerCenter(new int[]{0, 2, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web16.jpg", 3));
        tilePrototypes.put("GT-new_tiles_16_for web17.jpg",
                new PowerCenter(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web17.jpg", 3));

        //storage
        tilePrototypes.put("GT-new_tiles_16_for web18.jpg",
                new Storage(new int[]{0, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web18.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web19.jpg",
                new Storage(new int[]{1, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web19.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web20.jpg",
                new Storage(new int[]{1, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web20.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web21.jpg",
                new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web21.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web22.jpg",
                new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web22.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web23.jpg",
                new Storage(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web23.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web24.jpg",
                new Storage(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web24.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web25.jpg",
                new Storage(new int[]{3, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web25.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web26.jpg",
                new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web26.jpg", 2, false));
        tilePrototypes.put("GT-new_tiles_16_for web27.jpg",
                new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web27.jpg", 3, false));
        tilePrototypes.put("GT-new_tiles_16_for web28.jpg",
                new Storage(new int[]{0, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web28.jpg", 3, false));
        tilePrototypes.put("GT-new_tiles_16_for web29.jpg",
                new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web29.jpg", 3, false));
        tilePrototypes.put("GT-new_tiles_16_for web30.jpg",
                new Storage(new int[]{0, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web30.jpg", 3, false));
        tilePrototypes.put("GT-new_tiles_16_for web31.jpg",
                new Storage(new int[]{1, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web31.jpg", 3, false));
        tilePrototypes.put("GT-new_tiles_16_for web32.jpg",
                new Storage(new int[]{2, 2, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web32.jpg", 3, false));

        //central housing unit
        tilePrototypes.put("GT-new_tiles_16_for web33.jpg",
                new CentralHousingUnit(new int[]{1, 1, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web33.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web34.jpg",
                new CentralHousingUnit(new int[]{1, 1, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web34.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web52.jpg",
                new CentralHousingUnit(new int[]{1, 1, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web52.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web61.jpg",
                new CentralHousingUnit(new int[]{1, 1, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web61.jpg"));

        //housing unit
        tilePrototypes.put("GT-new_tiles_16_for web35.jpg",
                new HousingUnit(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web35.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web36.jpg",
                new HousingUnit(new int[]{1, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web36.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web37.jpg",
                new HousingUnit(new int[]{1, 1, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web37.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web38.jpg",
                new HousingUnit(new int[]{1, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web38.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web39.jpg",
                new HousingUnit(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web39.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web40.jpg",
                new HousingUnit(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web40.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web41.jpg",
                new HousingUnit(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web41.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web42.jpg",
                new HousingUnit(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web42.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web43.jpg",
                new HousingUnit(new int[]{2, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web43.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web44.jpg",
                new HousingUnit(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web44.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web45.jpg",
                new HousingUnit(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web45.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web46.jpg",
                new HousingUnit(new int[]{3, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web46.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web47.jpg",
                new HousingUnit(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web47.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web48.jpg",
                new HousingUnit(new int[]{3, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web48.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web49.jpg",
                new HousingUnit(new int[]{3, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web49.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web50.jpg",
                new HousingUnit(new int[]{3, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web50.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web51.jpg",
                new HousingUnit(new int[]{3, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web51.jpg"));

        //pipe
        tilePrototypes.put("GT-new_tiles_16_for web53.jpg",
                new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web53.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web54.jpg",
                new Pipe(new int[]{3, 1, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web54.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web55.jpg",
                new Pipe(new int[]{3, 1, 3, 1}, -1, -1, null, "GT-new_tiles_16_for web55.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web56.jpg",
                new Pipe(new int[]{3, 1, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web56.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web57.jpg",
                new Pipe(new int[]{3, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web57.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web58.jpg",
                new Pipe(new int[]{3, 3, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web58.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web59.jpg",
                new Pipe(new int[]{3, 3, 2, 0}, -1, -1, null, "GT-new_tiles_16_for web59.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web60.jpg",
                new Pipe(new int[]{3, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web60.jpg"));

        //storage can red
        tilePrototypes.put("GT-new_tiles_16_for web62.jpg",
                new Storage(new int[]{3, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web62.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web63.jpg",
                new Storage(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web63.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web64.jpg",
                new Storage(new int[]{3, 1, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web64.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web65.jpg",
                new Storage(new int[]{3, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web65.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web66.jpg",
                new Storage(new int[]{3, 2, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web66.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web67.jpg",
                new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web67.jpg", 1, true));
        tilePrototypes.put("GT-new_tiles_16_for web68.jpg",
                new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web68.jpg", 2, true));
        tilePrototypes.put("GT-new_tiles_16_for web69.jpg",
                new Storage(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web69.jpg", 2, true));
        tilePrototypes.put("GT-new_tiles_16_for web70.jpg",
                new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web70.jpg", 2, true));

        //heaters
        tilePrototypes.put("GT-new_tiles_16_for web71.jpg",
                new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web71.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web72.jpg",
                new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web72.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web73.jpg",
                new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web73.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web74.jpg",
                new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web74.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web75.jpg",
                new Heater(new int[]{0, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web75.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web76.jpg",
                new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web76.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web77.jpg",
                new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web77.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web78.jpg",
                new Heater(new int[]{0, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web78.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web79.jpg",
                new Heater(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web79.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web80.jpg",
                new Heater(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web80.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web81.jpg",
                new Heater(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web81.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web82.jpg",
                new Heater(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web82.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web83.jpg",
                new Heater(new int[]{1, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web83.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web84.jpg",
                new Heater(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web84.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web85.jpg",
                new Heater(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web85.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web86.jpg",
                new Heater(new int[]{2, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web86.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web87.jpg",
                new Heater(new int[]{2, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web87.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web88.jpg",
                new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"T-new_tiles_16_for web88.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web89.jpg",
                new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web89.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web90.jpg",
                new Heater(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web90.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web91.jpg",
                new Heater(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web91.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web92.jpg",
                new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web92.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web93.jpg",
                new Heater(new int[]{0, 1, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web93.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web94.jpg",
                new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web94.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web95.jpg",
                new Heater(new int[]{0, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web95.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web96.jpg",
                new Heater(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web96.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web97.jpg",
                new Heater(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web97.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web98.jpg",
                new Heater(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web98.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web99.jpg",
                new Heater(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web99.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web100.jpg",
                new Heater(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web100.jpg", 2));


        //drill
        tilePrototypes.put("GT-new_tiles_16_for web101.jpg",
                new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web101.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web102.jpg",
                new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web102.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web103.jpg",
                new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web103.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web104.jpg",
                new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web104.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web105.jpg",
                new Drill(new int[]{0, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web105.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web106.jpg",
                new Drill(new int[]{0, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web106.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web107.jpg",
                new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web107.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web108.jpg",
                new Drill(new int[]{0, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web108.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web109.jpg",
                new Drill(new int[]{0, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web109.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web110.jpg",
                new Drill(new int[]{0, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web110.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web111.jpg",
                new Drill(new int[]{0, 0, 3, 1}, -1, -1, null,"GT-new_tiles_16_for web111.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web112.jpg",
                new Drill(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web112.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web113.jpg",
                new Drill(new int[]{1, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web113.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web114.jpg",
                new Drill(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web114.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web115.jpg",
                new Drill(new int[]{1, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web115.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web116.jpg",
                new Drill(new int[]{1, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web116.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web117.jpg",
                new Drill(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web117.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web118.jpg",
                new Drill(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web118.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web119.jpg",
                new Drill(new int[]{2, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web119.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web120.jpg",
                new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web120.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web121.jpg",
                new Drill(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web121.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web122.jpg",
                new Drill(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web122.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web123.jpg",
                new Drill(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web123.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web124.jpg",
                new Drill(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web124.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web125.jpg",
                new Drill(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web125.jpg", 1));
        tilePrototypes.put("GT-new_tiles_16_for web126.jpg",
                new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web126.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web127.jpg",
                new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web127.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web128.jpg",
                new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web128.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web129.jpg",
                new Drill(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web129.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web130.jpg",
                new Drill(new int[]{0, 0, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web130.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web131.jpg",
                new Drill(new int[]{1, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web131.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web132.jpg",
                new Drill(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web132.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web133.jpg",
                new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web133.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web134.jpg",
                new Drill(new int[]{2, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web134.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web135.jpg",
                new Drill(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web135.jpg", 2));
        tilePrototypes.put("GT-new_tiles_16_for web136.jpg",
                new Drill(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web136.jpg", 2));


        //alien add on
        tilePrototypes.put("GT-new_tiles_16_for web137.jpg",
                new AlienAddOn(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web137.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web138.jpg",
                new AlienAddOn(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web138.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web139.jpg",
                new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web139.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web140.jpg",
                new AlienAddOn(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web140.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web141.jpg",
                new AlienAddOn(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web141.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web142.jpg",
                new AlienAddOn(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web142.jpg", AlienColor.BROWN));
        tilePrototypes.put("GT-new_tiles_16_for web143.jpg",
                new AlienAddOn(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web143.jpg", AlienColor.PURPLE));
        tilePrototypes.put("GT-new_tiles_16_for web144.jpg",
                new AlienAddOn(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web144.jpg", AlienColor.PURPLE));
        tilePrototypes.put("GT-new_tiles_16_for web145.jpg",
                new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web145.jpg", AlienColor.PURPLE));
        tilePrototypes.put("GT-new_tiles_16_for web146.jpg",
                new AlienAddOn(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web146.jpg", AlienColor.PURPLE));
        tilePrototypes.put("GT-new_tiles_16_for web147.jpg",
                new AlienAddOn(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web147.jpg", AlienColor.PURPLE));
        tilePrototypes.put("GT-new_tiles_16_for web148.jpg",
                new AlienAddOn(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web148.jpg", AlienColor.PURPLE));

        //shield
        tilePrototypes.put("GT-new_tiles_16_for web149.jpg",
                new Shield(new int[]{1, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web149.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web150.jpg",
                new Shield(new int[]{1, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web150.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web151.jpg",
                new Shield(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web151.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web152.jpg",
                new Shield(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web152.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web153.jpg",
                new Shield(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web153.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web154.jpg",
                new Shield(new int[]{2, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web154.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web155.jpg",
                new Shield(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web155.jpg"));
        tilePrototypes.put("GT-new_tiles_16_for web156.jpg",
                new Shield(new int[]{3, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web156.jpg"));

        //background

    }

     /**
     * Creates a new Tile based on the given image filename.
     * Assigns the specified row, column, and player board.
     *
     * @param filename image filename (e.g., "GT-new_tiles_16_for web73.jpg")
     * @param row      target row on the board
     * @param col      target column on the board
     * @param board    player's board
     * @return         new Tile instance or null if unsupported
     */
    public static Tile createTile(String filename, int row, int col, PlayerBoard board) {
        Tile prototype = tilePrototypes.get(filename);
        if (prototype == null) return null;

        if (prototype instanceof Drill d) {
            return new Drill(d.getConnectors().clone(), row, col, board, d.getImageId(), d.getDrillType());
        } else if (prototype instanceof Pipe p) {
            return new Pipe(p.getConnectors().clone(), row, col, board, p.getImageId());
        } else if (prototype instanceof Storage s) {
            return new Storage(s.getConnectors().clone(), row, col, board, s.getImageId(), s.checkCapacity() + s.getCargoValues().size(), s.checkRed());
        } else if (prototype instanceof PowerCenter pc) {
            return new PowerCenter(pc.getConnectors().clone(), row, col, board, pc.getImageId(), pc.capacityBattery);
        } else if (prototype instanceof AlienAddOn a) {
            return new AlienAddOn(a.getConnectors().clone(), row, col, board, a.getImageId(), a.getColor());
        } else if (prototype instanceof CentralHousingUnit c) {
            return new CentralHousingUnit(c.getConnectors().clone(), row, col, board, c.getImageId());
        } else if (prototype instanceof Heater h) {
            return new Heater(h.getConnectors().clone(), row, col, board, h.getImageId(), h.getHeaterType());
        } else if (prototype instanceof HousingUnit hu) {
            return new HousingUnit(hu.getConnectors().clone(), row, col, board, hu.getImageId());
        } else if (prototype instanceof Shield s) {
            return new Shield(s.getConnectors().clone(), row, col, board, s.getImageId());
        } else if (prototype instanceof Storage st) {
            return new Storage(st.getConnectors().clone(), row, col, board, st.getImageId(), st.checkCapacity(), st.checkRed());
        }

        // Add other instanceof if needed
        return null;
    }

    /**
     * Checks if the factory supports the given image filename.
     *
     * @param filename image filename to check
     * @return         true if supported, false otherwise
     */
    public static boolean isSupported(String filename) {
        return tilePrototypes.containsKey(filename);
    }
}

