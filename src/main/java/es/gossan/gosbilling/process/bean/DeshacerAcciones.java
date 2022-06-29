package es.gossan.gosbilling.process.bean;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.PeriodosConverter;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.IRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.RemesaCODTO;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.bean.AccionesSistemaProcesos.COBROS;

public class DeshacerAcciones extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4693112694535952269L;

    private static Logger logger = Logger.getLogger(DeshacerAcciones.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private IRemesaCOBusiness remesaCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    private AccionesSistemaProcesos.FACTURACION facturacion;
    private AccionesSistemaProcesos.COBROS cobro;
    private boolean visible = false;
    private String title;
    private String comboTitle;

    private Long valorCombo; // id periodo/remesa
    private List<SelectItem> datosCombo;

    private Long formaPago;
    private List<SelectItem> formasDePago;

    private Long numfactinterno;

    private String email;

    @Override
    public void init() {
    }

    public void abrirPopup(AccionesSistemaProcesos.FACTURACION facturacion, AccionesSistemaProcesos.COBROS cobro) {
        visible = true;
        this.facturacion = facturacion;
        this.cobro = cobro;
        datosCombo = new ArrayList<SelectItem>();
        formasDePago = new ArrayList<SelectItem>();

        try {
            if (facturacion != null) {
                title = UtilsMessagesEnum.instance.getMessage(facturacion.getKeyMessage());
                comboTitle = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DESHACER_ACCIONES_PERIODOS);
                List<PeriodosBIDTO> elist = periodosBIBusiness.find(new PeriodosBIDTO().setbFacturadoObject(true));
                if (elist != null && !elist.isEmpty()) {
                    PeriodosConverter formato = new PeriodosConverter();
                    for (PeriodosBIDTO p : elist) {
                        datosCombo.add(new SelectItem(p.getId(), formato.formatoPeriodo(p)));
                    }
                }
                formasDePago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
                formaPago = null;
            } else {
                if (COBROS.DESHACER_PASO_A_COBROS.equals(cobro)) {
                    title = UtilsMessagesEnum.instance.getMessage(cobro.getKeyMessage());
                    comboTitle = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DESHACER_ACCIONES_PERIODOS);
                    List<PeriodosBIDTO> elist = periodosBIBusiness.find(new PeriodosBIDTO().setbFacturadoObject(true));
                    if (elist != null && !elist.isEmpty()) {
                        PeriodosConverter formato = new PeriodosConverter();
                        for (PeriodosBIDTO p : elist) {
                            datosCombo.add(new SelectItem(p.getId(), formato.formatoPeriodo(p)));
                        }
                    }
                    formasDePago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
                    formaPago = null;
                } else {
                    title = UtilsMessagesEnum.instance.getMessage(cobro.getKeyMessage());
                    comboTitle = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DESHACER_ACCIONES_REMESAS);
                    List<RemesaCODTO> list = remesaCOBusiness.find(new RemesaCODTO().setIndPaContableObject(0));
                    if (list != null && !list.isEmpty()) {
                        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                        for (RemesaCODTO r : list) {
                            datosCombo.add(new SelectItem(r.getId(), String.valueOf(r.getId()) + " - " + sdf.format(r.getFecRemesa())));
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cerrar() {
        visible = false;
    }

    public void deshacer() {
        boolean ok = false;

        try {
            String accion = "";
            if (facturacion != null) {
                switch (facturacion) {
                    case DESHACER_FACTURACION:
                        FacturaBIDTO f = new FacturaBIDTO();
                        if (numfactinterno != null) {
                            f.setId(numfactinterno);
                        } else {
                            f.setCodPeriodo(valorCombo);
                            if (formaPago != null) {
                                f.setIndFormapago(formaPago);
                            }
                        }
                        Long count = facturaBIBusiness.facturasEnCobroPorPeriodo(f);
                        if (count == null || count.longValue() <= 0) {
                            accion = "desFacturacion";
                            ok = true;
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DES_FACTURACION_PASO_COBROS)));
                        }
                        break;
                    default:
                }
            } else {
                switch (cobro) {
                    case DESHACER_REMESA:
                        accion = "desRemesa";
                        ok = true;
                        break;
                    case DESHACER_PASO_A_COBROS:
                        FacturaBIDTO f = new FacturaBIDTO();
                        if (numfactinterno != null) {
                            f.setId(numfactinterno);
                        } else {
                            f.setCodPeriodo(valorCombo);
                            if (formaPago != null) {
                                f.setIndFormapago(formaPago);
                            }
                        }
                        Long total = facturaBIBusiness.facturasEnRemesas(f);
                        if (total == null || total.longValue() <= 0) {
                            total = facturaBIBusiness.facturasCanceladas(f);
                            if (total == null || total.longValue() <= 0) {
                                accion = "desCobros";
                                ok = true;
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DES_PASO_COBROS_REMESA)));
                            }

                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DES_PASO_COBROS_CANCELADA)));
                        }
                        break;
                    default:
                }
            }
            if (ok) {
                solicitarAccionGosResources(accion);
                visible = false;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void solicitarAccionGosResources(String accion) {

        String urlstring = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
        HttpResponse response = null;
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlstring = param.getValor();
            }
        } catch (BusinessException e1) {
            logger.error("Parametro error Servicios Externos", e1);
            urlstring = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
        }

        // indicamos la operacion a realizar
        urlstring += "&" + accion + "=" + String.valueOf(valorCombo) + "&tEmail=" + email + "&user=" + JSFUtils.instance.getUser().getUsername();
        if (formaPago != null) {
            urlstring += "&fpago=" + String.valueOf(formaPago);
        }
        if (numfactinterno != null) {
            urlstring += "&nfact=" + String.valueOf(numfactinterno);
        }

        // Create a method instance.

        try {
            HttpPost method = new HttpPost(urlstring);
            HttpContext context = new BasicHttpContext();
            HttpClient client = null;

            if (StringUtils.startsWithIgnoreCase(urlstring.trim(), "https")) {
                client = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                client = new DefaultHttpClient();
            }

            response = client.execute(method, context);
            switch (response.getStatusLine().getStatusCode()) {
                case HttpServletResponse.SC_OK:
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DESHACER_OPERACION_LANZADA)));
                    break;
                case HttpServletResponse.SC_CONFLICT:
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROC_DESHACER_OPERACION_EN_EJECUCION)));
                    break;
                default:
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }

        } catch (ClientProtocolException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

        } catch (IOException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    /**
     * @return the periodosBIBusiness
     */
    public final IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public final void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    /**
     * @return the remesaCOBusiness
     */
    public final IRemesaCOBusiness getRemesaCOBusiness() {
        return remesaCOBusiness;
    }

    /**
     * @param remesaCOBusiness
     *            the remesaCOBusiness to set
     */
    public final void setRemesaCOBusiness(IRemesaCOBusiness remesaCOBusiness) {
        this.remesaCOBusiness = remesaCOBusiness;
    }

    /**
     * @return the visible
     */
    public final boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public final void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the title
     */
    public final String getTitle() {
        return title;
    }

    /**
     * @param title
     *            the title to set
     */
    public final void setTitle(String title) {
        this.title = title;
    }

    /**
     * @return the comboTitle
     */
    public final String getComboTitle() {
        return comboTitle;
    }

    /**
     * @param comboTitle
     *            the comboTitle to set
     */
    public final void setComboTitle(String comboTitle) {
        this.comboTitle = comboTitle;
    }

    /**
     * @return the datosCombo
     */
    public final List<SelectItem> getDatosCombo() {
        return datosCombo;
    }

    /**
     * @param datosCombo
     *            the datosCombo to set
     */
    public final void setDatosCombo(List<SelectItem> datosCombo) {
        this.datosCombo = datosCombo;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the facturaBIBusiness
     */
    public final IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    /**
     * @param facturaBIBusiness
     *            the facturaBIBusiness to set
     */
    public final void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    /**
     * @return the facturacion
     */
    public final AccionesSistemaProcesos.FACTURACION getFacturacion() {
        return facturacion;
    }

    /**
     * @param facturacion
     *            the facturacion to set
     */
    public final void setFacturacion(AccionesSistemaProcesos.FACTURACION facturacion) {
        this.facturacion = facturacion;
    }

    /**
     * @return the cobro
     */
    public final AccionesSistemaProcesos.COBROS getCobro() {
        return cobro;
    }

    /**
     * @param cobro
     *            the cobro to set
     */
    public final void setCobro(AccionesSistemaProcesos.COBROS cobro) {
        this.cobro = cobro;
    }

    /**
     * @return the valorCombo
     */
    public final Long getValorCombo() {
        return valorCombo;
    }

    /**
     * @param valorCombo
     *            the valorCombo to set
     */
    public final void setValorCombo(Long valorCombo) {
        this.valorCombo = valorCombo;
    }

    /**
     * @return the email
     */
    public final String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public final void setEmail(String email) {
        this.email = email;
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
     * @return the formasDePago
     */
    public final List<SelectItem> getFormasDePago() {
        return formasDePago;
    }

    /**
     * @param formasDePago
     *            the formasDePago to set
     */
    public final void setFormasDePago(List<SelectItem> formasDePago) {
        this.formasDePago = formasDePago;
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
     * @return the numfactinterno
     */
    public final Long getNumfactinterno() {
        return numfactinterno;
    }

    /**
     * @param numfactinterno
     *            the numfactinterno to set
     */
    public final void setNumfactinterno(Long numfactinterno) {
        this.numfactinterno = numfactinterno;
    }

}
