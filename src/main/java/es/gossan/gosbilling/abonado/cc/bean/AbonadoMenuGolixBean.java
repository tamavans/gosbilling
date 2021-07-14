package es.gossan.gosbilling.abonado.cc.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosSClientesDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.ClienteDTO;
import es.gossan.it.golix.client.model.DeviceConfiguration;

public final class AbonadoMenuGolixBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -8868950529257737717L;
    private static Logger logger = Logger.getLogger(AbonadoMenuGolixBean.class);

    private IGolixBusiness golixBusiness;

    private AbonadoMenuGolixBean() {

    }

    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

    private AbonadosCCDTO getAbonadoFromContext(FacesContext context) {
        return context.getApplication().evaluateExpressionGet(context, "#{cc.attrs.bean}", AbonadosSClientesDTO.class);
    }

    public void confirmarReserva() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            AbonadosCCDTO abonado = getAbonadoFromContext(context);

            ClienteDTO cliente = new ClienteDTO();

            cliente.setIdExterno(golixBusiness.generarIdExterno(abonado));

            List<Cliente> listCliente = golixBusiness.buscarCliente(cliente);

            if (listCliente == null || listCliente.isEmpty()) {
                throw new RuleException("No se ha encontrado el cliente en Golix");
            }

            if (listCliente.size() > 1) {
                throw new RuleException("Se ha econtrado más de un cliente en Golix para el mismo identificador");
            }

            DeviceConfiguration deviceConfiguration = new DeviceConfiguration();

            deviceConfiguration.setCliente(listCliente.get(0));

            golixBusiness.confirmarReserva(deviceConfiguration);

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cancelarReserva() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            AbonadosCCDTO abonado = getAbonadoFromContext(context);

            ClienteDTO cliente = new ClienteDTO();

            cliente.setIdExterno(golixBusiness.generarIdExterno(abonado));

            List<Cliente> listCliente = golixBusiness.buscarCliente(cliente);

            if (listCliente == null || listCliente.isEmpty()) {
                throw new RuleException("No se ha encontrado el cliente en Golix");
            }

            if (listCliente.size() > 1) {
                throw new RuleException("Se ha econtrado más de un cliente en Golix para el mismo identificador");
            }

            golixBusiness.cancelarReserva(listCliente.get(0).getId());

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

}
