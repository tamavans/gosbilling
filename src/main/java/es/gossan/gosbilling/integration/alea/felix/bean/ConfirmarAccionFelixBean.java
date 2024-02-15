package es.gossan.gosbilling.integration.alea.felix.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;

public class ConfirmarAccionFelixBean extends BasicBean {
    /**
     * 
     */
    private static final long serialVersionUID = 8107927731788438321L;
    private static final Logger logger = Logger.getLogger(ConfirmarAccionFelixBean.class);

    private static final String BAJA = "0", ELIMINAR = "1", ACTIVAR = "2";

    private String id;
    private String name;
    private String title;
    private String question;
    private String tipo = ""; // 0 baja cliente, 1 eliminar cliente, 2 activar cliente
    private String outcome = null;
    // business
    private IAleaBusiness aleaBusiness;

    @Override
    public void init() {
        id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        name = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());
        tipo = JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase());

        if (BAJA.equals(tipo)) {
            // baja en felix

            title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_BAJA_TITLE);
            question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_BAJA_QUESTION);
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_INFO_BAJA)));
        } else {
            if (ELIMINAR.equals(tipo)) {
                // eliminar en felix
                title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_ELIMINAR_TITLE);
                question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_ELIMINAR_QUESTION);
                outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_INFO_ELIMINAR)));
            } else {
                if (ACTIVAR.equals(tipo)) {
                    // activar felix
                    title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_ACTIVAR_TITLE);
                    question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_ACTIVAR_QUESTION);
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_FELIX_INFO_ACTIVAR)));
                } else {
                    id = null;
                }
            }
        }

        try {
            aleaBusiness.configure(new ClienteCCDTO(Long.parseLong(id)));
        } catch (RuleException | BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public String doAction() {
        try {
            outcome = null;
            if (BAJA.equals(tipo)) {
                aleaBusiness.desactivarCliente(new ClienteCCDTO(Long.parseLong(id)));
                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
            } else {
                if (ELIMINAR.equals(tipo)) {
                    aleaBusiness.eliminarCliente(new ClienteCCDTO(Long.parseLong(id)));
                    outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
                } else {
                    if (ACTIVAR.equals(tipo)) {
                        aleaBusiness.activarCliente(new ClienteCCDTO(Long.parseLong(id)));
                        outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + id;
                    }
                }
            }
            return outcome;
        } catch (Exception ex) {
            return null;
        }
    }

    public String cancelAction() {
        if (BAJA.equals(tipo) || ACTIVAR.equals(tipo)) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
        } else {
            outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
        }
        return outcome;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

}
