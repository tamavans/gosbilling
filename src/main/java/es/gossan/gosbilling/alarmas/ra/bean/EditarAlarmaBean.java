package es.gossan.gosbilling.alarmas.ra.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.business.IProvisionRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class EditarAlarmaBean extends BasicAlarmaBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -822374497920412107L;
    private static final Logger logger = Logger.getLogger(EditarAlarmaBean.class);

    private IAlarmasRABusiness alarmasRABusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IProvisionRABusiness provisionRABusiness;

    private List<SelectItem> abonados;
    private String outcome = null;

    @Override
    public void init() {
        try {
            dto = processRequest();
            if (dto != null) {
                dto = alarmasRABusiness.findById(dto);
                dto.setCliente(clienteCCBusiness.findById(dto.getCliente()));
                editar = true;
            } else {
                editar = false;
                dto = new AlarmasRADTO();
                dto.setCliente(new ClienteCCDTO());
                String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
                if (!StringUtils.isBlank(codCliente)) {
                    try {
                        dto.getCliente().setId(Long.parseLong(codCliente));
                    } catch (Exception ex) {
                        dto = null;
                    }
                    if (dto != null) {
                        dto.setCliente(clienteCCBusiness.findById(dto.getCliente()));
                    }
                } else {
                    dto = null;
                }
            }

            if (dto != null) {
                AbonadosCCDTO filtro = new AbonadosCCDTO();
                filtro.setCliente(dto.getCliente());
                List<AbonadosCCDTO> elist = abonadosCCBusiness.obtenerAbonadosCombo(filtro);
                filtro = null;
                if (elist != null && !elist.isEmpty()) {
                    abonados = new ArrayList<SelectItem>();
                    for (AbonadosCCDTO item : elist) {
                        abonados.add(new SelectItem(item.getId(), item.getTxtTerminal()));
                    }
                }
                formasPago = new ArrayList<SelectItem>();
                formasPago
                        .add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "1")));
                formasPago
                        .add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "0")));
                enableVolver = true;
            }

            provision = UtilsEnum.instance.parser2SelectItem(provisionRABusiness.findAll(null));
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private AlarmasRADTO processRequest() {
        String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        AlarmasRADTO item = null;
        try {
            item = new AlarmasRADTO();
            item.setId(Long.parseLong(id));
        } catch (Exception ex) {
            item = null;
        }
        return item;
    }

    public void guardar(ActionEvent event) {
        try {
            outcome = null;
            if (!editar) {
                alarmasRABusiness.create(dto);
                outcome = StaticRed.BUSCAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + String.valueOf(dto.getCliente().getId());
            } else {
                alarmasRABusiness.modify(dto);
                outcome = StaticRed.BUSCAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + String.valueOf(dto.getCliente().getId());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String volver() {
        return StaticRed.BUSCAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(dto.getCliente().getId());
    }

    public String redireccion() {
        return outcome;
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
     * @return the abonadosCCBusiness
     */
    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    /**
     * @return the abonados
     */
    public List<SelectItem> getAbonados() {
        return abonados;
    }

    /**
     * @param abonados
     *            the abonados to set
     */
    public void setAbonados(List<SelectItem> abonados) {
        this.abonados = abonados;
    }

    /**
     * @return the provisionRABusiness
     */
    public IProvisionRABusiness getProvisionRABusiness() {
        return provisionRABusiness;
    }

    /**
     * @param provisionRABusiness
     *            the provisionRABusiness to set
     */
    public void setProvisionRABusiness(IProvisionRABusiness provisionRABusiness) {
        this.provisionRABusiness = provisionRABusiness;
    }

}
