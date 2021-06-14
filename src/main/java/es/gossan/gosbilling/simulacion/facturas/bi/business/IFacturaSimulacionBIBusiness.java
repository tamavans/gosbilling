package es.gossan.gosbilling.simulacion.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionBIBusiness extends IBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper> {

    void deleteCiclo(FacturaSimulacionBIDTO dto) throws BusinessException;

    Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws BusinessException;

    int borrarTodasSimulaciones() throws BusinessException;
}