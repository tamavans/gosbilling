package es.gossan.gosbilling.pda.sp.business;

import java.util.Date;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.pda.sp.dto.GeoPositionPDASPDTO;
import es.gossan.gosbilling.pda.sp.mapper.GeoPositionPDASPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon *
 */
public interface IGeoPositionPDASPBusiness extends IBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException;
}