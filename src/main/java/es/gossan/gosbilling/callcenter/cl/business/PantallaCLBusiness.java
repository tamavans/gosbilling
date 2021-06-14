package es.gossan.gosbilling.callcenter.cl.business;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.PantallaCLMapper;

public class PantallaCLBusiness extends AdapterBasicBusiness<PantallaCLDTO, PantallaCLMapper> implements IPantallaCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -2090147131110000242L;

    private IAccionCLBusiness accionCLBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PantallaCLDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_FELIX_NOCONF));
        }

        if (StringUtils.isBlank(dto.getUrl())) {
            dto.setIndURLAlea(null);
            dto.setSiguientePantallaCLDTO(null);
        } else {
            dto.setAcciones(null);
            if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() == null) {
                this.create(dto.getSiguientePantallaCLDTO());
            }
        }
    }

    @Override
    protected void afterCreate(PantallaCLDTO dto, PantallaCLDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getAcciones() != null) {
            for (AccionCLDTO accion : dto.getAcciones()) {
                accion.setPantallaCLDTO(dto);
                if (accion.getSiguientePantalla() != null && accion.getSiguientePantalla().getId() == null
                        && !StringUtils.isBlank(accion.getTxtNombre())) {
                    accion.getSiguientePantalla().setCodAsistente(dto.getCodAsistente());
                    create(accion.getSiguientePantalla());
                }
                accionCLBusiness.create(accion);
            }
        }
    }

    @Override
    protected void beforeModify(PantallaCLDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_FELIX_NOCONF));
        }

        // tratamos el cambio a url / acciones
        List<AccionCLDTO> list = accionCLBusiness.find(new AccionCLDTO(dto));
        if (!StringUtils.isBlank(dto.getUrl())) {
            // tenía acciones,las borramos.
            if (list != null && !list.isEmpty()) {
                for (AccionCLDTO a : list) {
                    accionCLBusiness.delete(a);
                }
            }
            if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() == null) {
                this.create(dto.getSiguientePantallaCLDTO());
            }
        } else {
            dto.setUrl(null);
            dto.setIndURLAlea(null);
            dto.setSiguientePantallaCLDTO(null);

            Map<Long, AccionCLDTO> mapList = UtilsEnum.instance.list2Map(list);
            if (dto.getAcciones() != null) {
                for (AccionCLDTO a : dto.getAcciones()) {
                    if (a.getSiguientePantalla() != null && a.getSiguientePantalla().getId() == null) {
                        a.getSiguientePantalla().setCodAsistente(dto.getCodAsistente());
                        create(a.getSiguientePantalla());
                    }
                    if (mapList.containsKey(a.getId())) {
                        mapList.remove(a.getId());
                        accionCLBusiness.modify(a);
                    } else {
                        accionCLBusiness.create(a);
                    }
                }
            }

            for (AccionCLDTO ele : mapList.values()) {
                accionCLBusiness.delete(ele);
            }
        }
    }

    @Override
    protected void beforeDelete(PantallaCLDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            // actualizar a null pantallas que llame a esta pantalla
            getDao().updateToDelPantallas(dto);
            // actualizar a null acciones q llamen a esta pantalla
            getDao().updateToDelAcciones(dto);
            // actualizar a null asistente que llame a esta pantalla
            getDao().updateToDelAsistente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        List<AccionCLDTO> list = accionCLBusiness.find(new AccionCLDTO(dto));
        if (list != null && !list.isEmpty()) {
            for (AccionCLDTO ele : list) {
                accionCLBusiness.delete(ele);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteAll(Long codAsistente) throws RuleException, BusinessException {

        List<PantallaCLDTO> pantallas;

        pantallas = this.find((new PantallaCLDTO()).setCodAsistenteObject(codAsistente));

        for (PantallaCLDTO pantalla : pantallas) {
            delete(pantalla);
        }
    }

    /**
     * @return the accionCLBusiness
     */
    public final IAccionCLBusiness getAccionCLBusiness() {
        return accionCLBusiness;
    }

    /**
     * @param accionCLBusiness
     *            the accionCLBusiness to set
     */
    public final void setAccionCLBusiness(IAccionCLBusiness accionCLBusiness) {
        this.accionCLBusiness = accionCLBusiness;
    }

}