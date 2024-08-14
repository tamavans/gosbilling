package es.gossan.gosbilling.param.gs.business;

import java.io.Serializable;
import java.sql.SQLException;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;

public class SHDParamGSBusiness extends AdapterBasicBusiness<ParamGSDTO, ParamGSMapper> implements IParamGSBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 184564712250334402L;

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
    protected void beforeFindById(ParamGSDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getKey())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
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
        } else {
            ParamGSDTO dto = new ParamGSDTO();
            dto.setKey(parametro);
            try {
                dto = getDao().getById(dto);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(e.getMessage(), e);
            }

            return dto;
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(FinalParamGSEnum parametro, Filters filters) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro, Filters filters) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

    @Override
    public String obtenerValor(FinalParamGSEnum parametro) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

    @Override
    public String obtenerValor(String parametro) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

    @Override
    public String obtenerValor(FinalParamGSEnum parametro, String defecto) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

    @Override
    public String obtenerValor(String parametro, String defecto) throws BusinessException {
        throw new NotImplementedException("Método obtenerParametro no implementado");
    }

}