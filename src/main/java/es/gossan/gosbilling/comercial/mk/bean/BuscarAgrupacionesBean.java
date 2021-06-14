package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;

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
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class BuscarAgrupacionesBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8387492596641250095L;

    private static final Logger logger = Logger.getLogger(BuscarAgrupacionesBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;

    private AgrupacionesMKDTO filtro;
    private AgrupacionesMKDTO selected;
    private List<AgrupacionesMKDTO> list;

    @Override
    public void init() {
        filtro = new AgrupacionesMKDTO();

        if (ofertaComercialWorkFlow.getOperacion() != null) {

            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.CREAR_OFERTA.getValue()) {
                // titulo
                ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
            }

            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_DESCUENTO_COMERCIAL.getValue()) {
                // Setear el titulo
                ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INI_MODIFICAR_DESCUENTO_TITLE));
            }

            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_BUCAR));
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.BUSCAR_AGRUPACION);

            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.CREAR_OFERTA.getValue()) {
                ofertaComercialWorkFlow.setEstado(5);
                ofertaComercialWorkFlow.setVisibleFinalizar(false);
                ofertaComercialWorkFlow.setVisibleSiguiente(true);
            }

            ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                @Override
                public int action() {
                    return BuscarAgrupacionesBean.this.accionSiguiente();
                }
            });

            try {
                if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_DESCUENTO_COMERCIAL.getValue()) {
                    filtro.setName(null);
                    filtro.setCodPaquete(null);
                    list = agrupacionesMKBusiness.obtenerOfertas(filtro);
                } else {
                    if (ofertaComercialWorkFlow.getPaquete() != null && ofertaComercialWorkFlow.getPaquete().getId() != null) {
                        filtro.setCodPaquete(ofertaComercialWorkFlow.getPaquete().getId());
                        filtro.setName(null);
                        list = agrupacionesMKBusiness.obtenerOfertas(filtro);
                    }
                }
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

    public void onload(ComponentSystemEvent event) {
    }

    public int accionSiguiente() {
        int valor = -1;
        if (selected != null) {
            ofertaComercialWorkFlow.setOferta(selected);
            valor = 0;
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_ELECCION_EXISTENTE_VAL)));
        }
        return valor;
    }

    public void buscar(ActionEvent evt) {
        try {
            if (ofertaComercialWorkFlow.getPaquete() != null && ofertaComercialWorkFlow.getPaquete().getId() != null) {
                filtro.setCodPaquete(ofertaComercialWorkFlow.getPaquete().getId());
            }
            if (!StringUtils.isBlank(filtro.getName())) {
                filtro.setName("%" + filtro.getName().trim() + "%");
            } else {
                filtro.setName(null);
            }
            list = agrupacionesMKBusiness.obtenerOfertas(filtro);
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
     * @return the filtro
     */
    public AgrupacionesMKDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(AgrupacionesMKDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the list
     */
    public List<AgrupacionesMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AgrupacionesMKDTO> list) {
        this.list = list;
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
     * @return the selected
     */
    public AgrupacionesMKDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AgrupacionesMKDTO selected) {
        this.selected = selected;
    }

}
