package es.gossan.gosbilling.tarificacion.ra.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPTarifDTarifServiciosRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PTarifDTarifServiciosRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerPTarifDTarifServiciosBean extends CRUDBean<PTarifDTarifServiciosRADTO, IPTarifDTarifServiciosRABusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;

    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(ManagerPTarifDTarifServiciosBean.class);

    /**
     * Negocio acceso a los tipos de conceptos.
     */
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;

    private List<SelectItem> paquetes;
    private List<SelectItem> serviciosOpcionales;
    private List<SelectItem> planesTarifarios;
    private List<SelectItem> descuentosTarifarios;
    private List<PTarifDTarifServiciosRADTO> filteredValue;

    @Override
    public void init() {

        setList(new ArrayList<PTarifDTarifServiciosRADTO>());

        try {
            paquetes = UtilsEnum.instance.parser2SelectItem(paquetesMKBusiness.findAll(null));
            planesTarifarios = parser2SelectItemPlanesTarifario(planTarifRABusiness.findAll(null));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        clean(null);
        super.typeSearch = MODE_FIND.ALL;
        find();
    }

    /*
     * Creo una función específica para los planes tarifarios porque el identificador en lugar se ser la propiedad "id" es "CodPlantarif"
     */
    private List<SelectItem> parser2SelectItemPlanesTarifario(List<PlanTarifRADTO> list) {
        List<SelectItem> result = new ArrayList<SelectItem>();
        if (list != null && !list.isEmpty()) {
            for (PlanTarifRADTO dto : list) {
                result.add(new SelectItem(dto.getCodPlantarif(), dto.getName()));
            }
        }
        return result;
    }

    public void clean(ActionEvent event) {

        if (event != null) {
            FormReset.instance.cleanFields(event);
        }

        setDto(new PTarifDTarifServiciosRADTO());

        getDto().setPaqueteMKDTO(new PaquetesMKDTO());
        getDto().setServicioMKDTO(new ServiciosMKDTO());
        getDto().setPlanTarifarioRADTO(new PlanTarifRADTO());
        getDto().setPatronDescuentoMKRADTO(new PatDescuLlamMKRADTO());

        setCriteria(new PTarifDTarifServiciosRADTO());
    }

    public void handlePlanTarifarioSelectOne() {
        PatDescuLlamMKRADTO descuentoTarifarioDTO;

        try {
            if (getDto().getPlanTarifarioRADTO().getCodPlantarif() == null) {
                descuentosTarifarios = new ArrayList<SelectItem>();
            } else {
                descuentoTarifarioDTO = new PatDescuLlamMKRADTO();
                descuentoTarifarioDTO.setPlanTarifario(new PlanTarifRADTO(getDto().getPlanTarifarioRADTO().getCodPlantarif()));

                descuentosTarifarios = UtilsEnum.instance.parser2SelectItem(patDescuLlamMKRABusiness.find(descuentoTarifarioDTO));
            }
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
        } catch (RuleException e) {
            log.error(e.getMessage(), e);
        } catch (Throwable t) {
            log.error(t.getMessage(), t);
        }
    }

    public void handlePaqueteSelectOne() {
        ServiciosMKDTO servicioDTO;

        try {
            if (getDto().getPaqueteMKDTO().getId() == null) {
                serviciosOpcionales = new ArrayList<SelectItem>();
            } else {
                servicioDTO = new ServiciosMKDTO();
                servicioDTO.setPaquete(getDto().getPaqueteMKDTO().getId());
                servicioDTO.setOpcional(1);

                serviciosOpcionales = UtilsEnum.instance.parser2SelectItem(serviciosMKBusiness.find(servicioDTO));
            }
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
        } catch (RuleException e) {
            log.error(e.getMessage(), e);
        } catch (Throwable t) {
            log.error(t.getMessage(), t);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                clean(null);
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void prepareModify() {
        super.prepareModify();

        if (getDto().getPaqueteMKDTO() == null) {
            getDto().setPaqueteMKDTO(new PaquetesMKDTO());
        }

        if (getDto().getServicioMKDTO() == null) {
            getDto().setServicioMKDTO(new ServiciosMKDTO());
        }

        if (getDto().getPlanTarifarioRADTO() == null) {
            getDto().setPlanTarifarioRADTO(new PlanTarifRADTO());
        }

        if (getDto().getPatronDescuentoMKRADTO() == null) {
            getDto().setPatronDescuentoMKRADTO(new PatDescuLlamMKRADTO());
        }

        if (getDto().getPaqueteMKDTO().getId() != null) {
            handlePaqueteSelectOne();
        }
        if (!StringUtils.isBlank(getDto().getPlanTarifarioRADTO().getCodPlantarif())) {
            handlePlanTarifarioSelectOne();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return log;
    }

    public final IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public final IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    public final IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public final List<SelectItem> getPaquetes() {
        return paquetes;
    }

    public final List<SelectItem> getServiciosOpcionales() {
        return serviciosOpcionales;
    }

    public final List<SelectItem> getPlanesTarifarios() {
        return planesTarifarios;
    }

    public final List<SelectItem> getDescuentosTarifarios() {
        return descuentosTarifarios;
    }

    public final void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public final void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    public final void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public final void setPaquetes(List<SelectItem> paquetes) {
        this.paquetes = paquetes;
    }

    public final void setServiciosOpcionales(List<SelectItem> serviciosOpcionales) {
        this.serviciosOpcionales = serviciosOpcionales;
    }

    public final void setPlanesTarifarios(List<SelectItem> planesTarifarios) {
        this.planesTarifarios = planesTarifarios;
    }

    public final void setDescuentosTarifarios(List<SelectItem> descuentosTarifarios) {
        this.descuentosTarifarios = descuentosTarifarios;
    }

    public final List<PTarifDTarifServiciosRADTO> getFilteredValue() {
        return filteredValue;
    }

    public final void setFilteredValue(List<PTarifDTarifServiciosRADTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

    public final IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    public final void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
    }
}
