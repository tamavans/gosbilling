package es.gossan.gosbilling.integracion.aeat.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.WrapperDTO;
import es.gossan.gosbilling.integracion.aeat.dto.AEATSIIResponse;
import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;

public interface IAEATSIIBusiness {

    List<WrapperDTO<String, String>> obtenerPeriodos();

    List<WrapperDTO<String, String>> obtenerTiposComunicacion();

    List<SIILogManualPRDTO> generarXMLSii(Integer ejercicio, String periodo, String numFactura, Long numSerie, String fileName)
            throws BusinessException, RuleException;

    List<String> procesarRespuestaXMLSii(String nombreFichero, byte[] responseByte) throws BusinessException;

    AEATSIIResponse send(SIILogManualPRDTO file, String passwdCert) throws BusinessException, RuleException;
}
