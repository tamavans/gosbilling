package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.exception.BonoSocialException;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;

public interface IBonoSocialBIBusiness {

    BonoSocial getBonoSocial(Long clientId) throws BonoSocialException;

    /**
     * Indica si para un tipo de documento está permitido aplicar el bono social. <br>
     * La configuración de los tipos de documentos permitidos se realiza a través del parámetro de GS_PARAM BONO_SOCIAL_TIPOS_DOCUMENTOS_PERMITIDOS.
     * 
     * @return Es verdadero si <b>tipoDocumento</b> está permitido, falso en caso contrario.
     */
    boolean tipoDocumentoPermitido(TipoDocumentoEnum tipoDocumento) throws BonoSocialException;

}
