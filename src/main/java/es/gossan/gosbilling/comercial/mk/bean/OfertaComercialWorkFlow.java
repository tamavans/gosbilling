package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.BasicWorkFlow;

/**
 * @author jmsanchezmartagon
 * 
 */
public class OfertaComercialWorkFlow extends BasicWorkFlow {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1023347243696108961L;
    public static final String KEY_BEAN = "ofertaComercialWorkFlow";

    // datos
    private PaquetesMKDTO paquete;
    private List<PaqueteServicioMKDTO> servicio;
    private AgrupacionesMKDTO oferta;
    private List<AgrupacionesDescuentosMKDTO> descuentos; // Descuentos seleccionados. se alamacenan aquí para no perderlos en la navegación.

    public OfertaComercialWorkFlow() {
    }

    @Override
    public void initwizard() {
        paquete = new PaquetesMKDTO();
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
     * @return the servicio
     */
    public List<PaqueteServicioMKDTO> getServicio() {
        return servicio;
    }

    /**
     * @param servicio
     *            the servicio to set
     */
    public void setServicio(List<PaqueteServicioMKDTO> servicio) {
        this.servicio = servicio;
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
     * @return the descuentos
     */
    public List<AgrupacionesDescuentosMKDTO> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<AgrupacionesDescuentosMKDTO> descuentos) {
        this.descuentos = descuentos;
    }

}
