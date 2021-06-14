package es.gossan.gosbilling.sms.cc.business;

import org.apache.commons.lang3.StringUtils;

public enum TipoProveedorSMS {
    BULKSMS, MENSATEK, ESENDEX, GNOKII, GAMMU, LLEIDANET, TXTLOCAL, XTRATELECOM, ALMANSA, AIRENETWORKS, SMSUP;

    public static TipoProveedorSMS inverse(String proveedor) {
        if (!StringUtils.isBlank(proveedor)) {
            for (TipoProveedorSMS item : TipoProveedorSMS.values()) {
                if (StringUtils.equalsIgnoreCase(item.name(), proveedor.trim())) {
                    return item;
                }
            }
        }
        return null;
    }
}
