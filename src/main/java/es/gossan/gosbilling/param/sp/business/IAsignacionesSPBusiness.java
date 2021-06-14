package es.gossan.gosbilling.param.sp.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.mapper.AsignacionesSPMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IAsignacionesSPBusiness extends IBasicBusiness<AsignacionesSPDTO, AsignacionesSPMapper> {

    /**
     * Obtiene todos los posibles responsables de la tabla
     * 
     * @param criteria
     *            permite eliminar el elemento seleccionado si lo hubiese.
     * @return listado de posibles responsables.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws RuleException, BusinessException;

    List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws BusinessException;

}
