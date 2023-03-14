package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.CargosBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICargosBIBusiness extends IBasicBusiness<CargosBIDTO, CargosBIMapper> {

    /**
     * Elimina los cargos causado por la baja del abonado.
     * 
     * @param dto
     * @throws BusinessException
     */
    void rehabilitarAbonadoCargos(CargosBIDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(CargosBIDTO dto) throws BusinessException;

    void createAll(List<CargosBIDTO> cargos) throws RuleException, BusinessException;
}