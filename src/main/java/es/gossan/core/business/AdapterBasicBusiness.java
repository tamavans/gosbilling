/**
 * 
 */
package es.gossan.core.business;

import java.util.List;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public abstract class AdapterBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends BasicBusiness<E, DAO> {

    // Validación de permisos

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2927415315100850308L;

    @Override
    protected void securityCreate(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityDelete(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityModify(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFind(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindId(E dto) throws RuleException, BusinessException {
    }

    // Operaciones CRUD

    @Override
    protected void beforeCreate(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(E dto, E created) throws RuleException, BusinessException {
    }

    @Override
    protected void beforeDelete(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void beforeModify(E dto) throws RuleException, BusinessException {
        // if (dto == null || dto.getId() == null || dto.getId().intValue() <= 0) {
        if (dto == null || dto.getId() == null) {
            String explain = "";
            if (dto == null) {
                explain = " # El dto es nulo";
            }
            if (dto != null && dto.getId() == null) {
                explain += " # el id del dto es nulo ";
            }
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: " + explain);
        }
    }

    @Override
    protected void afterModify(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void beforeFindById(E dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }
    }

    @Override
    protected void beforeFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindAll(List<E> dto) throws RuleException, BusinessException {
    }

    @Override
    protected E beforeFind(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
        return dto;
    }

    @Override
    protected void afterFind(List<E> list, E dto) throws RuleException, BusinessException {
    }

}
