package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IAsistenteCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class SeleccionarAsistente extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4948929417583401718L;

    private static final Logger logger = Logger.getLogger(SeleccionarAsistente.class);

    private IAsistenteCLBusiness asistenteCLBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    private List<AsistenteCLDTO> list = null;
    private AsistenteCLDTO selected = null;
    private ClienteCCDTO cliente = null;
    /**
     * Filtro para txtNombre
     */
    private String filtro;

    public void init() {
        try {
            cliente = clienteCCBusiness
                    .findById(new ClienteCCDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()))));
        } catch (Exception e) {
            cliente = null;
        }
        try {
            list = asistenteCLBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void buscar(ActionEvent evt) {
        try {
            if (filtro == null) {
                list = asistenteCLBusiness.findAll(null);
            } else {
                list = asistenteCLBusiness.find(new AsistenteCLDTO("%" + filtro + "%"));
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

    public void preparaAsistente(ActionEvent evt) {
        selected = (AsistenteCLDTO) evt.getComponent().getAttributes().get("ele");
    }

    public String lanzarAsistente() {
        String outcome;
        if (selected != null) {
            outcome = StaticRed.CALL_CENTER_VISTA_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(selected.getId()) + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(cliente.getId());
        } else {
            outcome = null;
        }
        return outcome;
    }

    /**
     * @return the clienteCCBusiness
     */
    public final IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public final void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the list
     */
    public final List<AsistenteCLDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<AsistenteCLDTO> list) {
        this.list = list;
    }

    /**
     * @return the cliente
     */
    public final ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public final void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the asistenteCLBusiness
     */
    public final IAsistenteCLBusiness getAsistenteCLBusiness() {
        return asistenteCLBusiness;
    }

    /**
     * @param asistenteCLBusiness
     *            the asistenteCLBusiness to set
     */
    public final void setAsistenteCLBusiness(IAsistenteCLBusiness asistenteCLBusiness) {
        this.asistenteCLBusiness = asistenteCLBusiness;
    }

    /**
     * @return the filtro
     */
    public final String getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public final void setFiltro(String filtro) {
        this.filtro = filtro;
    }

}
