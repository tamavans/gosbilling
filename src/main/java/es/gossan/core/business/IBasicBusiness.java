package es.gossan.core.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.mapper.BaseMapperInterface;

/**
 * 
 * @author jmsanchezmartagon
 * 
 * @param <E>
 * @param <DAO>
 */
public interface IBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends Serializable {

    void init();

    E create(E entity) throws BusinessException, RuleException;

    void delete(E entity) throws BusinessException, RuleException;

    E modify(E entity) throws BusinessException, RuleException;

    E findById(E dto) throws BusinessException, RuleException;

    List<E> findAll(E dto) throws BusinessException, RuleException;

    List<E> find(E dto) throws BusinessException, RuleException;

}
