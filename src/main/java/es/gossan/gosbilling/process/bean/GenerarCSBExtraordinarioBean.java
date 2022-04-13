package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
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
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.SortFileEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class GenerarCSBExtraordinarioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private static final Logger logger = Logger.getLogger(GenerarCSBExtraordinarioBean.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<SelectItem> formasp;
    private Long formaPago;
    private Date fecha;
    private String fichero;
    private Boolean simulacion;
    private List<CarteraCODTO> clientes;
    private CarteraCODTO[] seleccion;

    private CallBackAction cbAction;

    // flags
    private boolean visible;
    private boolean todosPagosPedientes; // false: se muestran filtrados, true: se muestran todos;
    private boolean mostrarFicheros;

    private List<SelectItem> ficheros;
    private String directorio;
    private GosStreamedContent file;
    private List<FormaPagoCODTO> formasPago;
    private String banco; // codigo de banco a filtrar.
    private Boolean javaDebito;
    private boolean tipDocum8 = false;
    private String correoNotificacion;
    private Long stripe = null;

    @Override
    public void init() {
        simulacion = true;
        visible = false;
        todosPagosPedientes = false;
        javaDebito = true;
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
            formasp = UtilsEnum.instance.parser2SelectItem(formasPago);
            fpago = null;
            if (formasp != null && stripe != null) {
                formasp.add(new SelectItem(stripe, "STRIPE"));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (param != null && !StringUtils.isBlank(param.getValor()) && (new File(param.getValor()).isDirectory())) {
                directorio = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_GENDEBITO_TIPODOCUM_8);
            tipDocum8 = (param != null && StringUtils.equals("1", param.getValor()));

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrir() {
        visible = true;
        fecha = null;
        fichero = null;
        simulacion = Boolean.TRUE;
        mostrarFicheros = false;
        ficheros = null;
        mostrarPorFecha(null);
    }

    // muestra el popup y registra el listener para llamarlo cuando finalice la acción.
    public void abrir(CallBackAction cba) {
        cbAction = cba;
        abrir();
    }

    public void cerrar() {
        visible = false;
        ficheros = null;
        mostrarFicheros = false;
        seleccion = null;
    }

    public void lanzarAccion(ActionEvent evt) {

        boolean existe = false;
        List<CarteraCODTO> elist = new ArrayList<CarteraCODTO>();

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
                    FormaPagoCODTO ele = null;
                    for (FormaPagoCODTO item : formasPago) {
                        if (formaPago.longValue() == item.getId().longValue()) {
                            ele = item;
                            break;
                        }
                    }

                    if (StringUtils.isBlank(ele.getCodCCCCobro())) {
                        // No se puede generar la remesa para esta forma de pago por que no tiene definido el número de cuenta
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_FORMAP_SIN_CCC)));
                    } else {
                        File f = new File(directorio + "/" + ele.getName() + "_" + ele.getCodCCCCobro() + fichero);
                        if (f.exists()) {
                            // no se puede generar la remesa, ya existe una remesa con el mismo nombre.
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_EXTRA_FICH_EXISTE)));
                        } else {
                            f = null;

                            if (clientes != null && !clientes.isEmpty()) {

                                for (CarteraCODTO item : clientes) {
                                    existe = false;
                                    if (seleccion != null) {
                                        for (int i = 0, max = seleccion.length; i < max; i++) {
                                            // ¡Ojo! comparamos por referencia por que se han copiado al seleccionarlos de la tabla.
                                            if (existe = seleccion[i] == item) {
                                                break;
                                            }
                                        }
                                    }

                                    if ((existe && (item.getIndRemesaExpres() == null || item.getIndRemesaExpres().intValue() == 0))
                                            || (!existe && item.getIndRemesaExpres() != null && item.getIndRemesaExpres().intValue() == 1)) {
                                        // Actualizar el item,
                                        item.setIndRemesaExpres(
                                                (existe && (item.getIndRemesaExpres() == null || item.getIndRemesaExpres().intValue() == 0)) ? 1
                                                        : null);
                                        elist.add(item);
                                    }
                                }

                                if (elist != null && !elist.isEmpty()) {
                                    try {
                                        carteraCOBusiness.updateCSBExtra(elist);
                                    } catch (BusinessException e) {
                                        logger.error(e.getMessage(), e);
                                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                                StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                                    }
                                }
                            }
                            if (cbAction != null) {
                                cbAction.action();
                            }
                        }
                    }
                }

            }
        }

    }

    public void leerFicheros() {
        File[] files = null;
        // Ordenamos de mayor a menor (más reciente a menos)
        mostrarFicheros = true;
        if (!StringUtils.isBlank(directorio)) {
            File d = new File(directorio);
            ficheros = new ArrayList<SelectItem>();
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

    public void mostrarPorFecha(ActionEvent evt) {
        todosPagosPedientes = false;
        try {
            CarteraCODTO filtro = new CarteraCODTO();
            filtro.setFecRemesa(new Date());
            filtro.setTipDocum(tipDocum8 ? 8l : null);
            clientes = carteraCOBusiness.findCSBExtraordinario(filtro);
            filtro = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void mostrarTodos(ActionEvent evt) {
        todosPagosPedientes = true;
        try {
            CarteraCODTO filtro = new CarteraCODTO();
            filtro.setTipDocum(tipDocum8 ? 8l : null);
            clientes = carteraCOBusiness.findCSBExtraordinario(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void bancoOnFocusOff() {
        refrescar(null);
    }

    public void refrescar(ActionEvent evt) {
        seleccion = new CarteraCODTO[] {};
        if (!StringUtils.isEmpty(banco)) {
            List<Long> fpseleccion = new ArrayList<Long>();
            for (FormaPagoCODTO fpago : formasPago) {
                if (!StringUtils.isBlank(fpago.getCodCCCCobro())) {
                    if (StringUtils.equalsIgnoreCase(banco, StringUtils.substring(StringUtils.trim(fpago.getCodCCCCobro()), 4, 8))) {
                        fpseleccion.add(fpago.getId());
                    }
                }
            }

            if (fpseleccion != null && !fpseleccion.isEmpty()) {
                List<CarteraCODTO> tmpList = new ArrayList<CarteraCODTO>();

                for (CarteraCODTO item : clientes) {
                    for (Long value : fpseleccion) {
                        if (item.getIndFormapago() != null && item.getIndFormapago().longValue() == value.longValue()) {
                            tmpList.add(item);
                            break;
                        }
                    }
                }
                seleccion = tmpList.toArray(new CarteraCODTO[] {});
                tmpList = null;
            }
        }
    }

    /**
     * @return the mostrarFicheros
     */
    public boolean isMostrarFicheros() {
        return mostrarFicheros;
    }

    /**
     * @param mostrarFicheros
     *            the mostrarFicheros to set
     */
    public void setMostrarFicheros(boolean mostrarFicheros) {
        this.mostrarFicheros = mostrarFicheros;
    }

    /**
     * @return the ficheros
     */
    public List<SelectItem> getFicheros() {
        return ficheros;
    }

    /**
     * @param ficheros
     *            the ficheros to set
     */
    public void setFicheros(List<SelectItem> ficheros) {
        this.ficheros = ficheros;
    }

    /**
     * @return the file
     */
    public GosStreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(GosStreamedContent file) {
        this.file = file;
    }

    /**
     * @return the fecha
     */
    public Date getFecha() {
        return fecha;
    }

    /**
     * @param fecha
     *            the fecha to set
     */
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    /**
     * @return the fichero
     */
    public String getFichero() {
        return fichero;
    }

    /**
     * @param fichero
     *            the fichero to set
     */
    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    /**
     * @return the simulacion
     */
    public Boolean getSimulacion() {
        return simulacion;
    }

    /**
     * @param simulacion
     *            the simulacion to set
     */
    public void setSimulacion(Boolean simulacion) {
        this.simulacion = simulacion;
    }

    /**
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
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
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the formaPagoCOBusiness
     */
    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the formasp
     */
    public List<SelectItem> getFormasp() {
        return formasp;
    }

    /**
     * @param formasp
     *            the formasp to set
     */
    public void setFormasp(List<SelectItem> formasp) {
        this.formasp = formasp;
    }

    /**
     * @return the formaPago
     */
    public Long getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(Long formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the clientes
     */
    public List<CarteraCODTO> getClientes() {
        return clientes;
    }

    /**
     * @param clientes
     *            the clientes to set
     */
    public void setClientes(List<CarteraCODTO> clientes) {
        this.clientes = clientes;
    }

    /**
     * @return the seleccion
     */
    public CarteraCODTO[] getSeleccion() {
        return seleccion;
    }

    /**
     * @param seleccion
     *            the seleccion to set
     */
    public void setSeleccion(CarteraCODTO[] seleccion) {
        this.seleccion = seleccion;
    }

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
     * @return the todosPagosPedientes
     */
    public boolean isTodosPagosPedientes() {
        return todosPagosPedientes;
    }

    /**
     * @param todosPagosPedientes
     *            the todosPagosPedientes to set
     */
    public void setTodosPagosPedientes(boolean todosPagosPedientes) {
        this.todosPagosPedientes = todosPagosPedientes;
    }

    /**
     * @return the formasPago
     */
    public List<FormaPagoCODTO> getFormasPago() {
        return formasPago;
    }

    /**
     * @param formasPago
     *            the formasPago to set
     */
    public void setFormasPago(List<FormaPagoCODTO> formasPago) {
        this.formasPago = formasPago;
    }

    /**
     * @return the banco
     */
    public String getBanco() {
        return banco;
    }

    /**
     * @param banco
     *            the banco to set
     */
    public void setBanco(String banco) {
        this.banco = banco;
    }

    public Boolean getJavaDebito() {
        return javaDebito;
    }

    public void setJavaDebito(Boolean javaDebito) {
        this.javaDebito = javaDebito;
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

}
