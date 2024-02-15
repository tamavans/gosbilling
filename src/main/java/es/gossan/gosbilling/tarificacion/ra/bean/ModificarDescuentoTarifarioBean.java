package es.gossan.gosbilling.tarificacion.ra.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.tarificacion.ra.business.IDescuLlamadaMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class ModificarDescuentoTarifarioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3677238302575336803L;
    private static final Logger logger = Logger.getLogger(ModificarDescuentoTarifarioBean.class);

    private IPlanTarifRABusiness planTarifRABusiness;
    private IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness;
    private TarificacionWorkFlow tarificacionWorkFlow;
    private List<SelectItem> planTarifario;

    private PatDescuLlamMKRADTO dto;

    @Override
    public void init() {

        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_DESCUENTO_TARIFARIO_TITLE));
        tarificacionWorkFlow.addPaginaActual(StaticRed.MODIFICAR_DESCUENTO_TARIFARIO);
        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return ModificarDescuentoTarifarioBean.this.siguiente();
            }
        });

        dto = tarificacionWorkFlow.getPatDescuento();

        if (dto.getImpPrecio() == null) {
            dto.setImpPrecio(0d);
        }

        try {
            List<PlanTarifRADTO> aux = null;
            planTarifario = new ArrayList<SelectItem>();
            aux = planTarifRABusiness.findAll(null);
            if (aux != null && !aux.isEmpty()) {
                for (PlanTarifRADTO item : aux) {
                    planTarifario.add(new SelectItem(item.getCodPlantarif(), item.getName()));
                }
            }
            DescuLlamadaMKRADTO filtro = new DescuLlamadaMKRADTO();
            filtro.setPatronDescuento(dto);
            dto.setDescuentos(descuLlamadaMKRABusiness.find(filtro));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    // ojo se ejecuta en cada petición al servidor, ya q tiene renderizar la pantalla!
    public void onload(ComponentSystemEvent event) {
    }

    private int siguiente() {
        int outcome = -1;
        if (StringUtils.isBlank(dto.getName())) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_TARIFARIO_VAL_NOMBRE)));
        } else {
            if (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_TARIFARIO_VAL_PLAN)));
            } else {
                tarificacionWorkFlow.setPatDescuento(dto);
                outcome = 0;
            }
        }
        return outcome;
    }

    /**
     * @return the planTarifRABusiness
     */
    public IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    /**
     * @param planTarifRABusiness
     *            the planTarifRABusiness to set
     */
    public void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    /**
     * @return the tarificacionWorkFlow
     */
    public TarificacionWorkFlow getTarificacionWorkFlow() {
        return tarificacionWorkFlow;
    }

    /**
     * @param tarificacionWorkFlow
     *            the tarificacionWorkFlow to set
     */
    public void setTarificacionWorkFlow(TarificacionWorkFlow tarificacionWorkFlow) {
        this.tarificacionWorkFlow = tarificacionWorkFlow;
    }

    /**
     * @return the planTarifario
     */
    public List<SelectItem> getPlanTarifario() {
        return planTarifario;
    }

    /**
     * @param planTarifario
     *            the planTarifario to set
     */
    public void setPlanTarifario(List<SelectItem> planTarifario) {
        this.planTarifario = planTarifario;
    }

    /**
     * @return the dto
     */
    public PatDescuLlamMKRADTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(PatDescuLlamMKRADTO dto) {
        this.dto = dto;
    }

    /**
     * @return the descuLlamadaMKRABusiness
     */
    public IDescuLlamadaMKRABusiness getDescuLlamadaMKRABusiness() {
        return descuLlamadaMKRABusiness;
    }

    /**
     * @param descuLlamadaMKRABusiness
     *            the descuLlamadaMKRABusiness to set
     */
    public void setDescuLlamadaMKRABusiness(IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness) {
        this.descuLlamadaMKRABusiness = descuLlamadaMKRABusiness;
    }

}
