package es.gossan.gosbilling.alarmas.ra.bean;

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
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class BuscarAlarmasBean extends BasicBean {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 4549929393463269539L;

    private static Logger logger = Logger.getLogger(BuscarAlarmasBean.class);

    private IAlarmasRABusiness alarmasRABusiness;
    private IClienteCCBusiness clienteCCBusiness;

    private ClienteCCDTO cliente;
    private List<AlarmasRADTO> alarmas;
    private AlarmasRADTO selected;

    @Override
    public void init() {
        try {
            AlarmasRADTO filtro = processRequest();
            if (filtro != null && filtro.getCliente() != null && filtro.getCliente().getId() != null) {
                cliente = new ClienteCCDTO(filtro.getCliente().getId());
                cliente = clienteCCBusiness.findById(cliente);
                alarmas = alarmasRABusiness.find(filtro);
                filtro = null;
            }
            selected = null;
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        } catch (RuleException re) {
            logger.debug(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
        }
    }

    private AlarmasRADTO processRequest() {
        AlarmasRADTO alarma = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                alarma = new AlarmasRADTO();
                alarma.setCliente(new ClienteCCDTO());
                alarma.getCliente().setId(Long.parseLong(sid));
            } catch (Exception ex) {
                alarma = null;
            }
        }
        return alarma;
    }

    public String modificar() {
        String outcome = null;
        if (selected != null) {
            outcome = StaticRed.EDITAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(selected.getId()) + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(cliente.getId());
        }
        return outcome;
    }

    public void eliminar(ActionEvent event) {
        if (selected != null) {
            try {
                alarmasRABusiness.delete(selected);
                alarmas.remove(selected);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (RuleException re) {
                logger.debug(re.getMessage(), re);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
            }
        }
    }

    public void redireccionCliente(ActionEvent event) {
        // Nada que hacer aquí, lo implementamos para cumplir con la interfaz del componente xhtml.
    }

    public String redireccion() {
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            return StaticRed.EDITAR_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + cliente.getId()
                    + StaticRed.AND + "codSec=" + cliente.getCodSec();
        } else {
            return null;
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public String crearAlarma() {
        return StaticRed.EDITAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the alarmas
     */
    public List<AlarmasRADTO> getAlarmas() {
        return alarmas;
    }

    /**
     * @param alarmas
     *            the alarmas to set
     */
    public void setAlarmas(List<AlarmasRADTO> alarmas) {
        this.alarmas = alarmas;
    }

    /**
     * @return the alarmasRABusiness
     */
    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    /**
     * @param alarmasRABusiness
     *            the alarmasRABusiness to set
     */
    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the selected
     */
    public AlarmasRADTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AlarmasRADTO selected) {
        this.selected = selected;
    }

}
