package es.gossan.gosbilling.comercial.mk.business;

import java.util.GregorianCalendar;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesDescuentosMKMapper;

public class AgrupacionesDescuentosMKBusiness extends AdapterBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper> implements
        IAgrupacionesDescuentosMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -7926549614605751780L;

    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AgrupacionesDescuentosMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null || dto.getCuadrante() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        if (dto.getNumCiclosDesc() == null || dto.getNumCiclosDesc().longValue() <= 0) {
            dto.setNumCiclosDesc(1l);
        }

        if (dto.getCuadrante().getId() == null) {
            cuadrantesDescuentoMKBusiness.create(dto.getCuadrante());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException {
        if (dto == null || dto.getCuadranteSelected() == null || dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            getDao().desvincularCuadrantes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void persistirRelacion(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getCuadrante() == null || dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        // validaciones de la agrupacion-cuadrante y valores por defecto.

        if (dto.getFecDesde() == null) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(GregorianCalendar.DAY_OF_YEAR, 1);
            dto.setFecDesde(gc.getTime());
        }

        if (Boolean.TRUE.equals(dto.getCuandoAplica())) {
            dto.setNumCiclosDesc(1l);
        } else {
            if (dto.getNumCiclosDesc() == null || dto.getNumCiclosDesc().longValue() <= 0) {
                dto.setNumCiclosDesc(1l);
            }
        }

        if (Boolean.TRUE.equals(dto.getTiempoAplicacion())) {
            dto.setTiempoAplicacion(null);
        }

        // Acutalizar / Crear cuadrantes
        if (dto.getCuadrante().getId() == null) {
            cuadrantesDescuentoMKBusiness.create(dto.getCuadrante());
        } else {
            cuadrantesDescuentoMKBusiness.modify(dto.getCuadrante());
        }

        // Crear relación, si existe se incremnta el codsec.
        try {
            doCreate(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    /**
     * @return the cuadrantesDescuentoMKBusiness
     */
    public ICuadrantesDescuentoMKBusiness getCuadrantesDescuentoMKBusiness() {
        return cuadrantesDescuentoMKBusiness;
    }

    /**
     * @param cuadrantesDescuentoMKBusiness
     *            the cuadrantesDescuentoMKBusiness to set
     */
    public void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }

}