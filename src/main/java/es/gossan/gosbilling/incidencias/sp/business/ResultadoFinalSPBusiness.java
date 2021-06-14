package es.gossan.gosbilling.incidencias.sp.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.ResultadoFinalSPMapper;
import es.gossan.gosbilling.param.sp.business.IRelTipoResultadoSPBusiness;
import es.gossan.gosbilling.param.sp.dto.RelTipoResultadoSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ResultadoFinalSPBusiness extends AdapterBasicBusiness<ResultadoFinalSPDTO, ResultadoFinalSPMapper> implements IResultadoFinalSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8311899439482436567L;

    private IRelTipoResultadoSPBusiness relTipoResultadoSPBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    @Override
    protected void beforeModify(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    private void validarDTO(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta parametros");
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESULTADOS_INCIDENCIAS_VAL_NAME));
        }

        Long count = null;
        try {
            count = getDao().existe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (count != null && count.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESULTADOS_INCIDENCIAS_VAL_NAME_EXISTS));
        }

        if (dto.getTipos() != null && !dto.getTipos().isEmpty()) {
            for (TiposSPDTO t : dto.getTipos()) {
                if (t.getId() == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
                }
            }
        }
    }

    @Override
    protected void afterCreate(ResultadoFinalSPDTO dto, ResultadoFinalSPDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoResultadoSPBusiness.create(new RelTipoResultadoSPDTO(tipo, created));
        }
    }

    @Override
    protected void afterModify(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        relTipoResultadoSPBusiness.delete(new RelTipoResultadoSPDTO(null, dto));
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoResultadoSPBusiness.create(new RelTipoResultadoSPDTO(tipo, dto));
        }
    }

    @Override
    protected void beforeDelete(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_RESULTADO));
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
    protected void afterDelete(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        relTipoResultadoSPBusiness.delete(new RelTipoResultadoSPDTO(null, dto));
    }

    public IRelTipoResultadoSPBusiness getRelTipoResultadoSPBusiness() {
        return relTipoResultadoSPBusiness;
    }

    public void setRelTipoResultadoSPBusiness(IRelTipoResultadoSPBusiness relTipoResultadoSPBusiness) {
        this.relTipoResultadoSPBusiness = relTipoResultadoSPBusiness;
    }

}