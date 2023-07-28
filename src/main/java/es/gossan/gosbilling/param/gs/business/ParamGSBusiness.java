package es.gossan.gosbilling.param.gs.business;

import java.io.Serializable;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;

public class ParamGSBusiness extends AdapterBasicBusiness<ParamGSDTO, ParamGSMapper> implements IParamGSBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 184564712250334402L;

    private CacheGSParamService cacheGSParamService;

    public void init() {
    }

    @Override
    protected void beforeCreate(ParamGSDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getTipo() == null) {
            dto.setTipo(TipoGSEnum.SIMPLE.getValue());
        }
        if (StringUtils.isBlank(dto.getToken())) {
            dto.setToken(",");
        }
    }

    @Override
    protected void beforeModify(ParamGSDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getKey())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public ParamGSDTO findById(ParamGSDTO dto) throws BusinessException, RuleException {

        if (dto != null && !StringUtils.isBlank(dto.getKey())) {
            Optional<ParamGSDTO> param = cacheGSParamService.getParam(dto.getKey());

            if (param.isPresent())
                return param.get();
        }
        return null;
    }

    @Override
    protected void afterModify(ParamGSDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        cacheGSParamService.setParam(dto);
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        } else {
            return obtenerParametro(parametro.getKey());
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro) throws BusinessException {

        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        }

        try {
            ParamGSDTO dto = new ParamGSDTO();
            dto.setKey(parametro);
            dto = findById(dto);
            setValorMultiple(dto);
            return dto;
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void setValorMultiple(ParamGSDTO dto) {
        if (dto != null && !StringUtils.isBlank(dto.getValor()) && !StringUtils.isBlank(dto.getToken()) && dto.getTipo() != null
                && dto.getTipo().getValue() == TipoGSEnum.MULTIPLE.getValue()) {
            dto.setValorMultiple(dto.getValor().split(dto.getToken()));
        }
    }

    public void setCacheGSParamService(CacheGSParamService cacheGSParamService) {
        this.cacheGSParamService = cacheGSParamService;
    }

}