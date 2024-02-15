package es.gossan.gosbilling.comercial.mk.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

public class MostrarAgrupacionesBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8387492596641250095L;

    private static final Logger logger = Logger.getLogger(MostrarAgrupacionesBean.class);

    private IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    private AgrupacionesMKDTO oferta;

    @Override
    public void init() {

        if (ofertaComercialWorkFlow.getOperacion() != null) {
            ofertaComercialWorkFlow
                    .setTitulo(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.MOSTRAR_AGRUPACION);

            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    return MostrarAgrupacionesBean.this.accionFinalizar();
                }
            });
            oferta = ofertaComercialWorkFlow.getOferta();
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    public int accionFinalizar() {

        int outcome = 0;

        // SI estamos creando una oferta...
        if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.CREAR_OFERTA.getValue()) {
            outcome = -1;

            PaqueteAgrupacionesMKDTO dto = new PaqueteAgrupacionesMKDTO();
            dto.setPaquete(ofertaComercialWorkFlow.getPaquete());
            dto.setAgrupacion(oferta);

            try {
                paqueteAgrupacionesMKBusiness.create(dto);
                outcome = 0;
            } catch (BusinessException e) {
                outcome = -1;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                outcome = -1;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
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

    /**
     * @return the paqueteAgrupacionesMKBusiness
     */
    public IPaqueteAgrupacionesMKBusiness getPaqueteAgrupacionesMKBusiness() {
        return paqueteAgrupacionesMKBusiness;
    }

    /**
     * @param paqueteAgrupacionesMKBusiness
     *            the paqueteAgrupacionesMKBusiness to set
     */
    public void setPaqueteAgrupacionesMKBusiness(IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness) {
        this.paqueteAgrupacionesMKBusiness = paqueteAgrupacionesMKBusiness;
    }

}
