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
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear descuentos tarifariso
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearDescuentoTarifarioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private static final Logger logger = Logger.getLogger(CrearDescuentoTarifarioBean.class);

    private IPlanTarifRABusiness planTarifRABusiness;
    private TarificacionWorkFlow tarificacionWorkFlow;
    private PatDescuLlamMKRADTO dto = null;
    private List<SelectItem> plantarifario;

    @Override
    public void init() {

        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_TARIFARIO));
        tarificacionWorkFlow.addPaginaActual(StaticRed.CREAR_DESCUENTO_TARIFARIO);

        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearDescuentoTarifarioBean.this.accionSiguiente();
            }
        });

        try {
            List<PlanTarifRADTO> list = null;
            list = planTarifRABusiness.findAll(null);
            plantarifario = new ArrayList<SelectItem>();
            if (list != null && !list.isEmpty()) {
                for (PlanTarifRADTO item : list) {
                    plantarifario.add(new SelectItem(item.getCodPlantarif(), item.getName()));
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        dto = new PatDescuLlamMKRADTO();
        dto.setPlanTarifario(new PlanTarifRADTO());
        dto.setImpPrecio(0d);

    }

    public void onload(ComponentSystemEvent event) {
    }

    private int accionSiguiente() {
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
        // validar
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
     * @return the plantarifario
     */
    public List<SelectItem> getPlantarifario() {
        return plantarifario;
    }

    /**
     * @param plantarifario
     *            the plantarifario to set
     */
    public void setPlantarifario(List<SelectItem> plantarifario) {
        this.plantarifario = plantarifario;
    }

}
