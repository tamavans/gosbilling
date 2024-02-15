package es.gossan.gosbilling.abonado.cc.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.ICambiarAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.ChangeSubscriberAteneaBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.lucene.bean.GosLuCliente;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;
import es.gossan.gosbilling.provision.pr.bean.IProvisionStatus;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class CambiarAbonadoClienteBean extends BasicBean {

    private static final long serialVersionUID = 2899391332719208517L;

    private static Logger logger = Logger.getLogger(CambiarAbonadoClienteBean.class);

    private ChangeSubscriberAteneaBusiness changeSubscriberAteneaBusiness;
    private IProvisionStatus provisionStatus;
    private IGosLuceneBusiness gosLuceneBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness;

    private GosLuceneDataDTO selected;
    private ClienteCCDTO origenCustomer = null;
    private AbonadosCCDTO origenSubscriber;
    private boolean mostrar;
    private CallBackAction cba;

    // popup Confirmación.
    private String messageConfirmacion = null;
    private boolean mostrarConfirmacion = false;

    @Override
    public void init() {
        // No hacemos nada
    }

    public List<GosLuceneDataDTO> complete(String query) {
        List<GosLuceneDataDTO> list = null;
        GosLuceneQueryDTO queryDto = new GosLuceneQueryDTO();

        if (!StringUtils.isEmpty(query)) {
            queryDto.setQueryString(query.trim());
            try {
                list = gosLuceneBusiness.search(queryDto, new String[] { GosLuCliente.COD_CLIENTE.getValue(), GosLuCliente.NOMBRE.getValue(),
                        GosLuCliente.PRIMER_APELLIDO.getValue(), GosLuCliente.SEGUNDO_APELLIDO.getValue() });
            } catch (RuleException e) {
                list = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return list;
    }

    /**
     * 
     * @param codAbonado
     * @param cba
     *            lo llama si el codigo de abonado es traspasado.
     */
    public void abrir(ClienteCCDTO origen, AbonadosCCDTO subscriber, CallBackAction cba) {
        mostrar = true;
        this.origenSubscriber = subscriber;
        this.cba = cba;
        this.origenCustomer = origen;
    }

    public void cerrar() {
        mostrar = false;
    }

    public void realizarAccion(ActionEvent evt) {
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.CONFIRMACION, false);
        mostrar = true;
        if (selected != null) {

            // validación root

            if (origenSubscriber.getCodAbonadoPadre() != null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CHANGE_CUSTOMER_SUBSCRIBER_REQUIRED_FATHER)));
            } else {

                if (!isSubscriberLocked(origenSubscriber)) {

                    try {

                        AbonadosCCDTO abonado = new AbonadosCCDTO();
                        abonado.setId(origenSubscriber.getId());
                        abonado.setCliente(selected.getCliente());
                        boolean origenFacturado = false;
                        boolean destinoFacturado = false;

                        ClienteCCDTO destinoCustomer = clienteCCBusiness.findById(selected.getCliente());

                        origenFacturado = clientesBIBusiness.estaFacturadoElPeriodoActual(origenCustomer);

                        destinoFacturado = clientesBIBusiness.estaFacturadoElPeriodoActual(destinoCustomer);

                        if (!mostrarConfirmacion && origenFacturado && !destinoFacturado) {
                            // Aviso Confirmación: Este abonado ha sido facturado y está apunto de moverlo a un cliente que no ha sido facturado. Si
                            // continua
                            // y factura el cliente en el periodo actual se volverá a facturar el abonado.
                            messageConfirmacion = UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_ORIG_FACT);
                            mostrarConfirmacion = true;
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.CONFIRMACION, true);
                        } else {
                            if (!mostrarConfirmacion && !origenFacturado && destinoFacturado) {
                                // Aviso Confirmación: Este abonado no ha sido facturado y está apunto de moverlo a un cliente que ha sido facturado.
                                // Si
                                // continua, el abonado no se facturará para el periodo actual.
                                messageConfirmacion = UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_DEST_FACT);
                                mostrarConfirmacion = true;
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.CONFIRMACION, true);
                            } else {

                                if (provisionStatus.isActive(ProvisionEnum.ATENEA)) {
                                    changeSubscriberAteneaBusiness.changeCustomer(abonado);
                                } else {
                                    cambiarAbonadosCCBusiness.cambiarAbonadoCliente(abonado);
                                }

                                mostrarConfirmacion = false;
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_INFO,
                                                        selected.getCliente().getTxtNombre()
                                                                + (!StringUtils.isBlank(selected.getCliente().getTxtApellido())
                                                                        ? " " + selected.getCliente().getTxtApellido()
                                                                        : "")
                                                                + (!StringUtils.isBlank(selected.getCliente().getTxtLastApellido())
                                                                        ? " " + selected.getCliente().getTxtLastApellido()
                                                                        : ""))));
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                                if (cba != null) {
                                    cba.action();
                                }
                                mostrar = false;
                            }
                        }

                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    } catch (RuleException e) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }

                } else {

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUBSCRIBER_IS_LOCKED)));

                }

            }
        } else {
            // Es obligatorio seleccionar el cliente
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_OBL)));
        }
    }

    private boolean isSubscriberLocked(AbonadosCCDTO origenSubscriber) {
        return origenSubscriber != null && origenSubscriber.getLockStatus() != null
                && origenSubscriber.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal());
    }

    public void cancelarCambioAbonado(ActionEvent evt) {
        mostrarConfirmacion = false;
    }

    public void realizarAccionGenerica(ActionEvent evt) {
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
        if (selected != null) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            if (cba != null) {
                cba.action();
            }
            mostrar = false;
        } else {
            // Es obligatorio seleccionar el cliente
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_OBL)));
        }
    }

    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    public GosLuceneDataDTO getSelected() {
        return selected;
    }

    public void setSelected(GosLuceneDataDTO selected) {
        this.selected = selected;
    }

    public boolean isMostrar() {
        return mostrar;
    }

    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
    }

    public final void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public final void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public final String getMessageConfirmacion() {
        return messageConfirmacion;
    }

    public final void setMessageConfirmacion(String messageConfirmacion) {
        this.messageConfirmacion = messageConfirmacion;
    }

    public final boolean isMostrarConfirmacion() {
        return mostrarConfirmacion;
    }

    public final void setMostrarConfirmacion(boolean mostrarConfirmacion) {
        this.mostrarConfirmacion = mostrarConfirmacion;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    public void setChangeSubscriberAteneaBusiness(ChangeSubscriberAteneaBusiness changeSubscriberAteneaBusiness) {
        this.changeSubscriberAteneaBusiness = changeSubscriberAteneaBusiness;
    }

    public void setCambiarAbonadosCCBusiness(ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness) {
        this.cambiarAbonadosCCBusiness = cambiarAbonadosCCBusiness;
    }

}
