package es.gossan.gosbilling.sms.cc.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface IProveedorSMS {

    /**
     * consulta los créditos disponibles
     * 
     * @return
     * @throws BusinessException
     */
    List<String> consultaCreditos() throws BusinessException, RuleException;

    /**
     * Envia el mensaje de sms
     * 
     * @param destinatario
     * @param mensaje
     * @throws BusinessException
     */
    void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException;
}
