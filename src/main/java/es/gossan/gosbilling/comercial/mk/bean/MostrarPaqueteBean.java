package es.gossan.gosbilling.comercial.mk.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

/**
 * Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class MostrarPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private static Logger logger = Logger.getLogger(MostrarPaqueteBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private PaquetesMKDTO paquete;
    private String message = "";

    @Override
    public void init() {

        if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.ELIMINAR_PAQUETE.getValue()) {
            ofertaComercialWorkFlow
                    .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MOSTRAR_PAQUETE_CONFIRMAR));
            message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MOSTRAR_PAQUETE_ELIMINAR);
        } else {
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MOSTRAR_PAQUETE));
        }

        ofertaComercialWorkFlow.setVisibleSiguiente(false);
        ofertaComercialWorkFlow.setVisibleFinalizar(true);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.MOSTRAR_PAQUETE);

        ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
            @Override
            public int action() {
                return MostrarPaqueteBean.this.accionFinalizar();
            }
        });

        ofertaComercialWorkFlow.setBotonAtras(new IAccionBotonMK() {
            @Override
            public int action() {
                ofertaComercialWorkFlow.setVisibleSiguiente(true);
                ofertaComercialWorkFlow.setVisibleFinalizar(false);
                return 0;
            }
        });

        try {
            paquete = ofertaComercialWorkFlow.getPaquete();
            paquete = paquetesMKBusiness.findById(paquete);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    private int accionFinalizar() {
        int outcome = -1;

        if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.ELIMINAR_PAQUETE.getValue()) {
            try {
                paquetesMKBusiness.delete(paquete);
                outcome = 0;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            outcome = 0;
        }
        return outcome;
    }

    public void onload(ComponentSystemEvent event) {
    }

    /**
     * @return the ofertaComercialWorkFlow
     */
    public OfertaComercialWorkFlow getOfertaComercialWorkFlow() {
        return ofertaComercialWorkFlow;
    }

    /**
     * @param ofertaComercialWorkFlow
     *            the ofertaComercialWorkFlow to set
     */
    public void setOfertaComercialWorkFlow(OfertaComercialWorkFlow ofertaComercialWorkFlow) {
        this.ofertaComercialWorkFlow = ofertaComercialWorkFlow;
    }

    /**
     * @return the paquetesMKBusiness
     */
    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    /**
     * @param paquetesMKBusiness
     *            the paquetesMKBusiness to set
     */
    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    /**
     * @return the paquete
     */
    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

}
