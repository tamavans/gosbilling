package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.SortFileEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.sepa.business.IGenDebitoBusiness;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class GenerarRemesaExtraBean extends BasicBean {

    private static final long serialVersionUID = 8601902946135813969L;

    private static final Logger logger = Logger.getLogger(GenerarRemesaExtraBean.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;
    private IGenDebitoBusiness genDebitoBusiness;
    private IGenDebitoBusiness genDebitoStripeBusiness;
    private ISSHBusiness sshBusiness;

    private List<SelectItem> listFormasPago;
    private Long formaPago;
    private Date fecha = null;
    private String fichero = null;
    private Boolean simulacion = true;
    private List<CarteraCODTO> listCartera = new ArrayList<>();
    private CarteraCODTO[] seleccion = null;

    private boolean todosPagosPedientes = false;
    private boolean mostrarFicheros = false;

    private List<SelectItem> ficheros = new ArrayList<>();
    private String directorio;
    private GosStreamedContent file;
    private List<FormaPagoCODTO> formasPago;
    private String codigoBanco;
    private Boolean formatoXML = true;
    private boolean tipDocum8 = false;
    private String correoNotificacion;
    private Long stripe = null;

    private List<SelectItem> listaSeries;
    private Long[] listaSeriesSelected = null;

    @Override
    public void init() {

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    stripe = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

            FormaPagoCODTO fpago = new FormaPagoCODTO();
            fpago.setFiltroN19(Boolean.TRUE);
            formasPago = formaPagoCOBusiness.find(fpago);
            listFormasPago = UtilsEnum.instance.parser2SelectItem(formasPago);

            if (listFormasPago != null && stripe != null) {
                listFormasPago.add(new SelectItem(stripe, "STRIPE"));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (param != null && !StringUtils.isBlank(param.getValor()) && (new File(param.getValor()).isDirectory())) {
                directorio = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_GENDEBITO_TIPODOCUM_8);
            tipDocum8 = (param != null && StringUtils.equals("1", param.getValor()));

            getSelectNumSerie();
            mostrarPagosPendientes();

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void getSelectNumSerie() throws BusinessException, RuleException {

        List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.find(new NumSerieBIDTO());

        listaSeries = new ArrayList<>();

        for (NumSerieBIDTO item : listNumSerie) {
            SelectItem selectItem = new SelectItem(item.getId().toString(), item.getName());
            listaSeries.add(selectItem);
        }

        Collections.sort(listaSeries, new Comparator<SelectItem>() {
            @Override
            public int compare(SelectItem o1, SelectItem o2) {
                return StringUtils.compare(o1.getLabel(), o2.getLabel());
            }
        });
    }

    public void handleFiltroCartera() {
        mostrarPagosPendientes();
        filtrarSeries();
    }

    public void mostrarPagosPendientes() {
        try {
            CarteraCODTO filtro = new CarteraCODTO();
            if (!todosPagosPedientes) {
                filtro.setFecRemesa(new Date());
            }
            filtro.setTipDocum(tipDocum8 ? 8l : null);
            listCartera = carteraCOBusiness.findCSBExtraordinario(filtro);

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void filtrarSeries() {

        if (listaSeriesSelected != null && listaSeriesSelected.length > 0) {

            List<Long> lista = Arrays.asList(listaSeriesSelected);
            Iterator<CarteraCODTO> iterator = listCartera.iterator();

            while (iterator.hasNext()) {
                CarteraCODTO item = iterator.next();
                Long fNumSerie = item.getFactura() != null ? item.getFactura().getNumSerieBIDTO().getId() : null;
                Long cNumSerie = item.getCliente() != null ? item.getCliente().getNumSerie().getId() : null;

                if (!lista.contains(fNumSerie) || !lista.contains(cNumSerie)) {
                    iterator.remove();
                }
            }
        }
    }

    public void bancoOnFocusOff() {
        refrescar(null);
    }

    public void refrescar(ActionEvent evt) {
        seleccion = new CarteraCODTO[] {};

        if (!StringUtils.isEmpty(codigoBanco)) {

            List<Long> fpseleccion = new ArrayList<>();

            for (FormaPagoCODTO fpago : formasPago) {
                if (!StringUtils.isBlank(fpago.getCodCCCCobro())
                        && (StringUtils.equalsIgnoreCase(codigoBanco, StringUtils.substring(StringUtils.trim(fpago.getCodCCCCobro()), 4, 8)))) {
                    fpseleccion.add(fpago.getId());
                }
            }

            if (!fpseleccion.isEmpty()) {

                List<CarteraCODTO> tmpList = new ArrayList<>();

                for (CarteraCODTO item : listCartera) {
                    for (Long value : fpseleccion) {
                        if (item.getIndFormapago() != null && item.getIndFormapago().longValue() == value.longValue()) {
                            tmpList.add(item);
                            break;
                        }
                    }
                }
                seleccion = tmpList.toArray(new CarteraCODTO[] {});
            }
        }
    }

    public void generarRemesaExtra(ActionEvent evt) {

        boolean existe = false;
        List<CarteraCODTO> lCartera = new ArrayList<>();

        if (fecha == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_VALIDAR_FECHA_CARGO)));
        } else {
            if (StringUtils.isBlank(fichero)) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_VALIDAR_FICHERO)));
            } else {
                if (formaPago == null) {
                    // la forma de pago es obligatoria
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_FORMAP_OBL)));
                } else {
                    // comprobar si existe --> <nombre_forma_pago>_<ccc>"nombre"
                    FormaPagoCODTO fpago = null;
                    for (FormaPagoCODTO item : formasPago) {
                        if (item.getId().equals(formaPago)) {
                            fpago = item;
                            break;
                        }
                    }

                    if (StringUtils.isBlank(fpago.getCodCCCCobro())) {
                        // No se puede generar la remesa para esta forma de pago por que no tiene definido el número de cuenta
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_FORMAP_SIN_CCC)));
                    } else {
                        File f = new File(directorio + "/" + fpago.getName() + "_" + fpago.getCodCCCCobro() + fichero);
                        if (f.exists()) {
                            // no se puede generar la remesa, ya existe una remesa con el mismo nombre.
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_FICH_EXISTE)));
                        } else {
                            if (listCartera != null && !listCartera.isEmpty()) {

                                for (CarteraCODTO cartera : listCartera) {
                                    existe = false;
                                    if (seleccion != null) {
                                        for (int i = 0, max = seleccion.length; i < max; i++) {
                                            // ¡Ojo! comparamos por referencia por que se han copiado al seleccionarlos de la tabla.
                                            if (existe = seleccion[i] == cartera) {
                                                break;
                                            }
                                        }
                                    }

                                    if ((existe && (cartera.getIndRemesaExpres() == null || cartera.getIndRemesaExpres().intValue() == 0))
                                            || (!existe && cartera.getIndRemesaExpres() != null && cartera.getIndRemesaExpres().intValue() == 1)) {
                                        // Actualizar el item,
                                        cartera.setIndRemesaExpres(
                                                (existe && (cartera.getIndRemesaExpres() == null || cartera.getIndRemesaExpres().intValue() == 0)) ? 1
                                                        : null);
                                        lCartera.add(cartera);
                                    }
                                }

                                if (lCartera != null && !lCartera.isEmpty()) {
                                    try {
                                        carteraCOBusiness.updateCSBExtra(lCartera);
                                    } catch (BusinessException e) {
                                        logger.error(e.getMessage(), e);
                                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                                StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                                    }
                                }
                            }
                            if (stripe != null && getFormaPago().equals(stripe)) {
                                generarDebitoStripe();
                            } else {

                                if (Boolean.TRUE.equals(getFormatoXML())) {
                                    generarDebitoXML();
                                } else {
                                    generarDebitoTXT();
                                }
                            }
                            leerFicheros();
                        }
                    }
                }

            }
        }

    }

    private void generarDebitoStripe() {
        genDebitoStripeBusiness.init();

        genDebitoStripeBusiness.setSimular(getSimulacion());
        genDebitoStripeBusiness.setNombreFichero(getFichero());
        genDebitoStripeBusiness.setIdFormaPago(getFormaPago());
        genDebitoStripeBusiness.setRemesaExpress(Boolean.TRUE);
        genDebitoStripeBusiness.setCorreoNotificacion(getCorreoNotificacion());
        GosUser go = JSFUtils.instance.getUser();
        if (go != null)
            genDebitoStripeBusiness.setUsername(go.getSessionProfile().name() + go.getUsername());
        try {
            genDebitoStripeBusiness.doRemesa();
        } catch (RuleException re) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private void generarDebitoXML() {
        genDebitoBusiness.init();
        genDebitoBusiness.setSimular(getSimulacion());
        genDebitoBusiness.setNombreFichero(getFichero());
        genDebitoBusiness.setFechaCobro(getFecha());
        genDebitoBusiness.setIdFormaPago(null);
        // genDebitoBean.setIdFormaPago(getFormaPago());
        genDebitoBusiness.setFormaCobro(getFormaPago());
        genDebitoBusiness.setRemesaExpress(Boolean.TRUE);
        genDebitoBusiness.setCorreoNotificacion(getCorreoNotificacion());
        try {
            genDebitoBusiness.doRemesa();
        } catch (RuleException re) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        // new Thread(genDebitoBean).start();
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage());
    }

    private void generarDebitoTXT() {
        List<String> params = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy");

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA_SIM)
                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA)) {
            setSimulacion(true);
        }

        if (!StringUtils.isBlank(getFichero())) {
            params.add(" -f " + getFichero());
        }

        if (getFecha() != null) {
            params.add(" -d " + sdf.format(getFecha()));
        }

        if (getFormaPago() != null) {
            params.add(" -m " + getFormaPago());
        } else {
            params.add(" -m "); // indica q es una extra ordinaria
        }

        if (Boolean.TRUE.equals(getSimulacion())) {
            params.add(" -g 1");
        }
        try {
            sshBusiness.ejecutarComando(FinalParamGSEnum.CO_GENDEBITOLANZADOR, params.toArray(new String[] {}));
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (RuleException re) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private void leerFicheros() {
        File[] files = null;
        mostrarFicheros = true;
        if (!StringUtils.isBlank(directorio)) {
            File d = new File(directorio);
            files = d.listFiles();
            Arrays.sort(files, SortFileEnum.instance.ordernarModificacionDescendente);
            for (File f : files) {
                if (f.isFile() && UtilsEnum.instance.equalsObject(new Date(f.lastModified()), new Date())
                        && StringUtils.indexOf(f.getName(), fichero) >= 0) {
                    ficheros.add(new SelectItem(f, f.getName()));
                }
            }
        }
    }

    public void descargar(ActionEvent evt) {
        SelectItem item = (SelectItem) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            try {
                File f = ((File) item.getValue());
                file = new GosStreamedContent(new FileInputStream(f), f.getName(), "text/plain");
            } catch (FileNotFoundException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public IGenDebitoBusiness getGenDebitoBusiness() {
        return genDebitoBusiness;
    }

    public void setGenDebitoBusiness(IGenDebitoBusiness genDebitoBusiness) {
        this.genDebitoBusiness = genDebitoBusiness;
    }

    public IGenDebitoBusiness getGenDebitoStripeBusiness() {
        return genDebitoStripeBusiness;
    }

    public void setGenDebitoStripeBusiness(IGenDebitoBusiness genDebitoStripeBusiness) {
        this.genDebitoStripeBusiness = genDebitoStripeBusiness;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public boolean isMostrarFicheros() {
        return mostrarFicheros;
    }

    public void setMostrarFicheros(boolean mostrarFicheros) {
        this.mostrarFicheros = mostrarFicheros;
    }

    public List<SelectItem> getFicheros() {
        return ficheros;
    }

    public void setFicheros(List<SelectItem> ficheros) {
        this.ficheros = ficheros;
    }

    public GosStreamedContent getFile() {
        return file;
    }

    public void setFile(GosStreamedContent file) {
        this.file = file;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getFichero() {
        return fichero;
    }

    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    public Boolean getSimulacion() {
        return simulacion;
    }

    public void setSimulacion(Boolean simulacion) {
        this.simulacion = simulacion;
    }

    public List<SelectItem> getListFormasPago() {
        return listFormasPago;
    }

    public void setListFormasPago(List<SelectItem> listFormasPago) {
        this.listFormasPago = listFormasPago;
    }

    public Long getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(Long formaPago) {
        this.formaPago = formaPago;
    }

    public List<CarteraCODTO> getListCartera() {
        return listCartera;
    }

    public void setListCartera(List<CarteraCODTO> listCartera) {
        this.listCartera = listCartera;
    }

    public CarteraCODTO[] getSeleccion() {
        return seleccion;
    }

    public void setSeleccion(CarteraCODTO[] seleccion) {
        this.seleccion = seleccion;
    }

    public boolean isTodosPagosPedientes() {
        return todosPagosPedientes;
    }

    public void setTodosPagosPedientes(boolean todosPagosPedientes) {
        this.todosPagosPedientes = todosPagosPedientes;
    }

    public List<FormaPagoCODTO> getFormasPago() {
        return formasPago;
    }

    public void setFormasPago(List<FormaPagoCODTO> formasPago) {
        this.formasPago = formasPago;
    }

    public String getCodigoBanco() {
        return codigoBanco;
    }

    public void setCodigoBanco(String codigoBanco) {
        this.codigoBanco = codigoBanco;
    }

    public Boolean getFormatoXML() {
        return formatoXML;
    }

    public void setFormatoXML(Boolean formatoXML) {
        this.formatoXML = formatoXML;
    }

    public String getCorreoNotificacion() {
        return correoNotificacion;
    }

    public Long getStripe() {
        return stripe;
    }

    public void setCorreoNotificacion(String correoNotificacion) {
        this.correoNotificacion = correoNotificacion;
    }

    public void setStripe(Long stripe) {
        this.stripe = stripe;
    }

    public List<SelectItem> getListaSeries() {
        return listaSeries;
    }

    public void setListaSeries(List<SelectItem> listaSeries) {
        this.listaSeries = listaSeries;
    }

    public Long[] getListaSeriesSelected() {
        return listaSeriesSelected;
    }

    public void setListaSeriesSelected(Long[] listaSeriesSelected) {
        this.listaSeriesSelected = listaSeriesSelected;
    }

}
