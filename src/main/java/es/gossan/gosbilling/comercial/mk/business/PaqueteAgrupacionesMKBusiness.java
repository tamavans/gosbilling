package es.gossan.gosbilling.comercial.mk.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteAgrupacionesMKMapper;

public class PaqueteAgrupacionesMKBusiness extends AdapterBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper> implements
        IPaqueteAgrupacionesMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 7954104494979334246L;

    private IAgrupacionesMKBusiness agrupacionesMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el paquete");
        }

        if (dto.getAgrupacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado la agrupación");
        }

        if (dto.getAgrupacion().getId() == null) {
            agrupacionesMKBusiness.create(dto.getAgrupacion());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException {
        if (dto == null || dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmaetros");
        }

        try {
            getDao().borrarPorPaquete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the agrupacionesMKBusiness
     */
    public IAgrupacionesMKBusiness getAgrupacionesMKBusiness() {
        return agrupacionesMKBusiness;
    }

    /**
     * @param agrupacionesMKBusiness
     *            the agrupacionesMKBusiness to set
     */
    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }
}