package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class CacheMsisdn {

    private String key;
    private List<String> msisdnList;

    public CacheMsisdn(int type, String filter, List<String> result) {
        key = genKey(type, filter);
        this.msisdnList = result;
    }

    private String genKey(int type, String filter) {
        return String.format("#%d#%s", type, StringUtils.isBlank(filter) ? StringUtils.EMPTY : StringUtils.trim(filter));

    }

    public boolean isCached(int type, String filter) {
        String filterKey = genKey(type, filter);
        if (StringUtils.isBlank(filter) || key.endsWith("#"))
            return key.equalsIgnoreCase(filterKey);
        return key.startsWith(filterKey) || filterKey.startsWith(key);
    }

    public List<String> msisdns() {
        return msisdnList;
    }
}
