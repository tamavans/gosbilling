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
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class GenerarCSBBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private static final Logger logger = Logger.getLogger(GenerarCSBBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private Date fecha;
    private String fichero;
    private Boolean simulacion;
    private Boolean javaDebito;

    private CallBackAction cbAction;

    // flags
    private boolean visible;
    private boolean mostrarFicheros;

    private List<SelectItem> ficheros;
    private String directorio;
    private GosStreamedContent file;
    private List<SelectItem> formasp;
    private Long formaPago;
    private Long formaPagoDestino;
    private String correoNotificacion;
    private Long paymill = null;

    @Override
    public void init() {
        visible = false;
        mostrarFicheros = false;
        javaDebito = Boolean.TRUE;
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (param != null && !StringUtils.isBlank(param.getValor()) && (new File(param.getValor()).isDirectory())) {
                directorio = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_PAYMILL_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    paymill = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

            FormaPagoCODTO fpago = new FormaPagoCODTO();
            fpago.setFiltroN19(Boolean.TRUE);
            formasp = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(fpago));
            if (formasp != null && paymill != null) {
                formasp.add(new SelectItem(paymill, "PAYMILL"));
            }

        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    public void abrir() {
        visible = true;
        fecha = null;
        fichero = null;
        simulacion = Boolean.TRUE;
        ficheros = null;
        mostrarFicheros = false;
        formaPago = null;
    }

    // muestra el popup y registra el listener para llamarlo cuando finalice la acción.
    public void abrir(CallBackAction cba) {
        cbAction = cba;
        abrir();
    }

    public void cerrar() {
        visible = false;
        ficheros = null;
    }

    public void lanzarAccion(ActionEvent evt) {
        if (fecha == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_VALIDAR_FECHA_CARGO)));
        } else {
            if (StringUtils.isBlank(fichero)) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_N19_VALIDAR_FICHERO)));
            } else {
                if (cbAction != null) {
                    cbAction.action();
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
     * @return the formaPago
     */
    public final Long getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public final void setFormaPago(Long formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the formaPagoCOBusiness
     */
    public final IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the formasp
     */
    public final List<SelectItem> getFormasp() {
        return formasp;
    }

    /**
     * @param formasp
     *            the formasp to set
     */
    public final void setFormasp(List<SelectItem> formasp) {
        this.formasp = formasp;
    }

    /**
     * @return the formaPagoDestino
     */
    public final Long getFormaPagoDestino() {
        return formaPagoDestino;
    }

    /**
     * @param formaPagoDestino
     *            the formaPagoDestino to set
     */
    public final void setFormaPagoDestino(Long formaPagoDestino) {
        this.formaPagoDestino = formaPagoDestino;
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

    public Long getPaymill() {
        return paymill;
    }

    public void setCorreoNotificacion(String correoNotificacion) {
        this.correoNotificacion = correoNotificacion;
    }

    public void setPaymill(Long paymill) {
        this.paymill = paymill;
    }

}
