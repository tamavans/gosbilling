package es.gossan.gosbilling.almacen.cc.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVAlmacenCCMapper;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class IVAlmacenCCBusiness extends AdapterBasicBusiness<IVAlmacenCCDTO, IVAlmacenCCMapper> implements IIVAlmacenCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -1030342053236753280L;

    @Override
    public void init() {
    }

    @Override
    protected void securityCreate(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_ALMACEN)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ALMACEN)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateCC(dto);
    }

    @Override
    protected void beforeModify(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateCC(dto);
    }

    private void validateCC(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ALMACEN_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ALMACEN_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    public List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws BusinessException {
        if (criteria == null || criteria.getCodArticulo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerAlmacenesPorAticulo(criteria);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeDelete(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ALMACEN_VAL_DELETE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
