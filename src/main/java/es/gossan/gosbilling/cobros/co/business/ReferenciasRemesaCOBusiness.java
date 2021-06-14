package es.gossan.gosbilling.cobros.co.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;
import es.gossan.gosbilling.cobros.co.mapper.ReferenciasRemesaCOMapper;

public class ReferenciasRemesaCOBusiness extends AdapterBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper>
        implements IReferenciasRemesaCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7521548805624822137L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getRefRemesa())) {
            dto.setRefRemesa(generaRefRemesa(dto));
        }
    }

    /**
     * @param dto
     * @return
     */
    public final String generaRefRemesa(ReferenciasRemesaCODTO dto) {
        return (new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())) + new DecimalFormat("0000000000").format(dto.getCodCliente());
    }

    @Override
    protected void beforeFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            getDao().actualizarCuenta(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            return getDao().tipoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            getDao().eliminarMandato(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}