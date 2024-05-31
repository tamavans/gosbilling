/**
 * 
 */
package es.gossan.core.mapper;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.GosJDBCEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public enum SessionProfileEnum {

    NOT_DEFINED(-1, "SIN CONEXION"),
    /**
     * Session Factory por defecto
     */
    /**
     * Session Factory por defecto
     */
    DEFAULT(0, "default"),
    /**
     * Se conecta al esquema 1
     */
    PERFIL_UNO(1, "uno"),
    /**
     * Se conecta al esquema 2
     */
    PERFIL_DOS(2, "dos"),
    /**
     * Se conecta al esquema 3
     */
    PERFIL_TRES(3, "tres"),
    /**
     * Se conecta al esquema 4
     */
    PERFIL_CUATRO(4, "cuatro"),
    /**
     * Se conecta al esquema 5
     */
    PERFIL_CINCO(5, "cinco"),

    /**
     * Se conecta al equema 6
     */
    PERFIL_SEIS(6, "seis"),
    /**
     * Se conecta al equema 7
     */
    PERFIL_SIETE(7, "siete"),
    /**
     * Se conecta al equema 8
     */
    PERFIL_OCHO(8, "ocho"),
    /**
     * Se conecta al equema 9
     */
    PERFIL_NUEVE(9, "nueve"),
    /**
     * Se conecta al equema 10
     */
    PERFIL_DIEZ(10, "diez"),
    /**
     * Se conecta al equema 11
     */
    PERFIL_ONCE(11, "once"),
    /**
     * Se conecta al equema 12
     */
    PERFIL_DOCE(12, "doce"),
    /**
     * Se conecta al equema 13
     */
    PERFIL_TRECE(13, "trece"),
    /**
     * Se conecta al equema 14
     */
    PERFIL_CATORCE(14, "catorce"),
    /**
     * Se conecta al equema 15
     */
    PERFIL_QUINCE(15, "quince");

    private boolean active = true;
    private int id;

    private SessionProfileEnum(int cod, String val) {
        // int perfiles = 0;
        // try {
        // perfiles = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.NUM_PERFILES_CONEXION));
        // } catch (Throwable th) {
        // perfiles = 0;
        // }
        // setActive(perfiles >= cod);
        //
        //

        setActive(!StringUtils.isBlank(GosJDBCEnum.instance.value("spring.jdbc." + val + ".username")));
        this.id = cod;
    }

    public int id() {
        return id;
    }

    /**
     * Devuelve el perfil dado una cadena de texto, si no encuentra ninguno devuelve el perfil por defecto.
     * 
     * @param profile
     *            perfil de acceso a bbdd.
     * @return SessionProfileEnum
     */
    public static final SessionProfileEnum inverse(String profile) {
        for (SessionProfileEnum elements : SessionProfileEnum.values()) {
            if (StringUtils.equalsIgnoreCase(profile, elements.name())) {
                return elements;
            }
        }
        return SessionProfileEnum.DEFAULT;
    }

    /**
     * @return the active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * @param active
     *            the active to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

}
