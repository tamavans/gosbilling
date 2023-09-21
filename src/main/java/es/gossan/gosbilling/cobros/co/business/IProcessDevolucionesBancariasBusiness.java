package es.gossan.gosbilling.cobros.co.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public interface IProcessDevolucionesBancariasBusiness {

    List<DevolucionDTO> leerDevoucionesDesdeArchivo(GenCSBSEPADTO dto) throws BusinessException, RuleException;

    ErroresRecepcionCSBDTO procesarDevolucion(DevolucionDTO devolucion) throws RuleException, BusinessException;
}
