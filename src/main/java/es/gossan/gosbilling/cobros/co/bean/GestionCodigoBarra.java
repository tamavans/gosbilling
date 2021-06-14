package es.gossan.gosbilling.cobros.co.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ControladorCajasEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoBarrasDTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GestionCodigoBarra extends BasicBean {

    private static final String MODO_PAGO_ACUMULADO = "2";
    private static final String MOD_DESAPLICA = "1";

    /**
     * serial uidd
     */
    private static final long serialVersionUID = -9051295817245635597L;

    private static Logger logger = Logger.getLogger(GestionCodigoBarra.class);

    private ICollectionCOBusiness collectionCOBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private List<CodigoBarrasDTO> list;
    private List<CodigoBarrasDTO> listPagosErrores;
    private CodigoBarrasDTO codigoBarras;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private Long codCabeceraCaja = null;
    private boolean desaplicar = false;
    private Double imptotal = null; // importe total de todos los recibos pagados/desplicados

    /*
     * mode es falso, trabajamos sin acumular códigos de barras;
     * 
     * mode es true, trabajamos acumulando codigos para su posterior envío.
     */
    private boolean mode = false;

    private boolean bloqueadoPorCaja = false;

    public GestionCodigoBarra() {
    }

    @Override
    public void init() {
        ParamGSDTO param;
        List<CajasUsuariosCODTO> ilist = null;
        imptotal = 0d;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BAR_CODE_MODE);
            mode = param != null && StringUtils.equals(param.getValor(), MODO_PAGO_ACUMULADO);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BARCODE_DESAPLICA);
            desaplicar = param != null && StringUtils.equalsIgnoreCase(param.getValor(), MOD_DESAPLICA);

            GosUser gosUser = JSFUtils.instance.getUser();
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(gosUser.getUsername());
            ilist = cajasUsuariosCOBusiness.find(filtro);
            filtro = null;
            if (ilist == null || ilist.isEmpty()) {
                // FacesContext.getCurrentInstance().addMessage(
                // null,
                // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                // UtilsMessagesEnum.instance
                // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_USUARIO_SIN_CAJA)));
            } else {
                CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                cabecera.setCaja(new CajasCODTO(ilist.get(0).getCodCaja()));
                cabecera.setActiva(true);
                List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                if (clist != null && !clist.isEmpty()) {
                    codCabeceraCaja = clist.get(0).getId();
                } else {
                    codCabeceraCaja = null;
                }
                bloqueadoPorCaja = ControladorCajasEnum.instance.estaBloqueada(cabecera.getCaja().getId());
            }
            ilist = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            mode = false;
        } catch (RuleException re) {
            logger.debug(re.getMessage(), re);
        }
        list = new ArrayList<CodigoBarrasDTO>();
        codigoBarras = new CodigoBarrasDTO();
        codigoBarras.setFecha(new Date());
    }

    /**
     * realiza el pago de una factura
     * 
     * @param evt
     */
    public void realizarPagoUnico(ActionEvent evt) {
        boolean error = doRealizarPago(Arrays.asList(codigoBarras));
        if (!error) {
            if (this.list == null) {
                list = new ArrayList<CodigoBarrasDTO>();
            }
            this.list.add(codigoBarras);
            imptotal += codigoBarras.getImpFactura();
            codigoBarras = new CodigoBarrasDTO();
            codigoBarras.setFecha(new Date());
        }
    }

    /**
     * realiza el pago de las facturas acumuladas
     * 
     * @param evt
     */
    public void realizarPagoMultiple(ActionEvent evt) {
        // boolean errores = doRealizarPago(list);
        doRealizarPago(list);
        list = new ArrayList<CodigoBarrasDTO>();
        codigoBarras = new CodigoBarrasDTO();
        codigoBarras.setFecha(new Date());
        // if (errores) {
        // // codigo para mostrar el listado de pagos que han generado error.
        // // if (listPagosErrores != null && !listPagosErrores.isEmpty()) {
        // // for (CodigoBarrasDTO item : listPagosErrores) {
        // // list.add(item);
        // // }
        // // }
        // }
    }

    public void addPago(ActionEvent evt) {
        try {
            FacturaBIDTO factura = null;
            try {
                factura = facturaBIBusiness.findById(new FacturaBIDTO(Long.parseLong(codigoBarras.getCodigo())));
            } catch (RuleException re) {
                factura = null;
                // si no encuentra la factura dará un ruleExc
            }
            if (factura != null) {
                if (list == null) {
                    list = new ArrayList<CodigoBarrasDTO>();
                }
                codigoBarras.setCliente(String.valueOf(factura.getCodCliente()) + " - " + factura.getTxtNombre());

                if (!StringUtils.isBlank(factura.getTxtApellido())) {
                    codigoBarras.setCliente(codigoBarras.getCliente() + " " + factura.getTxtApellido());
                }

                if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
                    codigoBarras.setCliente(codigoBarras.getCliente() + " " + factura.getTxtLastApellido());
                }

                codigoBarras.setNumFactura(factura.getNumFactura());
                codigoBarras.setImpFactura(factura.getTotFactura());
                codigoBarras.setFecha(factura.getFecEmision());

                list.add(codigoBarras);
                imptotal += (codigoBarras.getImpFactura() != null ? codigoBarras.getImpFactura() : 0);
                codigoBarras = new CodigoBarrasDTO();

            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION_NO_ENCONTRADO) + " "
                                        + (!StringUtils.isBlank(codigoBarras.getCodigo()) ? codigoBarras.getCodigo() : "")));
            }
        } catch (NumberFormatException nfe) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION) + " "
                                    + (!StringUtils.isBlank(codigoBarras.getCodigo()) ? codigoBarras.getCodigo() : "")));
        } catch (BusinessException be) {

        }
    }

    /**
     * realiza el pago de una factura
     * 
     * @param evt
     */
    public void realizarDesaplicarPagoUnico(ActionEvent evt) {
        boolean error = doDesaplicarPago(Arrays.asList(codigoBarras));
        if (!error) {
            if (this.list == null) {
                list = new ArrayList<CodigoBarrasDTO>();
            }
            this.list.add(codigoBarras);
            imptotal += (codigoBarras.getImpFactura() != null ? codigoBarras.getImpFactura() : 0);
            codigoBarras = new CodigoBarrasDTO();
            codigoBarras.setFecha(new Date());
        }
    }

    /**
     * realiza el pago de las facturas acumuladas
     * 
     * @param evt
     */
    public void realizarDesaplicarPagoMultiple(ActionEvent evt) {
        doDesaplicarPago(list);
        list = new ArrayList<CodigoBarrasDTO>();
        codigoBarras = new CodigoBarrasDTO();
        codigoBarras.setFecha(new Date());
    }

    /**
     * true si hay error, false en caso contrario.
     * 
     * @param list
     * @return
     */
    private boolean doRealizarPago(List<CodigoBarrasDTO> list) {
        CollectionsCODTO pago = null;
        List<CarteraCODTO> listPagos = null;
        boolean error = false;
        listPagosErrores = new ArrayList<CodigoBarrasDTO>();
        try {
            if (list != null && !list.isEmpty()) {
                for (CodigoBarrasDTO codigo : list) {
                    try {

                        Long numfactInterno = Long.parseLong(codigo.getCodigo());
                        listPagos = carteraCOBusiness.obtenerDatosPago(new CarteraCODTO(numfactInterno));

                        if (listPagos != null && !listPagos.isEmpty()) {
                            try {
                                boolean ispago = false;
                                for (CarteraCODTO item : listPagos) {

                                    item.setImpSaldo(Math.abs((item.getImpDebe() != null ? item.getImpDebe() : 0d)
                                            - (item.getImpHaber() != null ? item.getImpHaber() : 0d)));
                                    pago = new CollectionsCODTO();
                                    pago.setNumfactinterno(numfactInterno);
                                    pago.setCodtipdocum((int) TipoDocumentoEnum.CICLICA.getId());
                                    pago.setCodCentroEmisor(0);
                                    pago.setCodCliente(item.getCodCliente());
                                    pago.setNumFact(item.getFactura().getNumFactura());
                                    pago.setImporte(item.getImpSaldo());
                                    pago.setRealizaPago(2);
                                    pago.setCodProceso(CodigoProcesoPagoEnum.PAGO_MANUAL.getId()); // 3
                                    pago.setCodFormaPago(0l);
                                    pago.setTxtFormaPago("");
                                    pago.setFecIntro(new Date());
                                    pago.setFecCargo(codigo.getFecha());
                                    pago.setTxtObservaciones("BARCODE" + (StringUtils.isBlank(codigo.getObservaciones()) ? ""
                                            : " " + StringUtils.trim(codigo.getObservaciones())));
                                    pago.setFecCargo(new Date());
                                    pago.setCodCabeceraCaja(codCabeceraCaja);
                                    pago.setCodIntroCartera(item.getId());

                                    Integer i = collectionCOBusiness.vfnPagos(pago);
                                    ispago = i != null && i.intValue() > 0;
                                }

                                if (ispago) {
                                    FacturaBIDTO factura = facturaBIBusiness.findById(new FacturaBIDTO(numfactInterno));
                                    if (factura != null) {
                                        codigo.setCliente(String.valueOf(factura.getCodCliente()) + " - " + factura.getTxtNombre());

                                        if (!StringUtils.isBlank(factura.getTxtApellido())) {
                                            codigo.setCliente(codigo.getCliente() + " " + factura.getTxtApellido());
                                        }

                                        if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
                                            codigo.setCliente(codigo.getCliente() + " " + factura.getTxtLastApellido());
                                        }

                                        codigo.setNumFactura(factura.getNumFactura());
                                        codigo.setImpFactura(factura.getTotFactura());
                                        codigo.setFecha(factura.getFecEmision());

                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_EXITO,
                                                                (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : ""))));
                                    }
                                } else {
                                    listPagosErrores.add(codigo);
                                    error = true;
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                    UtilsMessagesEnum.instance
                                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION_NO_ENCONTRADO) + " "
                                                            + (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : "")));
                                }
                            } catch (RuleException e) {
                                listPagosErrores.add(codigo);
                                logger.debug(e.getMessage(), e);
                                error = true;
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                            }
                        } else {
                            listPagosErrores.add(codigo);
                            error = true;
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION_DEUDA_NO_ENCONTRADO)
                                            + " " + (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : "")));
                        }
                    } catch (NumberFormatException nfe) {
                        listPagosErrores.add(codigo);
                        error = true;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION) + " "
                                                + (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : "")));
                    }
                }
            }

        } catch (BusinessException e) {
            error = true;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        return error;
    }

    /**
     * true si hay error, false en caso contrario.
     * 
     * @param list
     * @return
     */
    private boolean doDesaplicarPago(List<CodigoBarrasDTO> list) {
        CollectionsCODTO pago = null;
        IntroCarteraCODTO intro = null;
        List<IntroCarteraCODTO> listPagos = null;
        boolean error = false;
        listPagosErrores = new ArrayList<CodigoBarrasDTO>();
        try {
            if (list != null && !list.isEmpty()) {
                for (CodigoBarrasDTO codigo : list) {
                    try {
                        intro = new IntroCarteraCODTO();
                        intro.setFactura(new FacturaBIDTO(Long.parseLong(codigo.getCodigo())));
                        listPagos = introCarteraCOBusiness.obtenerDatosDesaplicarPago(intro);

                        if (listPagos != null && !listPagos.isEmpty()) {
                            try {
                                intro = listPagos.get(0);
                                pago = new CollectionsCODTO();
                                pago.setCodIntroCartera(intro.getCodIntroCartera());
                                pago.setTxtObservaciones("BARCODE DESAPLICA");
                                collectionCOBusiness.bfnDesAplicarPago(pago);

                                FacturaBIDTO factura = facturaBIBusiness.findById(new FacturaBIDTO(Long.parseLong(codigo.getCodigo())));
                                if (factura != null) {
                                    codigo.setCliente(String.valueOf(intro.getCodCliente()) + " - " + factura.getTxtNombre());

                                    if (!StringUtils.isBlank(factura.getTxtApellido())) {
                                        codigo.setCliente(codigo.getCliente() + " " + factura.getTxtApellido());
                                    }

                                    if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
                                        codigo.setCliente(codigo.getCliente() + " " + factura.getTxtLastApellido());
                                    }

                                    codigo.setNumFactura(factura.getNumFactura());
                                    codigo.setImpFactura(factura.getTotFactura());
                                    codigo.setFecha(factura.getFecEmision());
                                }

                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_EXITO_DESAPLICAR,
                                                        (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : ""))));
                            } catch (RuleException e) {
                                listPagosErrores.add(codigo);
                                logger.debug(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                            }
                        } else {
                            listPagosErrores.add(codigo);

                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                            UtilsMessagesEnum.instance.getMessage(
                                                    FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION_PAGO_NO_ENCONTRADO,
                                                    (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : ""))));
                        }
                    } catch (NumberFormatException nfe) {
                        listPagosErrores.add(codigo);
                        error = true;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_VALIDACION) + " "
                                                + (!StringUtils.isBlank(codigo.getCodigo()) ? codigo.getCodigo() : "")));
                    }
                }
            }

        } catch (BusinessException e) {
            error = true;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        return error;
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

    // /**
    // * @return the introCarteraCOBusiness
    // */
    // public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
    // return introCarteraCOBusiness;
    // }
    //
    // /**
    // * @param introCarteraCOBusiness
    // * the introCarteraCOBusiness to set
    // */
    // public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness
    // introCarteraCOBusiness) {
    // this.introCarteraCOBusiness = introCarteraCOBusiness;
    // }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the list
     */
    public List<CodigoBarrasDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<CodigoBarrasDTO> list) {
        this.list = list;
    }

    /**
     * @return the codigoBarras
     */
    public CodigoBarrasDTO getCodigoBarras() {
        return codigoBarras;
    }

    /**
     * @param codigoBarras
     *            the codigoBarras to set
     */
    public void setCodigoBarras(CodigoBarrasDTO codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    /**
     * @return the mode
     */
    public boolean isMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(boolean mode) {
        this.mode = mode;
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
     * @return the codCabeceraCaja
     */
    public Long getCodCabeceraCaja() {
        return codCabeceraCaja;
    }

    /**
     * @param codCabeceraCaja
     *            the codCabeceraCaja to set
     */
    public void setCodCabeceraCaja(Long codCabeceraCaja) {
        this.codCabeceraCaja = codCabeceraCaja;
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
     * @return the desaplicar
     */
    public boolean isDesaplicar() {
        return desaplicar;
    }

    /**
     * @param desaplicar
     *            the desaplicar to set
     */
    public void setDesaplicar(boolean desaplicar) {
        this.desaplicar = desaplicar;
    }

    /**
     * @return the facturaBIBusiness
     */
    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    /**
     * @param facturaBIBusiness
     *            the facturaBIBusiness to set
     */
    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    /**
     * @return the imptotal
     */
    public final Double getImptotal() {
        return imptotal;
    }

    /**
     * @param imptotal
     *            the imptotal to set
     */
    public final void setImptotal(Double imptotal) {
        this.imptotal = imptotal;
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public final IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public final void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the carteraCOBusiness
     */
    public final ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public final void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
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
