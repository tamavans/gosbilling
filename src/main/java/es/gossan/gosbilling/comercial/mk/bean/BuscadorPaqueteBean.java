package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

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
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;

/**
 * Proceso Crear Cuota
 * 
 * 
 * // 1 SEleccion nuevo viejo paquete
 * 
 * // 2a Alta Paquete,
 * 
 * Ubicacion--->>
 * 
 * // 2b Busqueda de paquete <<<---
 * 
 * // 3 Servicio nuevo o existente
 * 
 * // 4a Alta nuevo servicio
 * 
 * // 4b Buscar servicio
 * 
 * // 5 Asignar cuota.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscadorPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private static final Logger logger = Logger.getLogger(BuscadorPaqueteBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaquetesMKBusiness paquetesMKBusiness;

    private List<PaquetesMKDTO> list;
    private PaquetesMKDTO selected = null;
    private PaquetesMKDTO filtro = null;
    private boolean init = false;
    private String filtroIndMostrar = "1";

    @Override
    public void init() {
        filtro = new PaquetesMKDTO();

        if (ofertaComercialWorkFlow.getOperacion() != null) {

            ofertaComercialWorkFlow
                    .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P02B_PASO));
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.BUSCAR_PAQUETE);

            ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                @Override
                public int action() {
                    return BuscadorPaqueteBean.this.accionSiguiente();
                }
            });
        }
    }

    public void onload(ComponentSystemEvent event) {
        if (!init) {
            init = true;
            try {
                if (StringUtils.isBlank(filtroIndMostrar)) {
                    filtro.setIndMostrar(null);
                } else {
                    filtro.setIndMostrar(Integer.parseInt(filtroIndMostrar));
                }

                filtro.setVigenteSoloEntreFecha(true);

                list = paquetesMKBusiness.find(filtro);
            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private int accionSiguiente() {
        int outcome = -1;
        if (this.selected == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P02B_VALDIAR)));
        } else {
            ofertaComercialWorkFlow.setPaquete(this.selected);
            outcome = 0; // StaticRed.CREAR_CUOTA_PASO_3 + StaticRed.JSF_STATIC_REDIRECT;
        }
        return outcome;
    }

    public void buscar(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }

            if (StringUtils.isBlank(filtroIndMostrar)) {
                filtro.setIndMostrar(null);
            } else {
                filtro.setIndMostrar(Integer.parseInt(filtroIndMostrar));
            }

            list = paquetesMKBusiness.find(filtro);
        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            list = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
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
     * @return the list
     */
    public List<PaquetesMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<PaquetesMKDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public PaquetesMKDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(PaquetesMKDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the filtro
     */
    public PaquetesMKDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(PaquetesMKDTO filtro) {
        this.filtro = filtro;
    }

    public String getFiltroIndMostrar() {
        return filtroIndMostrar;
    }

    public void setFiltroIndMostrar(String filtroIndMostrar) {
        this.filtroIndMostrar = filtroIndMostrar;
    }

}
