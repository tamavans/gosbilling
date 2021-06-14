package es.gossan.gosbilling.param.re.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.mapper.InformesREMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IInformesREBusiness extends IBasicBusiness<InformesREDTO, InformesREMapper> {

    /**
     * Añade un permiso a un informe, solo lo podrán ver aquellos usuarios con ese permiso
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    void anadirPermiso(InformesREDTO dto) throws RuleException, BusinessException;

    /**
     * Elmina los permisos del informe seleccionado.
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    void eliminarPermiso(InformesREDTO dto) throws RuleException, BusinessException;

    /**
     * Deuvelve una lista de elementos únicos con los permisos asignados a los informes.
     * 
     * @return
     * @throws BusinessException
     */
    List<String> listarPermisos() throws BusinessException;
}
