package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

public class VerConfiguracionCuotaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private Logger logger = Logger.getLogger(VerConfiguracionCuotaBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private PaquetesMKDTO infoPaquete;
    private List<PaqueteServicioMKDTO> list;

    @Override
    public void init() {
        ofertaComercialWorkFlow
                .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_VER_CONFIGURACION_PAQUETE));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.VER_CONFIGURACION_CUOTA);

        ofertaComercialWorkFlow.setVisibleFinalizar(true);
        ofertaComercialWorkFlow.setVisibleSiguiente(false);
        ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
            @Override
            public int action() {
                return VerConfiguracionCuotaBean.this.accionFinalizar();
            }
        });

        infoPaquete = ofertaComercialWorkFlow.getPaquete();

        list = new ArrayList<PaqueteServicioMKDTO>();

        if (ofertaComercialWorkFlow.getPaquete() != null && ofertaComercialWorkFlow.getPaquete().getServicios() != null) {
            for (PaqueteServicioMKDTO item : ofertaComercialWorkFlow.getPaquete().getServicios()) {
                if (item.getId() == null) {
                    list.add(item);
                }
            }
        }

    }

    public void onload(ComponentSystemEvent event) {
    }

    private int accionFinalizar() {
        int outcome = -1;
        try {
            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_PAQUETE.getValue()) {
                paqueteServicioMKBusiness.createAll(list);
            } else {
                paquetesMKBusiness.create(ofertaComercialWorkFlow.getPaquete());
            }
            outcome = 0;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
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

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

}
