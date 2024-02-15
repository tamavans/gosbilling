package es.gossan.gosbilling.comercial.mk.bean;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.event.ComponentSystemEvent;

/**
 * Proceso Crear Paquete
 * 
 * Proceso Modificar Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearCuotaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    // private Logger logger = Logger.getLogger(CrearCuotaBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private PaquetesMKDTO infoPaquete;
    private List<PaqueteServicioMKDTO> list;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_PASO));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CREAR_CUOTA);
        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearCuotaBean.this.accionSiguiente();
            }
        });

        infoPaquete = ofertaComercialWorkFlow.getPaquete();
        list = ofertaComercialWorkFlow.getServicio();

        if (list != null) {
            for (PaqueteServicioMKDTO dto : list) {
                dto.setIndFacturable(1);
                dto.setIndOpcional(0);
                if (infoPaquete.getId() == null) {
                    // Si es nuevo ponemos la feca de vigencia del nuevo
                    dto.setFecDesde(infoPaquete.getFecDesde());
                } else {
                    // si es viejo, ponemos la fecha actual ya que la feca desde del paquete puede ser muy inferior a la actual
                    dto.setFecDesde(new Date());
                }
                dto.setNumCiclosFact(1l);
                dto.setNumCiclosAplicar(null);
                dto.setId(null);
                dto.setPaquete(infoPaquete);
                dto.setIndVisible(1);
            }
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    private int accionSiguiente() {
        boolean error = false;
        int outcome = -1;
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

        outcome = (error) ? -1 : 0;

        return outcome;
    }

    public void listenerOpcional(AjaxBehaviorEvent e) {
        PaqueteServicioMKDTO ele = (PaqueteServicioMKDTO) e.getComponent().getAttributes().get("ele");
        if (ele != null && !ele.getbIndOpcional()) {
            ele.setCuandoAplica(Boolean.TRUE);
            ele.setTiempoAplicacion(Boolean.TRUE);
            // ele.setbIndVisible(Boolean.TRUE);
        }

    }

    private boolean validarPaqueteServicio(PaqueteServicioMKDTO dto) {
        if (dto.getImpPrecio() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VPRECIO, dto.getServicio().getName())));
        } else {
            if (dto.getImpPrecio().doubleValue() < 0) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VPMAYOR, dto.getServicio().getName())));
            } else {
                if (dto.getFecDesde() == null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VFDESDE, dto.getServicio().getName())));
                } else {
                    if (dto.getNumCiclosFact() == null) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P05_VCICLO, dto.getServicio().getName())));
                    } else {
                        if (dto.getNumCiclosFact().longValue() <= 0) {
                            FacesContext.getCurrentInstance().addMessage(null,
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
