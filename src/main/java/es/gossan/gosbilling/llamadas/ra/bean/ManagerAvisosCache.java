package es.gossan.gosbilling.llamadas.ra.bean;

import java.util.Hashtable;
import java.util.Map;

import es.gossan.core.mapper.ConnectionProfileEnum;

public class ManagerAvisosCache {

    public enum TiposAvisos {
        ANOMALIAS, FALTA_LLAMADAS;
    }

    final static class AvisoCache {
        // 1s 1m 1h
        private static final long TIME_OUT = 1000 * 60 * 60 * 5;
        private final String value;
        private final long timeOut;

        private AvisoCache(String value) {
            timeOut = System.currentTimeMillis() + TIME_OUT;
            this.value = value;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > timeOut;
        }

        public String getValue() {
            return value;
        }
    }

    private Map<String, AvisoCache> cache = null;

    public ManagerAvisosCache() {
        cache = new Hashtable<String, AvisoCache>();
    }

    private String getKey(ConnectionProfileEnum profile, TiposAvisos tipo) {
        return profile.name() + "#" + tipo.name();
    }

    public void remove(ConnectionProfileEnum profile, TiposAvisos tipo) {
        cache.remove(getKey(profile, tipo));
    }

    public String get(ConnectionProfileEnum profile, TiposAvisos tipo, IAviso computeIfAbsent) {
        String value = null;

        AvisoCache aviso = cache.get(getKey(profile, tipo));
        if (aviso != null && !aviso.isExpired()) {
            value = aviso.getValue();
        } else {
            if (computeIfAbsent != null) {
                value = computeIfAbsent.generate();
                cache.put(getKey(profile, tipo), new AvisoCache(value));
            }
        }
        return value;
    }
}
