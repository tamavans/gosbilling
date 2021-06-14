package es.gossan.core.scope;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class FlashSession implements Serializable {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 6382015375718061312L;

    private static final long MAX_ALIVE = 1800000l;
    private long time;
    private Map<String, Object> map;

    public FlashSession() {
        time = System.currentTimeMillis();
        map = new HashMap<String, Object>();
    }

    /**
     * indica si el objeto ha cadudado.
     * 
     * @return
     */
    public boolean isAlive() {
        return System.currentTimeMillis() < time + MAX_ALIVE;
    }

    /**
     * @return the time
     */
    public long getTime() {
        return time;
    }

    /**
     * @return the map
     */
    public Map<String, Object> getMap() {
        return map;
    }

}
