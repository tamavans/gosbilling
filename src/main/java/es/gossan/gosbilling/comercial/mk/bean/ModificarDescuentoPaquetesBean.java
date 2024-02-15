package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;

public class ModificarDescuentoPaquetesBean extends BasicBean {

    /**
     * serila uid
     */
    private static final long serialVersionUID = 3346182551770780773L;

    private static final Logger logger = Logger.getLogger(ModificarDescuentoPaquetesBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness;

    private List<AgrupacionesMKDTO> list = null;
    private AgrupacionesMKDTO selected;
    private List<AgrupacionesMKDTO> agrupaciones = null;
    private List<AgrupacionesMKDTO> agrSelected = null;
    private PaquetesMKDTO paquete;

    private boolean mostrar = false;

    public ModificarDescuentoPaquetesBean() {
    }

    @Override
    public void init() {

        if (ofertaComercialWorkFlow.getOperacion() != null) {

            ofertaComercialWorkFlow
                    .setTitulo(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INI_MODIFICAR_PAQUETE_TITLE));

            ofertaComercialWorkFlow
                    .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MDESC_MODIFICAR_PAQUETE_TITLE));

            ofertaComercialWorkFlow.addPaginaActual(StaticRed.MODIFICAR_DESCUENTOS_PAQUETE);
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos() - 2);

            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    return ModificarDescuentoPaquetesBean.this.accionFinalizar();
                }
            });
        }

        try {
            AgrupacionesMKDTO filtro = new AgrupacionesMKDTO();
            filtro.setInCodPaquete(ofertaComercialWorkFlow.getPaquete().getId());
            filtro.setName(null);
            list = agrupacionesMKBusiness.obtenerOfertas(filtro);
            for (AgrupacionesMKDTO item : list) {
                item.setCodPaquete(filtro.getCodPaquete());
            }
            filtro = null;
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
        paquete = ofertaComercialWorkFlow.getPaquete();
    }

    public void onload(ComponentSystemEvent event) {
    }

    public int accionFinalizar() {
        int outcome = -1;
        try {
            paqueteAgrupacionesMKBusiness.borrarPorPaquete(new PaqueteAgrupacionesMKDTO(ofertaComercialWorkFlow.getPaquete(), null));
            for (AgrupacionesMKDTO item : list) {
                paqueteAgrupacionesMKBusiness.create(new PaqueteAgrupacionesMKDTO(ofertaComercialWorkFlow.getPaquete(), item));
            }
            outcome = 0;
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
        return outcome;
    }

    public void prepareDelete(ActionEvent evt) {
        selected = (AgrupacionesMKDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            list.remove(selected);
        }
    }

    public void mostrarBuscador(ActionEvent evt) {
        mostrar = true;
        try {
            AgrupacionesMKDTO filtro = new AgrupacionesMKDTO();
            filtro.setNotCodPaquete(ofertaComercialWorkFlow.getPaquete().getId());

            List<AgrupacionesMKDTO> temp = agrupacionesMKBusiness.obtenerOfertas(filtro);
            if (temp != null && !temp.isEmpty()) {
                if (list != null && !list.isEmpty()) {
                    agrupaciones = new ArrayList<AgrupacionesMKDTO>();
                    boolean encontrado = false;
                    for (AgrupacionesMKDTO item : temp) {
                        encontrado = false;
                        for (AgrupacionesMKDTO ele : list) {
                            if (ele.getId().longValue() == item.getId().longValue()) {
                                encontrado = true;
                                break;
                            }
                        }
                        if (!encontrado) {
                            agrupaciones.add(item);
                        }
                    }
                } else {
                    agrupaciones = temp;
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

    public void anadirBuscadorPaquetes(ActionEvent evt) {
        if (agrSelected != null && !agrSelected.isEmpty()) {
            for (AgrupacionesMKDTO item : agrSelected) {
                list.add(item);
            }
            mostrar = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VAL_SELECT)));
        }
    }

    public void cerrarBuscadorPaquete(ActionEvent evt) {
        mostrar = false;
        agrSelected = null;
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

    /**
     * @return the agrupaciones
     */
    public List<AgrupacionesMKDTO> getAgrupaciones() {
        return agrupaciones;
    }

    /**
     * @param agrupaciones
     *            the agrupaciones to set
     */
    public void setAgrupaciones(List<AgrupacionesMKDTO> agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    /**
     * @return the agrSelected
     */
    public List<AgrupacionesMKDTO> getAgrSelected() {
        return agrSelected;
    }

    /**
     * @param agrSelected
     *            the agrSelected to set
     */
    public void setAgrSelected(List<AgrupacionesMKDTO> agrSelected) {
        this.agrSelected = agrSelected;
    }

    /**
     * @return the mostrar
     */
    public boolean isMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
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
}
