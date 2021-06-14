package es.gossan.gosbilling.comercial.mk.business;

import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.comercial.mk.mapper.GRPServicioConceptoMapper;

public class GRPServicioConceptoBusiness extends AdapterBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper> implements
        IGRPServicioConceptoBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2607739961964954031L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(GRPServicioConceptoDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        GRPServicioConceptoDTO filtro = obtenerIntervalo(dto);
        if (filtro != null) {
            if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecDesde()) < 0) {
                // Si la fecha es inferior al intervalo
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(filtro.getFecDesde());
                gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                dto.setFecHasta(gc.getTime());
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecHasta()) > 0) {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecDesde());
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);

                    GRPServicioConceptoDTO sc = new GRPServicioConceptoDTO();
                    sc.setConcepto(dto.getConcepto());
                    sc.setFecHasta(gc.getTime());

                    try {
                        getDao().actualizarUltima(sc);
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                    }
                } else {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_GRP_SERVICIO_CONCEPTO));
                }
            }
        }
    }

    @Override
    protected void beforeModify(GRPServicioConceptoDTO dto) throws RuleException, BusinessException {
        dto.setId(0l);
        super.beforeModify(dto);
    }

    @Override
    protected void beforeDelete(GRPServicioConceptoDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void delete(GRPServicioConceptoDTO dto) throws BusinessException, RuleException {
        super.delete(dto);
        if ((dto.getConcepto() == null || dto.getConcepto().getId() == null)
                && (dto.getGrupoServicio() == null || dto.getGrupoServicio().getId() == null)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException {
        GRPServicioConceptoDTO ele = null;
        List<GRPServicioConceptoDTO> list = null;

        try {
            if (dto != null && dto.getConcepto() != null && dto.getConcepto().getId() != null) {
                list = getDao().obtenerIntervalo(dto);

                if (list != null && !list.isEmpty()) {
                    ele = list.get(0);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return ele;
    }
}