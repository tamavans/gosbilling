package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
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
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.RegCuadranteDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class ModificarDescuentoComercialBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8387492596641250095L;

    private static final Logger logger = Logger.getLogger(ModificarDescuentoComercialBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;

    private AgrupacionesMKDTO oferta;
    private String aviso = "";
    private List<AgrupacionesDescuentosMKDTO> eliminadas = null;

    // Para añadir
    private List<ServiciosMKDTO> servicios;
    private List<CuadrantesDescuentoMKDTO> cuadrantes;
    private CuadrantesDescuentoMKDTO[] cuadSelected = null;
    private ServiciosMKDTO[] serviciosSelected = null;
    private CuadrantesDescuentoMKDTO descuento;
    private CuadrantesDescuentoMKDTO filtro;

    // muestra los detalles de los cuadrantes.
    private boolean visibleVer = false;

    private boolean mostrarNuevo = false;
    private boolean mostrarExistente = false;
    private Date defaultDate = null;

    @Override
    public void init() {

        if (ofertaComercialWorkFlow.getOferta() != null) {
            if (ofertaComercialWorkFlow.getOperacion() != null) {
                ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INI_MODIFICAR_DESCUENTO_TITLE));

                ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_TITLE));
                ofertaComercialWorkFlow.addPaginaActual(StaticRed.MODIFICAR_DESCUENTO_COMERCIAL);

                ofertaComercialWorkFlow.setVisibleFinalizar(false);
                ofertaComercialWorkFlow.setVisibleSiguiente(true);

                ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                    @Override
                    public int action() {
                        return ModificarDescuentoComercialBean.this.accionSiguiente();
                    }
                });
                GregorianCalendar gc = new GregorianCalendar();
                gc.set(GregorianCalendar.DAY_OF_YEAR, 1);
                defaultDate = gc.getTime();
            }

            try {
                oferta = ofertaComercialWorkFlow.getOferta();
                PaquetesMKDTO filtro = new PaquetesMKDTO();
                filtro.setCodAgrupacion(oferta.getId());
                List<PaquetesMKDTO> paquetes = paquetesMKBusiness.obtenerPaquetes4Agrupacion(filtro);
                if (paquetes != null && !paquetes.isEmpty()) {
                    for (PaquetesMKDTO item : paquetes) {
                        aviso += item.getName() + ", ";
                    }
                    aviso = aviso.substring(0, aviso.lastIndexOf(", "));
                    aviso = UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_PACK_REL, aviso);
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
            eliminadas = new ArrayList<AgrupacionesDescuentosMKDTO>();

            if (oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty()) {
                actualizarAvisosCuadrantes(oferta.getDescuentos());
            }

            // filtro para los cuadrantes
            filtro = new CuadrantesDescuentoMKDTO();
            filtro.setServicio(new ServiciosMKDTO());
        } else {
            ofertaComercialWorkFlow.setActivo(false);
        }
    }

    public void onload(ComponentSystemEvent event) {

    }

    public int accionSiguiente() {
        boolean error = false;
        int code = -1; // no voy a ningún lado

        for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
            if (item.getCuadrante() != null && item.getCuadrante().getRegCuadrantes() != null && !item.getCuadrante().getRegCuadrantes().isEmpty()) {
                for (RegCuadranteDescuentoMKDTO ele : item.getCuadrante().getRegCuadrantes()) {
                    if (ele.getImpDescuento() == null || ele.getImpDescuento().longValue() < 0) {
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_IMPORTE_OBL, item.getCuadrante()
                                                .getServicio().getName())));
                        error = true;
                        break;
                    }
                }
            }
            if (item.getFecDesde() == null) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_FEC_OBL, item.getCuadrante().getServicio()
                                        .getName())));
                error = true;
                break;
            }
            if (StringUtils.isBlank(item.getCuadrante().getName())) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_NOMBRE_OBL, item.getCuadrante().getServicio()
                                        .getName())));
                error = true;
                break;
            }
        }

        if (!error) {
            ofertaComercialWorkFlow.setDescuentos(eliminadas);
            code = 0;
        }
        return code;
    }

    public void eliminar(ActionEvent evt) {
        AgrupacionesDescuentosMKDTO ele = (AgrupacionesDescuentosMKDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null) {
            if (oferta != null && oferta.getDescuentos() != null) {
                oferta.getDescuentos().remove(ele);
                if (ele.getAgrupacion() != null) {
                    eliminadas.add(ele);
                }
            }
        }

        // debido a un fallo al renderizar por parte del framework pf?? o impl ?? es necesario borrar el input! (parece que reutiliza el objeto al
        // añadir nuevos
        // inputs).
        FormReset.instance.cleanFields(evt, "nombreCuadID");
    }

    public void anadirDescuentoNuevo(ActionEvent evt) {
        serviciosSelected = null;
        cuadSelected = null;
        mostrarNuevo = true;

        // ServiciosMKDTO fserv = new ServiciosMKDTO();
        // if (oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty()) {
        // fserv.setListServ(new ArrayList<Long>());
        // for (AgrupacionesDescuentosMKDTO agr : oferta.getDescuentos()) {
        // if (agr.getCuadrante() != null && agr.getCuadrante().getServicio() != null && agr.getCuadrante().getServicio().getId() != null) {
        // fserv.getListServ().add(agr.getCuadrante().getServicio().getId());
        // }
        // }
        // }

        try {
            servicios = serviciosMKBusiness.obtenerServiciosVigentes(new ServiciosMKDTO());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void anadirDescuentoExistente(ActionEvent evt) {
        serviciosSelected = null;
        cuadSelected = null;
        mostrarExistente = true;

        try {
            servicios = serviciosMKBusiness.obtenerServiciosVigentes(new ServiciosMKDTO());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        filtro.setFiltroCuad(null);
        if (oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty()) {
            for (AgrupacionesDescuentosMKDTO agr : oferta.getDescuentos()) {
                if (agr.getCuadrante() != null && agr.getCuadrante().getId() != null) {
                    if (filtro.getFiltroCuad() == null) {
                        filtro.setFiltroCuad(new ArrayList<Long>());
                    }
                    filtro.getFiltroCuad().add(agr.getCuadrante().getId());
                }
            }
        }

        buscarCuadrantes(null);
    }

    public void seleccionar(ActionEvent evt) {
        descuento = (CuadrantesDescuentoMKDTO) evt.getComponent().getAttributes().get("item");
        if (descuento != null) {
            visibleVer = true;
        }
    }

    public void buscarCuadrantes(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }
            if (filtro.getServicio() != null && filtro.getServicio().getId() != null) {
                filtro.setFiltroServicios(Arrays.asList(filtro.getServicio().getId()));
            } else {
                // filtramos por aquellos servicios que no han sido contemplados por la oferta actual. evitamos doble descuento sobre el mismo
                // servicio.
                filtro.setFiltroServicios(new ArrayList<Long>());
                for (ServiciosMKDTO item : servicios) {
                    filtro.getFiltroServicios().add(item.getId());
                }
            }
            cuadrantes = cuadrantesDescuentoMKBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void anadirServicios(ActionEvent evt) {
        if (serviciosSelected != null && serviciosSelected.length > 0) {
            if (this.getOferta().getDescuentos() == null) {
                this.getOferta().setDescuentos(new ArrayList<AgrupacionesDescuentosMKDTO>());
            }
            AgrupacionesDescuentosMKDTO agr = null;
            RegCuadranteDescuentoMKDTO reg = null;
            for (ServiciosMKDTO item : serviciosSelected) {
                agr = new AgrupacionesDescuentosMKDTO();
                // agr.setAgrupacion(oferta);
                agr.setFecDesde(defaultDate);
                agr.setNumCiclosAplicar(null);
                agr.setNumCiclosDesc(1l);

                agr.setCuadrante(new CuadrantesDescuentoMKDTO());
                agr.getCuadrante().setServicio(item);
                agr.getCuadrante().setFecDesde(defaultDate);
                agr.getCuadrante().setRegCuadrantes(new ArrayList<RegCuadranteDescuentoMKDTO>());
                reg = new RegCuadranteDescuentoMKDTO();
                agr.getCuadrante().getRegCuadrantes().add(reg);

                reg.setCuadrante(agr.getCuadrante());
                reg.setCodLinea(0l);
                reg.setImpDescuento(null);
                reg.setIndTipoDescuento("M");

                this.getOferta().getDescuentos().add(agr);

                mostrarNuevo = false;
                mostrarExistente = false;

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                serviciosSelected = null;
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VAL_SELECT)));
        }

    }

    public void anadirCuadrantes(ActionEvent evt) {
        if (cuadSelected != null && cuadSelected.length > 0) {
            if (this.getOferta().getDescuentos() == null) {
                this.getOferta().setDescuentos(new ArrayList<AgrupacionesDescuentosMKDTO>());
            }
            AgrupacionesDescuentosMKDTO agr = null;

            for (CuadrantesDescuentoMKDTO item : cuadSelected) {
                agr = new AgrupacionesDescuentosMKDTO();
                // agr.setAgrupacion(oferta);
                agr.setCuadrante(item);
                agr.setFecDesde(defaultDate);
                agr.setNumCiclosAplicar(null);
                agr.setNumCiclosDesc(1l);
                this.getOferta().getDescuentos().add(agr);
                actualizarAvisosCuadrantes(Arrays.asList(agr));
            }
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            mostrarNuevo = false;
            mostrarExistente = false;
            cuadSelected = null;
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VAL_SELECT)));
        }
    }

    /**
     * 
     */
    private void actualizarAvisosCuadrantes(List<AgrupacionesDescuentosMKDTO> descuentos) {
        for (AgrupacionesDescuentosMKDTO item : descuentos) {
            if (item.getCuadrante() != null && item.getCuadrante().getId() != null) {
                try {
                    item.getCuadrante().setCodAgrupacion(oferta.getId());
                    List<String> srel = cuadrantesDescuentoMKBusiness.obtenerAgrupacionCuadrante(item.getCuadrante());
                    String sagr = null;
                    String spaq = null;
                    if (srel != null && !srel.isEmpty()) {
                        sagr = "";
                        for (String s : srel) {
                            sagr += s + ", ";
                        }
                        sagr = StringUtils.substring(sagr, 0, StringUtils.lastIndexOf(sagr, ", "));

                        srel = cuadrantesDescuentoMKBusiness.obtenerPaqueteCuadrante(item.getCuadrante());
                        if (srel != null && !srel.isEmpty()) {
                            spaq = "";
                            for (String s : srel) {
                                spaq += s + ", ";
                            }
                            spaq = StringUtils.substring(spaq, 0, StringUtils.lastIndexOf(spaq, ", "));
                        }
                    }

                    if (!StringUtils.isBlank(sagr)) {
                        if (StringUtils.isBlank(spaq)) {
                            item.getCuadrante()
                                    .setDescription(
                                            UtilsMessagesEnum.instance.getMessage(
                                                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_AVISO_DESC, sagr));
                        } else {
                            item.getCuadrante().setDescription(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_AVISO_AGR_DESC,
                                            sagr, spaq));
                        }
                    }
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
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
     * @return the aviso
     */
    public String getAviso() {
        return aviso;
    }

    /**
     * @param aviso
     *            the aviso to set
     */
    public void setAviso(String aviso) {
        this.aviso = aviso;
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
     * @return the serviciosMKBusiness
     */
    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    /**
     * @param serviciosMKBusiness
     *            the serviciosMKBusiness to set
     */
    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    /**
     * @return the cuadrantesDescuentoMKBusiness
     */
    public ICuadrantesDescuentoMKBusiness getCuadrantesDescuentoMKBusiness() {
        return cuadrantesDescuentoMKBusiness;
    }

    /**
     * @param cuadrantesDescuentoMKBusiness
     *            the cuadrantesDescuentoMKBusiness to set
     */
    public void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }

    /**
     * @return the servicios
     */
    public List<ServiciosMKDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(List<ServiciosMKDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the cuadrantes
     */
    public List<CuadrantesDescuentoMKDTO> getCuadrantes() {
        return cuadrantes;
    }

    /**
     * @param cuadrantes
     *            the cuadrantes to set
     */
    public void setCuadrantes(List<CuadrantesDescuentoMKDTO> cuadrantes) {
        this.cuadrantes = cuadrantes;
    }

    /**
     * @return the cuadSelected
     */
    public CuadrantesDescuentoMKDTO[] getCuadSelected() {
        return cuadSelected;
    }

    /**
     * @param cuadSelected
     *            the cuadSelected to set
     */
    public void setCuadSelected(CuadrantesDescuentoMKDTO[] cuadSelected) {
        this.cuadSelected = cuadSelected;
    }

    /**
     * @return the descuento
     */
    public CuadrantesDescuentoMKDTO getDescuento() {
        return descuento;
    }

    /**
     * @param descuento
     *            the descuento to set
     */
    public void setDescuento(CuadrantesDescuentoMKDTO descuento) {
        this.descuento = descuento;
    }

    /**
     * @return the filtro
     */
    public CuadrantesDescuentoMKDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(CuadrantesDescuentoMKDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the visibleVer
     */
    public boolean isVisibleVer() {
        return visibleVer;
    }

    /**
     * @param visibleVer
     *            the visibleVer to set
     */
    public void setVisibleVer(boolean visibleVer) {
        this.visibleVer = visibleVer;
    }

    /**
     * @return the serviciosSelected
     */
    public ServiciosMKDTO[] getServiciosSelected() {
        return serviciosSelected;
    }

    /**
     * @param serviciosSelected
     *            the serviciosSelected to set
     */
    public void setServiciosSelected(ServiciosMKDTO[] serviciosSelected) {
        this.serviciosSelected = serviciosSelected;
    }

    /**
     * @return the mostrarNuevo
     */
    public boolean isMostrarNuevo() {
        return mostrarNuevo;
    }

    /**
     * @param mostrarNuevo
     *            the mostrarNuevo to set
     */
    public void setMostrarNuevo(boolean mostrarNuevo) {
        this.mostrarNuevo = mostrarNuevo;
    }

    /**
     * @return the mostrarExistente
     */
    public boolean isMostrarExistente() {
        return mostrarExistente;
    }

    /**
     * @param mostrarExistente
     *            the mostrarExistente to set
     */
    public void setMostrarExistente(boolean mostrarExistente) {
        this.mostrarExistente = mostrarExistente;
    }
}
