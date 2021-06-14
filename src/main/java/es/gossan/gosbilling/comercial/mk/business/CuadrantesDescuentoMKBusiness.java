package es.gossan.gosbilling.comercial.mk.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.RegCuadranteDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.CuadrantesDescuentoMKMapper;

public class CuadrantesDescuentoMKBusiness extends AdapterBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper> implements
        ICuadrantesDescuentoMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -2097093800543971471L;

    private IRegCuadranteDescuentoMKBusiness regCuadranteDescuentoMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getIndNatural() == null) {
            // IND_NATURAL NUMBER(1,0) No 0
            dto.setIndNatural(0);
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            // IND_TIPO_REF VARCHAR2(1 BYTE) No 'S'
            dto.setIndTipoRef("S");
        }

        if (StringUtils.isBlank(dto.getIndTipoUmbral())) {
            // IND_TIPO_UMBRAL VARCHAR2(1 BYTE) No 'M'
            dto.setIndTipoUmbral("M");
            // BUSINESS_CUADRANTE_VAL_TUMB
        }

        if (!"V".equalsIgnoreCase(dto.getIndTipoUmbral()) && !"M".equalsIgnoreCase(dto.getIndTipoUmbral())) {
            // business exception por ser un valor que
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_TUMB_VALORES));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_NOMBRE));
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_SERVICIO));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_FEC_DESDE));
        }

    }

    @Override
    protected void afterCreate(CuadrantesDescuentoMKDTO dto, CuadrantesDescuentoMKDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        try {
            if (dto.getRegCuadrantes() != null && !dto.getRegCuadrantes().isEmpty()) {
                for (RegCuadranteDescuentoMKDTO item : dto.getRegCuadrantes()) {
                    item.setCuadrante(dto);
                    regCuadranteDescuentoMKBusiness.create(item);
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException re) {
            dto.setId(null);
            throw re;
        }
    }

    @Override
    protected void beforeModify(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (dto.getIndNatural() == null) {
            // IND_NATURAL NUMBER(1,0) No 0
            dto.setIndNatural(0);
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            // IND_TIPO_REF VARCHAR2(1 BYTE) No 'S'
            dto.setIndTipoRef("S");
        }

        if (StringUtils.isBlank(dto.getIndTipoUmbral())) {
            // IND_TIPO_UMBRAL VARCHAR2(1 BYTE) No 'M'
            dto.setIndTipoUmbral("M");
            // BUSINESS_CUADRANTE_VAL_TUMB
        }

        if (!"V".equalsIgnoreCase(dto.getIndTipoUmbral()) && !"M".equalsIgnoreCase(dto.getIndTipoUmbral())) {
            // business exception por ser un valor que
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_TUMB_VALORES));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_NOMBRE));
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_SERVICIO));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_FEC_DESDE));
        }
    }

    @Override
    protected void afterModify(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        try {
            if (dto.getRegCuadrantes() != null && !dto.getRegCuadrantes().isEmpty()) {
                for (RegCuadranteDescuentoMKDTO item : dto.getRegCuadrantes()) {
                    item.setCuadrante(dto);
                    regCuadranteDescuentoMKBusiness.modify(item);
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException re) {
            dto.setId(null);
            throw re;
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerPaqueteCuadrante(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerAgrupacionCuadrante(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().eliminarPorServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the regCuadranteDescuentoMKBusiness
     */
    public IRegCuadranteDescuentoMKBusiness getRegCuadranteDescuentoMKBusiness() {
        return regCuadranteDescuentoMKBusiness;
    }

    /**
     * @param regCuadranteDescuentoMKBusiness
     *            the regCuadranteDescuentoMKBusiness to set
     */
    public void setRegCuadranteDescuentoMKBusiness(IRegCuadranteDescuentoMKBusiness regCuadranteDescuentoMKBusiness) {
        this.regCuadranteDescuentoMKBusiness = regCuadranteDescuentoMKBusiness;
    }
}