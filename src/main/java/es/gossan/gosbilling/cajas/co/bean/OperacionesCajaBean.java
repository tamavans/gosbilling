/**
 * 
 */
package es.gossan.gosbilling.cajas.co.bean;

import java.util.Collections;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ControladorCajasEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IConceptosCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IOperacionesCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.IndOperacionCajaEnum;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public class OperacionesCajaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5228385881900225750L;
    private static final Logger logger = Logger.getLogger(OperacionesCajaBean.class);

    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IConceptosCajaCOBusiness conceptosCajaCOBusiness;

    private List<OperacionesCajaCODTO> list;
    private OperacionesCajaCODTO selected;

    private CabecerasCajaCODTO cabecera = null;
    private boolean error = false; // indica si hay algun error en la carga de la pantalla.

    // popup de operaciones cobro y pagos
    private boolean visible = false; // abre cierra el popup
    private OperacionesCajaCODTO dto = null;

    private List<SelectItem> conceptos;
    private String conceptoSeleccionado;

    private boolean bloqueadoPorCaja = false;

    /*
     * (non-Javadoc)
     * 
     * @see es.gossan.core.bean.BasicBean#init()
     * 
     * Iniciamos el listado de operaciones, recuperamos la cabecera para posteriores operaciones de cobro y pagos y comprobamos que el usuario tenga
     * permisos sobre la caja.
     */
    @Override
    public void init() {
        /*
         * Caso 0: el usuario no tiene permisos
         * 
         * Caso 1: el usuario tiene permisos pero no hay operaciones
         * 
         * Caso 2: el usuario tiene permisos y existen operaciones.
         * 
         * Caos 3: parametros incorrectos.
         * 
         * Caso 4: Caja no encontrada.
         * 
         * Caso 5: Usuario no valido.
         */
        CajasUsuariosCODTO caja = processRequest();
        error = true;
        try {
            if (caja != null && caja.getCodCaja() != null) {

                bloqueadoPorCaja = ControladorCajasEnum.instance.estaBloqueada(caja.getCodCaja());

                GosUser user = JSFUtils.instance.getUser();
                if (user != null && !StringUtils.isBlank(user.getUsername())) {
                    List<CajasUsuariosCODTO> cuList = null;
                    CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
                    filtro.setCodCaja(caja.getCodCaja());
                    filtro.setTxtUsuario(user.getUsername());

                    cuList = cajasUsuariosCOBusiness.find(filtro);
                    filtro = null;

                    if (cuList != null && !cuList.isEmpty()) {
                        cuList = null; // liberamos las referencias
                        OperacionesCajaCODTO opfiltro = new OperacionesCajaCODTO();
                        cabecera = new CabecerasCajaCODTO();
                        cabecera.setCaja(new CajasCODTO());
                        cabecera.getCaja().setId(caja.getCodCaja());

                        opfiltro.setCabecera(cabecera);
                        list = operacionesCajaCOBusiness.find(opfiltro);
                        if (list != null && !list.isEmpty()) {
                            cabecera.setId(list.get(0).getCabecera().getId());
                        } else {
                            cabecera.setActiva(true);
                            List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                            if (clist != null && !clist.isEmpty()) {
                                cabecera = clist.get(0);
                                clist = null;
                            } else {
                                cabecera = null;
                            }
                        }

                        // recuperamos las acciones de intro cartera.
                        if (cabecera != null && cabecera.getId() != null) {
                            IntroCarteraCODTO filtroIntro = new IntroCarteraCODTO();
                            OperacionesCajaCODTO operacion = null;
                            List<IntroCarteraCODTO> ilist = null;
                            filtroIntro.setCodCabeceraCaja(cabecera.getId());
                            ilist = introCarteraCOBusiness.find(filtroIntro);
                            long contador = 0;
                            if (ilist != null && !ilist.isEmpty()) {
                                for (IntroCarteraCODTO item : ilist) {
                                    operacion = new OperacionesCajaCODTO();
                                    operacion.setId(--contador);
                                    operacion.setCabecera(cabecera);
                                    operacion.setCodIntroCartera(item.getCodIntroCartera());

                                    if (item.getTipDocum() != null && TipoDocumentoEnum.ABONO.getId() == item.getTipDocum()
                                            && item.getCodOrigenIntro() != null
                                            && item.getCodOrigenIntro().longValue() != CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId()) {
                                        operacion.setIndOperacion(IndOperacionCajaEnum.SALIDA.getValor()); // cobros
                                        operacion.setImpOperacion(item.getImpDebe());
                                    } else {
                                        operacion.setIndOperacion(IndOperacionCajaEnum.ENTRADA.getValor()); // cobros
                                        operacion.setImpOperacion(item.getImpHaber());
                                    }

                                    operacion.setConcepto(new ConceptosCajaCODTO());
                                    operacion.getConcepto().setId(-1l);
                                    if (item.getCodOrigenIntro() != null
                                            && item.getCodOrigenIntro().longValue() == CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId()) {
                                        operacion.getConcepto().setName(CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getName()); // codOrigen.
                                    } else {
                                        if (item.getTipDocum() != null && TipoDocumentoEnum.ABONO.getId() == item.getTipDocum()) {
                                            operacion.getConcepto().setName(CodigoProcesoPagoEnum.ABONO.getName()); // codOrigen.
                                        } else {
                                            operacion.getConcepto().setName(
                                                    UtilsMessagesEnum.instance
                                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_LISTADO_OPERACION_ESTADO_PAGO_MANUAL)); // codOrigen.
                                        }
                                    }
                                    operacion.setDescription(item.getTxtObservaciones());
                                    operacion.setFecOperacion(item.getFecIntro());
                                    operacion.setTipo(1);
                                    if (item.getFactura() != null) {
                                        operacion.setNumFactura(item.getFactura().getNumFactura());
                                    }
                                    operacion.setTxtUsuario(item.getUsuario());
                                    list.add(operacion);
                                }
                            }
                            Collections.sort(list, CompararOperacionesCaja.instance);
                            error = false;
                        }

                        conceptos = UtilsEnum.instance.parser2SelectItem(conceptosCajaCOBusiness.find(new ConceptosCajaCODTO()));

                    } else {
                        // El usuario no tiene permisos para acceder al listado de operaciones de esta caja.
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_LISTADO_OPERACION_VALIDAR_USUARIO)));
                    }

                } else {
                    // Usuario no encontrado.
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_LISTADO_OPERACION_VALIDAR_USR_NO_ENCONTRADO)));
                }
            } else {
                // No se ha indicado una caja correcta
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_LISTADO_OPERACION_VALIDAR_CAJA)));
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage("messages",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage("messages", new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private CajasUsuariosCODTO processRequest() {
        CajasUsuariosCODTO caja = null;
        String valor = "";

        valor = JSFUtils.instance.getParameter(AttributeEnum.CAJA.name().toLowerCase());
        if (!StringUtils.isBlank(valor)) {
            try {
                Long id = Long.parseLong(valor);
                caja = new CajasUsuariosCODTO();
                caja.setCodCaja(id);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
        return caja;
    }

    public void cobro(ActionEvent evt) {
        dto = new OperacionesCajaCODTO();
        dto.setCabecera(cabecera);
        dto.setConcepto(new ConceptosCajaCODTO());
        dto.setIndOperacion(IndOperacionCajaEnum.ENTRADA.getValor());
        conceptoSeleccionado = "";
        visible = true;
    }

    public void pago(ActionEvent evt) {
        dto = new OperacionesCajaCODTO();
        dto.setConcepto(new ConceptosCajaCODTO());
        dto.setIndOperacion(IndOperacionCajaEnum.SALIDA.getValor());
        dto.setCabecera(cabecera);
        conceptoSeleccionado = "";
        visible = true;
    }

    public void realizarAccion(ActionEvent evt) {
        double totalEnCaja = 0.0;
        try {
            boolean recargarConceptos = false;

            if (dto.getIndOperacion() != null && dto.getIndOperacion().intValue() == 0) {
                totalEnCaja = operacionesCajaCOBusiness.calcularTotalEnCaja(dto);
                if (dto.getImpOperacion() != null && dto.getImpOperacion().doubleValue() > totalEnCaja) {
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_LISTADO_OPERACION_SALDO_INSUFICIENTE));
                }
            }

            if (!StringUtils.isBlank(conceptoSeleccionado)) {
                SelectItem encontrado = null;
                if (conceptos != null && !conceptos.isEmpty()) {
                    for (SelectItem item : conceptos) {
                        if (StringUtils.equalsIgnoreCase(item.getLabel(), conceptoSeleccionado)) {
                            encontrado = item;
                            break;
                        }
                    }
                }
                if (encontrado != null) {
                    dto.getConcepto().setName(encontrado.getLabel());
                    dto.getConcepto().setId((Long) encontrado.getValue());
                } else {
                    dto.getConcepto().setName(conceptoSeleccionado);
                    recargarConceptos = true;
                }
            }

            operacionesCajaCOBusiness.create(dto);
            if (recargarConceptos) {
                conceptos = UtilsEnum.instance.parser2SelectItem(conceptosCajaCOBusiness.find(new ConceptosCajaCODTO()));
            }
            visible = false;
            list.add(dto);
            Collections.sort(list, CompararOperacionesCaja.instance);

        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void deshacer(ActionEvent evt) {
        // desaplicamos la operacion, primero debemos identificar si el registro pertenece a la tabla de operaciones o es un pago manual o cobro por
        // codigo de barras.
        try {
            if (selected != null) {
                switch (selected.getTipo()) {
                    case 0:
                        operacionesCajaCOBusiness.delete(selected);
                        break;
                    default:
                        // pago manual.
                        CollectionsCODTO coDto = new CollectionsCODTO();
                        coDto.setCodIntroCartera(selected.getCodIntroCartera());
                        coDto.setCodCausa(null);
                        coDto.setNomFichero(null);
                        coDto.setCodCabeceraCaja(cabecera.getId());
                        collectionCOBusiness.bfnDesAplicarPago(coDto);
                }
            }
            visible = false;
            list.remove(selected);
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cerrar(ActionEvent evt) {
        visible = false;
    }

    public String volver() {
        return StaticRed.MIS_CAJAS + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the operacionesCajaCOBusiness
     */
    public IOperacionesCajaCOBusiness getOperacionesCajaCOBusiness() {
        return operacionesCajaCOBusiness;
    }

    /**
     * @param operacionesCajaCOBusiness
     *            the operacionesCajaCOBusiness to set
     */
    public void setOperacionesCajaCOBusiness(IOperacionesCajaCOBusiness operacionesCajaCOBusiness) {
        this.operacionesCajaCOBusiness = operacionesCajaCOBusiness;
    }

    /**
     * @return the cajasUsuariosCOBusiness
     */
    public ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

    /**
     * @return the cabecerasCajaCOBusiness
     */
    public ICabecerasCajaCOBusiness getCabecerasCajaCOBusiness() {
        return cabecerasCajaCOBusiness;
    }

    /**
     * @param cabecerasCajaCOBusiness
     *            the cabecerasCajaCOBusiness to set
     */
    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the list
     */
    public List<OperacionesCajaCODTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<OperacionesCajaCODTO> list) {
        this.list = list;
    }

    /**
     * @return the cabecera
     */
    public CabecerasCajaCODTO getCabecera() {
        return cabecera;
    }

    /**
     * @param cabecera
     *            the cabecera to set
     */
    public void setCabecera(CabecerasCajaCODTO cabecera) {
        this.cabecera = cabecera;
    }

    /**
     * @return the error
     */
    public boolean isError() {
        return error;
    }

    /**
     * @param error
     *            the error to set
     */
    public void setError(boolean error) {
        this.error = error;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the dto
     */
    public OperacionesCajaCODTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(OperacionesCajaCODTO dto) {
        this.dto = dto;
    }

    /**
     * @return the collectionCOBusiness
     */
    public ICollectionCOBusiness getCollectionCOBusiness() {
        return collectionCOBusiness;
    }

    /**
     * @param collectionCOBusiness
     *            the collectionCOBusiness to set
     */
    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    /**
     * @return the selected
     */
    public OperacionesCajaCODTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(OperacionesCajaCODTO selected) {
        this.selected = selected;
    }

    /**
     * @return the conceptosCajaCOBusiness
     */
    public IConceptosCajaCOBusiness getConceptosCajaCOBusiness() {
        return conceptosCajaCOBusiness;
    }

    /**
     * @param conceptosCajaCOBusiness
     *            the conceptosCajaCOBusiness to set
     */
    public void setConceptosCajaCOBusiness(IConceptosCajaCOBusiness conceptosCajaCOBusiness) {
        this.conceptosCajaCOBusiness = conceptosCajaCOBusiness;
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
     * @return the conceptoSeleccionado
     */
    public String getConceptoSeleccionado() {
        return conceptoSeleccionado;
    }

    /**
     * @param conceptoSeleccionado
     *            the conceptoSeleccionado to set
     */
    public void setConceptoSeleccionado(String conceptoSeleccionado) {
        this.conceptoSeleccionado = conceptoSeleccionado;
    }

    /**
     * @return the bloqueadoPorCaja
     */
    public final boolean isBloqueadoPorCaja() {
        return bloqueadoPorCaja;
    }

    /**
     * @param bloqueadoPorCaja
     *            the bloqueadoPorCaja to set
     */
    public final void setBloqueadoPorCaja(boolean bloqueadoPorCaja) {
        this.bloqueadoPorCaja = bloqueadoPorCaja;
    }

}
