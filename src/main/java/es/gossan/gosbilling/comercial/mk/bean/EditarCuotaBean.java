package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Modificar paquete
 */

public class EditarCuotaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 498585576972187111L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private PaquetesMKDTO infoPaquete;
    private List<PaqueteServicioMKDTO> list;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_PASO));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.MODIFICAR_CUOTA);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return EditarCuotaBean.this.accionSiguiente();
            }
        });

        infoPaquete = ofertaComercialWorkFlow.getPaquete();
        list = ofertaComercialWorkFlow.getServicio();

        if (list != null) {
            for (PaqueteServicioMKDTO dto : list) {
                if (dto.getNumCiclosFact() != null && dto.getNumCiclosFact().intValue() == 1) {
                    dto.setCuandoAplica(true);
                } else {
                    dto.setCuandoAplica(false);
                }
                if (dto.getNumCiclosAplicar() == null) {
                    dto.setTiempoAplicacion(true);
                } else {
                    dto.setTiempoAplicacion(false);
                }
                dto.setPaquete(infoPaquete);
            }
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    private int accionSiguiente() {
        boolean error = false;
        for (PaqueteServicioMKDTO dto : list) {
            if (Boolean.TRUE.equals(dto.getCuandoAplica())) {
                dto.setNumCiclosFact(1l);
            }

            if (Boolean.TRUE.equals(dto.getTiempoAplicacion())) {
                dto.setNumCiclosAplicar(null);
            }

            if (!validarPaqueteServicio(dto)) { // queremos que se procese todo aunq de un errore para que salgan todos los errores
                error = true;
            }
        }

        return (error) ? -1 : 0;
    }

    private boolean validarPaqueteServicio(PaqueteServicioMKDTO dto) {
        if (dto.getImpPrecio() == null) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                            FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VPRECIO, dto.getServicio().getName())));
        } else {
            if (dto.getImpPrecio().doubleValue() < 0) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VPMAYOR, dto.getServicio().getName())));
            } else {
                if (dto.getFecDesde() == null) {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VFDESDE, dto.getServicio().getName())));
                } else {
                    if (dto.getNumCiclosFact() == null) {
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VCICLO, dto.getServicio().getName())));
                    } else {
                        if (dto.getNumCiclosFact().longValue() <= 0) {
                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VCMAYOR, dto.getServicio().getName())));
                        } else {

                            return true;
                        }
                    }
                }
            }
        }

        return false;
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
     * @return the infoPaquete
     */
    public PaquetesMKDTO getInfoPaquete() {
        return infoPaquete;
    }

    /**
     * @param infoPaquete
     *            the infoPaquete to set
     */
    public void setInfoPaquete(PaquetesMKDTO infoPaquete) {
        this.infoPaquete = infoPaquete;
    }

    /**
     * @return the list
     */
    public List<PaqueteServicioMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<PaqueteServicioMKDTO> list) {
        this.list = list;
    }

}
