package es.gossan.gosbilling.tarificacion.ra.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class BuscarDescuentoTarifarioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 640453706466788798L;
    private static Logger logger = Logger.getLogger(BuscarDescuentoTarifarioBean.class);

    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private TarificacionWorkFlow tarificacionWorkFlow;

    private List<PatDescuLlamMKRADTO> list;
    private PatDescuLlamMKRADTO selected;
    private PatDescuLlamMKRADTO filtro;
    private List<SelectItem> planTarifario;

    @Override
    public void init() {
        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_DESCUENTO_TARIFARIO_TITLE));
        tarificacionWorkFlow.addPaginaActual(StaticRed.BUSCAR_DESCUENTO_TARIFARIO);
        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return BuscarDescuentoTarifarioBean.this.siguiente();
            }
        });

        selected = null;
        filtro = new PatDescuLlamMKRADTO();
        filtro.setPlanTarifario(new PlanTarifRADTO());
        try {
            List<PlanTarifRADTO> aux = null;
            list = patDescuLlamMKRABusiness.find(filtro);
            planTarifario = new ArrayList<SelectItem>();
            aux = planTarifRABusiness.findAll(null);
            if (aux != null && !aux.isEmpty()) {
                for (PlanTarifRADTO item : aux) {
                    planTarifario.add(new SelectItem(item.getCodPlantarif(), item.getName()));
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
    }

    // ojo se ejecuta en cada petición al servidor, ya q tiene renderizar la pantalla!
    public void onload(ComponentSystemEvent event) {
    }

    private int siguiente() {
        int outcome = -1;
        if (selected == null) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_SELECCIONAR_ELEMENTO)));
        } else {
            tarificacionWorkFlow.setPatDescuento(selected);
            outcome = 0;
        }
        return outcome;
    }

    public void buscar(ActionEvent evt) {
        if (StringUtils.isBlank(filtro.getName())) {
            filtro.setName(null);
        } else {
            filtro.setName("%" + filtro.getName() + "%");
        }
        try {
            list = patDescuLlamMKRABusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * @return the patDescuLlamMKRABusiness
     */
    public IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    /**
     * @param patDescuLlamMKRABusiness
     *            the patDescuLlamMKRABusiness to set
     */
    public void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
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
     * @return the list
     */
    public List<PatDescuLlamMKRADTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<PatDescuLlamMKRADTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public PatDescuLlamMKRADTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(PatDescuLlamMKRADTO selected) {
        this.selected = selected;
    }

    /**
     * @return the filtro
     */
    public PatDescuLlamMKRADTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(PatDescuLlamMKRADTO filtro) {
        this.filtro = filtro;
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

}
