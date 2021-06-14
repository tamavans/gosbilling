package es.gossan.gosbilling.query.ge.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.mapper.QueryGEMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IQueryGEBusiness extends IBasicBusiness<QueryGEDTO, QueryGEMapper> {

    List<String> permisosQuerys() throws BusinessException;
}