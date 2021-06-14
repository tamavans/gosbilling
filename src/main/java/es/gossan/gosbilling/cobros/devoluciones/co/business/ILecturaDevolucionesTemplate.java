package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public interface ILecturaDevolucionesTemplate {

    List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException;
}
