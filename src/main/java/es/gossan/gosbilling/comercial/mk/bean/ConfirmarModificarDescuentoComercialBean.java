package es.gossan.gosbilling.comercial.mk.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

public class ConfirmarModificarDescuentoComercialBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1915719964859775935L;

    private static final Logger logger = Logger.getLogger(ConfirmarModificarDescuentoComercialBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private AgrupacionesMKDTO oferta;

    @Override
    public void init() {

        if (ofertaComercialWorkFlow.getOferta() != null) {
            if (ofertaComercialWorkFlow.getOperacion() != null) {
                ofertaComercialWorkFlow.setTitulo(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INI_MODIFICAR_DESCUENTO_TITLE));

                ofertaComercialWorkFlow.setPaso(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_CONFIRMAR_TITLE));
                ofertaComercialWorkFlow.addPaginaActual(StaticRed.CONFIRMAR_MODIF_DESCUENTO_COMERCIAL);

                ofertaComercialWorkFlow.setVisibleFinalizar(true);
                ofertaComercialWorkFlow.setVisibleSiguiente(false);

                ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                    @Override
                    public int action() {
                        return ConfirmarModificarDescuentoComercialBean.this.accionFinalizar();
                    }
                });
            }
            oferta = ofertaComercialWorkFlow.getOferta();
        } else {
            ofertaComercialWorkFlow.setActivo(false);
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    public int accionFinalizar() {
        int code = -1; // no voy a ningún lado
        try {
            agrupacionesMKBusiness.aplicarModificaciones(oferta, ofertaComercialWorkFlow.getDescuentos());
            code = 0;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return code;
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
     * @return the agrupacionesMKBusiness
     */
    public IAgrupacionesMKBusiness getAgrupacionesMKBusiness() {
        return agrupacionesMKBusiness;
    }

    /**
     * @param agrupacionesMKBusiness
     *            the agrupacionesMKBusiness to set
     */
    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }

    /**
     * @return the oferta
     */
    public AgrupacionesMKDTO getOferta() {
        return oferta;
    }

    /**
     * @param oferta
     *            the oferta to set
     */
    public void setOferta(AgrupacionesMKDTO oferta) {
        this.oferta = oferta;
    }

}
