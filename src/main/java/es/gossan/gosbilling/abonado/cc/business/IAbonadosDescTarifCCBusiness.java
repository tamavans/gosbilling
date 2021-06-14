package es.gossan.gosbilling.abonado.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosDescTarifCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadosDescTarifCCBusiness extends IBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper> {
    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException;
}