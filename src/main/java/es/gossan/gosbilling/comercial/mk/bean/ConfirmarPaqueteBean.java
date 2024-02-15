package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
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
public class ConfirmarPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private Integer valor;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CONFIRMAR_PAQUETE));
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.setVisibleAtras(ofertaComercialWorkFlow.getPila().size() <= 1);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CONFIRMAR_PAQUETE);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleAtras(false);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return ConfirmarPaqueteBean.this.accionSiguiente();
            }
        });
    }

    private int accionSiguiente() {
        int outcome = -1;
        if (valor == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_VALIDAR_OPCION)));
        } else {

            if (ofertaComercialWorkFlow.getPaquete().getServicios() == null || ofertaComercialWorkFlow.getPaquete().getServicios().isEmpty()) {
                ofertaComercialWorkFlow.getPaquete().setServicios(ofertaComercialWorkFlow.getServicio());
            } else {
                ofertaComercialWorkFlow.getPaquete().getServicios().addAll(ofertaComercialWorkFlow.getServicio());
            }

            ofertaComercialWorkFlow.setServicio(new ArrayList<PaqueteServicioMKDTO>());
            if (valor.intValue() == 0) {
                outcome = 0; // crear servicio
                // Vaciar pila de navegación!
                ofertaComercialWorkFlow.truncarPilaNavegacion();
                ofertaComercialWorkFlow.setEstado(1);
            } else {
                outcome = 1;
                // try {
                // paquetesMKBusiness.create(ofertaComercialWorkFlow.getPaquete());
                // outcome = 1;
                // } catch (BusinessException e) {
                // logger.error(e.getMessage(), e);
                // FacesContext.getCurrentInstance().addMessage(null,
                // new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                // } catch (RuleException e) {
                // logger.debug(e.getMessage(), e);
                // FacesContext.getCurrentInstance().addMessage(null,
                // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                // }
            }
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
     * @return the valor
     */
    public Integer getValor() {
        return valor;
    }

    /**
     * @param valor
     *            the valor to set
     */
    public void setValor(Integer valor) {
        this.valor = valor;
    }

}
