package es.gossan.gosbilling.param.sp.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.sp.dto.RelTipoTrabajoSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;
import es.gossan.gosbilling.param.sp.mapper.TrabajosSPMapper;

public class TrabajosSPBusiness extends AdapterBasicBusiness<TrabajosSPDTO, TrabajosSPMapper> implements ITrabajosSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2437156585201836796L;

    private IRelTipoTrabajoSPBusiness relTipoTrabajoSPBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TrabajosSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void beforeModify(TrabajosSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void beforeDelete(TrabajosSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TRABAJOS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(TrabajosSPDTO dto, TrabajosSPDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, created));
        }
    }

    @Override
    protected void afterModify(TrabajosSPDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, dto));
        }
    }

    @Override
    protected void afterDelete(TrabajosSPDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
    }

    private void validateTrabajos(TrabajosSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_DEF));
        }

        if (dto.getPresetTime() != null && dto.getPresetTime().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_PRESETTIME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        if (dto.getTipos() != null && !dto.getTipos().isEmpty()) {
            for (TiposSPDTO t : dto.getTipos()) {
                if (t.getId() == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
                }
            }
        }
    }

    public IRelTipoTrabajoSPBusiness getRelTipoTrabajoSPBusiness() {
        return relTipoTrabajoSPBusiness;
    }

    public void setRelTipoTrabajoSPBusiness(IRelTipoTrabajoSPBusiness relTipoTrabajoSPBusiness) {
        this.relTipoTrabajoSPBusiness = relTipoTrabajoSPBusiness;
    }
}
