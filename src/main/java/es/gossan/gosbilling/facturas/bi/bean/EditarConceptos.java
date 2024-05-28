package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.IConceptosCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioBIBusiness;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioBIDTO;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class EditarConceptos extends BasicBean {

    /**
     * serila uid
     */
    private static final long serialVersionUID = 5804686899993520788L;

    private static final Logger logger = Logger.getLogger(EditarConceptos.class);

    private static final String TOKEN_TXT_TERMINAL = "%TXT_TERMINAL%";

    private IConceptosBIBusiness conceptosBIBusiness;
    private IConceptosCOBusiness conceptosCOBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IGRPServicioBIBusiness grpServicioBIBusiness;

    private List<SelectItem> productos;
    private List<SelectItem> tipo;
    private List<SelectItem> cobros;
    private List<SelectItem> cuentaContable;
    private List<SelectItem> conceptos;
    private List<SelectItem> agrupacionServicios;
    private Map<Long, GRPServicioBIDTO> cacheGrpServicios = null;
    private GRPServicioConceptoDTO elemento = null;
    private String moduloOrigen;
    private Boolean popupImpuesto;

    private ConceptosBIDTO dto = null;

    private boolean editar = false; // false --> alta, true --> edicion

    private GRPServicioConceptoDTO selected = null;
    private List<GRPServicioConceptoDTO> serviciosABorrar = null;
    private String confirmacionEliminar = "";

    private boolean anadirEtiquetaAbonado;

    @Override
    public void init() {

        try {

            conceptos = null;
            editar = false;
            dto = processRequest();

            if (dto != null && dto.getId() != null) {
                dto = conceptosBIBusiness.findById(dto);
                editar = true;
                GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
                filtro.setConcepto(dto);
                dto.setGrpservicios(grpServicioConceptoBusiness.find(filtro));
            } else {
                dto = new ConceptosBIDTO();
                dto.setCodModulo(4l);// Facturación
            }

            conceptosOrigen();

            elemento = new GRPServicioConceptoDTO();
            elemento.setGrupoServicio(new GRPServicioBIDTO());

            if (dto.getProducto() == null) {
                dto.setProducto(new ProductoGEDTO());
            }

            if (dto.getConceptoCobros() == null) {
                dto.setConceptoCobros(new ConceptosCODTO());
            }

            cobros = UtilsEnum.instance.parser2SelectItem(conceptosCOBusiness.findAll(null));
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));

            // 1-Impuesto, 2-Descuento, 3- Cargo
            tipo = new ArrayList<SelectItem>();
            for (int i = 1; i <= 3; i++) {
                tipo.add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_TIPOS + i)));
            }

            List<Long> cuentas = conceptosBIBusiness.obtenerCtaContables(null);
            cuentaContable = new ArrayList<SelectItem>();
            if (cuentas != null && !cuentas.isEmpty()) {
                Collections.sort(cuentas);
                for (Long cta : cuentas) {
                    cuentaContable.add(new SelectItem(cta, String.valueOf(cta)));
                }
            }

            moduloOrigen = UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_MODULOS + String.valueOf(dto.getCodModulo()));

            List<GRPServicioBIDTO> elist = grpServicioBIBusiness.findAll(null);
            if (elist != null && !elist.isEmpty()) {
                agrupacionServicios = UtilsEnum.instance.parser2SelectItem(elist);
                cacheGrpServicios = new HashMap<Long, GRPServicioBIDTO>();
                for (GRPServicioBIDTO item : elist) {
                    cacheGrpServicios.put(item.getId(), item);
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void conceptosOrigen() throws BusinessException, RuleException {
        List<ConceptosBIDTO> conceptosList;

        conceptosList = conceptosBIBusiness.findAll(null);

        conceptos = new ArrayList<>();

        for (ConceptosBIDTO conceptoLoop : conceptosList) {
            if (conceptoLoop.getCodConceptoOrig() == null) {
                conceptos.add(new SelectItem(conceptoLoop.getId(), conceptoLoop.getName()));
            }
        }
    }

    private ConceptosBIDTO processRequest() {
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        ConceptosBIDTO item = null;
        if (!StringUtils.isBlank(sid)) {
            item = new ConceptosBIDTO();
            try {
                item.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                item = null;
            }
        }

        return item;
    }

    public String volver() {
        return StaticRed.BUSCAR_CONCEPTOS + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String guardar() {
        String outcome = null;
        try {
            if (editar) {
                conceptosBIBusiness.modify(dto);
                outcome = StaticRed.BUSCAR_CONCEPTOS + StaticRed.JSF_STATIC_REDIRECT;
            } else {
                if (anadirEtiquetaAbonado) {
                    if (!StringUtils.contains(dto.getName(), TOKEN_TXT_TERMINAL)) {
                        dto.setName(dto.getName().trim() + " " + TOKEN_TXT_TERMINAL);
                    }
                }
                conceptosBIBusiness.create(dto);
                outcome = StaticRed.BUSCAR_CONCEPTOS + StaticRed.JSF_STATIC_REDIRECT;
            }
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

    public void desactivar(ActionEvent event) {
        dto.setIndActivo(0l);
    }

    public void activar(ActionEvent event) {
        if (dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) {
            dto.setIndActivo(1l);
        } else {
            dto.setIndActivo(0l);
        }
    }

    public void mostrarPopup(ActionEvent event) {
        popupImpuesto = true;
        elemento = new GRPServicioConceptoDTO();
        elemento.setGrupoServicio(new GRPServicioBIDTO());
    }

    public void cerrarPopup(ActionEvent event) {
        popupImpuesto = false;
    }

    public void guardarVigencia(ActionEvent event) {
        boolean error = false;
        boolean inicio = false;
        popupImpuesto = true;

        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);

        if (elemento.getGrupoServicio().getId() == null) {
            error = true;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_GRP_VAL_SERV)));
        }

        if (elemento.getFecDesde() == null) {
            error = true;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_GRP_VAL_FECHA)));
        }

        if (!error) {
            SimpleDateFormat sdf = new SimpleDateFormat(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            GRPServicioConceptoDTO maxServ = null;
            Date min = null;

            GRPServicioBIDTO aux = cacheGrpServicios.get(elemento.getGrupoServicio().getId());

            if (aux != null) {
                elemento.getGrupoServicio().setName(aux.getName());
            }

            if (dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) {
                for (GRPServicioConceptoDTO item : dto.getGrpservicios()) {
                    if (min == null) {
                        min = item.getFecDesde();
                    } else {
                        if (UtilsEnum.instance.compararFechas(min, item.getFecDesde()) > 0) {
                            min = item.getFecDesde();
                        }
                    }

                    if (maxServ == null) {
                        maxServ = item;
                    } else {
                        if (UtilsEnum.instance.compararFechas(maxServ.getFecDesde(), item.getFecDesde()) < 0) {
                            maxServ = item;
                        }
                    }
                }

                if (UtilsEnum.instance.compararFechas(elemento.getFecDesde(), min) < 0) {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(min);
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                    elemento.setFecHasta(gc.getTime());
                    inicio = true; // insertar delante
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_SUCCESS_INFO_FFIN,
                                            elemento.getGrupoServicio().getName(), sdf.format(elemento.getFecDesde()),
                                            sdf.format(elemento.getFecHasta()))));
                } else {
                    if (UtilsEnum.instance.compararFechas(elemento.getFecDesde(), maxServ.getFecDesde()) > 0) {
                        GregorianCalendar gc = new GregorianCalendar();
                        gc.setTime(elemento.getFecDesde());
                        gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                        maxServ.setFecHasta(gc.getTime());
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_SUCCESS_INFO,
                                                elemento.getGrupoServicio().getName(), sdf.format(elemento.getFecDesde()))));
                    } else {
                        error = true;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_ERROR, elemento.getGrupoServicio().getName())));
                    }
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_SUCCESS_INFO,
                                        elemento.getGrupoServicio().getName(), sdf.format(elemento.getFecDesde()))));
            }

            if (!error) {
                popupImpuesto = false;
                if (dto.getGrpservicios() == null || dto.getGrpservicios().isEmpty()) {
                    dto.setGrpservicios(new ArrayList<GRPServicioConceptoDTO>());
                }
                if (inicio) {
                    dto.getGrpservicios().add(0, elemento);
                } else {
                    dto.getGrpservicios().add(elemento);
                }

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            }
        }
    }

    public void prepareDelete(ActionEvent event) {
        this.selected = (GRPServicioConceptoDTO) event.getComponent().getAttributes().get("ele");
    }

    public void eliminarGrupo(ActionEvent event) {
        StringBuilder sbuild = null;
        boolean mostrarConfirmacion = true;

        if (selected.getFecHasta() == null) {
            mostrarConfirmacion = false;
        } else {
            if (dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) {
                serviciosABorrar = new ArrayList<GRPServicioConceptoDTO>();
                SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                sbuild = null;
                for (GRPServicioConceptoDTO item : dto.getGrpservicios()) {
                    if (UtilsEnum.instance.compararFechas(selected.getFecDesde(), item.getFecDesde()) <= 0) {
                        // se pretende eliminar todas las fechas superiores a la marcada
                        serviciosABorrar.add(item);
                        if (sbuild == null) {
                            sbuild = new StringBuilder();
                        } else {
                            sbuild.append(", ");
                        }
                        sbuild.append(item.getGrupoServicio().getName()).append(" [").append(sdf.format(item.getFecDesde())).append(" - ");
                        if (item.getFecHasta() != null) {
                            sbuild.append(sdf.format(item.getFecHasta()));
                        } else {
                            sbuild.append("...");
                        }
                        sbuild.append("]");

                    }
                }

                if (serviciosABorrar.size() == dto.getGrpservicios().size()) {
                    // si es el primero no hay nada que borrar.
                    mostrarConfirmacion = false;
                    serviciosABorrar = null;
                    sbuild = null;
                }
            }
        }

        if (!mostrarConfirmacion) {
            dto.getGrpservicios().remove(selected);
            if (selected.getFecHasta() == null) {
                if (dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) {
                    GRPServicioConceptoDTO aux = null;
                    for (GRPServicioConceptoDTO item : dto.getGrpservicios()) {
                        if (aux == null) {
                            aux = item;
                        } else {
                            if (UtilsEnum.instance.compararFechas(aux.getFecDesde(), item.getFecDesde()) <= 0) {
                                aux = item;
                            }
                        }
                    }
                    if (aux != null) {
                        aux.setFecHasta(null);
                    }
                }
            }

            if (dto.getGrpservicios() == null || dto.getGrpservicios().isEmpty()) {
                dto.setIndActivo(0l);
            }
        } else {
            confirmacionEliminar = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_VALIDACION_ELIMINAR,
                    sbuild.toString());
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.CONFIRMACION, true);
        }
    }

    public void eliminarElementosConfirmados(ActionEvent evt) {
        if (serviciosABorrar != null && !serviciosABorrar.isEmpty()) {
            for (GRPServicioConceptoDTO item : serviciosABorrar) {
                dto.getGrpservicios().remove(item);
            }
        }

        if (dto.getGrpservicios() == null || dto.getGrpservicios().isEmpty()) {
            dto.setIndActivo(0l);
        }
        // ya esta dentro del grupo a borrar
        // if (selected != null) {
        // dto.getGrpservicios().remove(selected);
        // }
    }

    /**
     * @return the editar
     */
    public boolean isEditar() {
        return editar;
    }

    /**
     * @param editar
     *            the editar to set
     */
    public void setEditar(boolean editar) {
        this.editar = editar;
    }

    /**
     * @return the conceptosBIBusiness
     */
    public IConceptosBIBusiness getConceptosBIBusiness() {
        return conceptosBIBusiness;
    }

    /**
     * @param conceptosBIBusiness
     *            the conceptosBIBusiness to set
     */
    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    /**
     * @return the conceptosCOBusiness
     */
    public IConceptosCOBusiness getConceptosCOBusiness() {
        return conceptosCOBusiness;
    }

    /**
     * @param conceptosCOBusiness
     *            the conceptosCOBusiness to set
     */
    public void setConceptosCOBusiness(IConceptosCOBusiness conceptosCOBusiness) {
        this.conceptosCOBusiness = conceptosCOBusiness;
    }

    /**
     * @return the productoGEBusiness
     */
    public IProductoGEBusiness getProductoGEBusiness() {
        return productoGEBusiness;
    }

    /**
     * @param productoGEBusiness
     *            the productoGEBusiness to set
     */
    public void setProductoGEBusiness(IProductoGEBusiness productoGEBusiness) {
        this.productoGEBusiness = productoGEBusiness;
    }

    /**
     * @return the productos
     */
    public List<SelectItem> getProductos() {
        return productos;
    }

    /**
     * @param productos
     *            the productos to set
     */
    public void setProductos(List<SelectItem> productos) {
        this.productos = productos;
    }

    /**
     * @return the tipo
     */
    public List<SelectItem> getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(List<SelectItem> tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the cobros
     */
    public List<SelectItem> getCobros() {
        return cobros;
    }

    /**
     * @param cobros
     *            the cobros to set
     */
    public void setCobros(List<SelectItem> cobros) {
        this.cobros = cobros;
    }

    /**
     * @return the cuentaContable
     */
    public List<SelectItem> getCuentaContable() {
        return cuentaContable;
    }

    /**
     * @param cuentaContable
     *            the cuentaContable to set
     */
    public void setCuentaContable(List<SelectItem> cuentaContable) {
        this.cuentaContable = cuentaContable;
    }

    /**
     * @return the dto
     */
    public ConceptosBIDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ConceptosBIDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the conceptos
     */
    public List<SelectItem> getConceptos() {
        return conceptos;
    }

    /**
     * @param conceptos
     *            the conceptos to set
     */
    public void setConceptos(List<SelectItem> conceptos) {
        this.conceptos = conceptos;
    }

    /**
     * @return the moduloOrigen
     */
    public String getModuloOrigen() {
        return moduloOrigen;
    }

    /**
     * @param moduloOrigen
     *            the moduloOrigen to set
     */
    public void setModuloOrigen(String moduloOrigen) {
        this.moduloOrigen = moduloOrigen;
    }

    /**
     * @return the grpServicioConceptoBusiness
     */
    public IGRPServicioConceptoBusiness getGrpServicioConceptoBusiness() {
        return grpServicioConceptoBusiness;
    }

    /**
     * @param grpServicioConceptoBusiness
     *            the grpServicioConceptoBusiness to set
     */
    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

    /**
     * @return the selected
     */
    public GRPServicioConceptoDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(GRPServicioConceptoDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the popupImpuesto
     */
    public Boolean getPopupImpuesto() {
        return popupImpuesto;
    }

    /**
     * @param popupImpuesto
     *            the popupImpuesto to set
     */
    public void setPopupImpuesto(Boolean popupImpuesto) {
        this.popupImpuesto = popupImpuesto;
    }

    /**
     * @return the grpServicioBIBusiness
     */
    public IGRPServicioBIBusiness getGrpServicioBIBusiness() {
        return grpServicioBIBusiness;
    }

    /**
     * @param grpServicioBIBusiness
     *            the grpServicioBIBusiness to set
     */
    public void setGrpServicioBIBusiness(IGRPServicioBIBusiness grpServicioBIBusiness) {
        this.grpServicioBIBusiness = grpServicioBIBusiness;
    }

    /**
     * @return the agrupacionServicios
     */
    public List<SelectItem> getAgrupacionServicios() {
        return agrupacionServicios;
    }

    /**
     * @param agrupacionServicios
     *            the agrupacionServicios to set
     */
    public void setAgrupacionServicios(List<SelectItem> agrupacionServicios) {
        this.agrupacionServicios = agrupacionServicios;
    }

    /**
     * @return the elemento
     */
    public GRPServicioConceptoDTO getElemento() {
        return elemento;
    }

    /**
     * @param elemento
     *            the elemento to set
     */
    public void setElemento(GRPServicioConceptoDTO elemento) {
        this.elemento = elemento;
    }

    /**
     * @return the confirmacionEliminar
     */
    public String getConfirmacionEliminar() {
        return confirmacionEliminar;
    }

    /**
     * @param confirmacionEliminar
     *            the confirmacionEliminar to set
     */
    public void setConfirmacionEliminar(String confirmacionEliminar) {
        this.confirmacionEliminar = confirmacionEliminar;
    }

    /**
     * @return the anadirEtiquetaAbonado
     */
    public boolean isAnadirEtiquetaAbonado() {
        return anadirEtiquetaAbonado;
    }

    /**
     * @param anadirEtiquetaAbonado
     *            the anadirEtiquetaAbonado to set
     */
    public void setAnadirEtiquetaAbonado(boolean anadirEtiquetaAbonado) {
        this.anadirEtiquetaAbonado = anadirEtiquetaAbonado;
    }

}
