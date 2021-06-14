package es.gossan.gosbilling.facturas.bi.bean;

import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * Indica el tipo de factura
 * 
 * #define iINSTANTANEA 2 #define iSTARTUPAS 3 (se obvia) #define iSTARTUP 4 (se obvia) #define iCICLO 5 #define iABONO 6
 * 
 * #define iNOTA_DEBITO 7 #define iESREGALO 8 #define iNOFACTURABLE 9
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum TipoDocumentoEnum {
    // INMEDIATA
    INSTANTANEA(2l, 'I'),

    CICLICA(5l, 'C'),

    ABONO(6l, 'A'),

    NOTA_DEBITO(7l, 'D'),

    // OTRA_LINEA_FACTURACION
    OTRA_LINEA_FACTURACION(8l, 'O'),
    // NO FACTURABLE
    NO_FACTURABLE(9l, 'N'),

    PROFORMA(10l, 'P');

    private static final String KEY = "es.gossan.gosbilling.bi.facturas.tipo.docum_";
    private long id;
    private String name;
    private char acronimo;

    private TipoDocumentoEnum(long id, char acronimo) {
        this.id = id;
        name = UtilsMessagesEnum.instance.getMessage(KEY + id);
        this.acronimo = acronimo;
    }

    public static TipoDocumentoEnum inverse(Long id) {
        if (id != null) {
            for (TipoDocumentoEnum ele : TipoDocumentoEnum.values()) {
                if (id.longValue() == ele.id) {
                    return ele;
                }
            }
        }
        return null;
    }

    /**
     * @return the id
     */
    public long getId() {
        return id;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the acronimo
     */
    public final char getAcronimo() {
        return acronimo;
    }

}
