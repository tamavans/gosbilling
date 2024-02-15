package es.gossan.gosbilling.tarificacion.ra.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.tarificacion.ra.business.IDescuLlamadaMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

public class BuscarDescuentoLlamada extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5680481059580970050L;

    private static final Logger logger = Logger.getLogger(BuscarDescuentoLlamada.class);

    private TarificacionWorkFlow tarificacionWorkFlow;
    private IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness;
    private List<DescuLlamadaMKRADTO> list;
    private List<DescuLlamadaMKRADTO> selected;

    @Override
    public void init() {
        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_DESCUENTO_LLAMADAS_TITLE));
        tarificacionWorkFlow.addPaginaActual(StaticRed.BUSCAR_DESCUENTO_LLAMADAS);

        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return BuscarDescuentoLlamada.this.siguiente(); // Continuar
            }
        });

        try {
            list = descuLlamadaMKRABusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    private int siguiente() {
        if (selected != null && !selected.isEmpty()) {
            List<DescuLlamadaMKRADTO> listItem = new ArrayList<DescuLlamadaMKRADTO>();
            for (DescuLlamadaMKRADTO item : selected) {
                item.setPatronDescuento(tarificacionWorkFlow.getPatDescuento());
                listItem.add(item);
            }
            tarificacionWorkFlow.getPatDescuento().setDescuentos(listItem);
        }
        return 0;
    }

    /**
     * @return the list
     */
    public List<DescuLlamadaMKRADTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<DescuLlamadaMKRADTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public List<DescuLlamadaMKRADTO> getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(List<DescuLlamadaMKRADTO> selected) {
        this.selected = selected;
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
