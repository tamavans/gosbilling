package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.DescuLlamadaMKRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDescuLlamadaMKRABusiness extends IBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> {

    List<String> obtenerPrefijos() throws BusinessException;
}