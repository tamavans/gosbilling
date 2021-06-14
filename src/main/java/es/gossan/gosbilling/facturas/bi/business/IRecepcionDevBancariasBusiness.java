package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public interface IRecepcionDevBancariasBusiness {

    /**
     * leer fichero CSB Norma 19, Rechazos SEPA y Devoluciones SEPA
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<ErroresRecepcionCSBDTO> leerFichero(GenCSBSEPADTO dto) throws RuleException, BusinessException;
}
