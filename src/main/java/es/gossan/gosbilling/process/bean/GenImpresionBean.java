package es.gossan.gosbilling.process.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.PeriodosConverter;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.ge.business.ITipoImpresionGEBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.process.dto.PIConfigDTO;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class GenImpresionBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private Logger logger = Logger.getLogger(GenImpresionBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private ITipoImpresionGEBusiness tipoImpresionGEBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    // valores formulario
    private List<SelectItem> periodos;
    private List<SelectItem> tipoImpresion;
    private List<SelectItem> formasPago;

    private Long codPeriodo;
    private Long codImpresion;
    private Long codFormaPago;
    private String fichero;
    private String email;
    private List<FieldItemDTO> list;
    private List<SelectItem> items;
    private String urlFile;
    private boolean envioPorFormaPago = false; // variable que usaremos de forma temporal para que progresivamente se vayan acutalizando los xml de
                                               // configuración.

    private PIConfigDTO pic;

    private CallBackAction cbAction;

    // flags
    private boolean visible;

    @Override
    public void init() {
        List<PeriodosBIDTO> elist = null;

        visible = false;

        try {

            periodos = new ArrayList<SelectItem>();
            // elist = periodosBIBusiness.findAll(null);
            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setIndMostrar(1);
            filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
            elist = periodosBIBusiness.find(filtro);

            if (elist != null && !elist.isEmpty()) {
                PeriodosConverter format = new PeriodosConverter();
                for (PeriodosBIDTO item : elist) {
                    periodos.add(new SelectItem(item.getId(), format.formatoPeriodo(item)));
                }
            }
            tipoImpresion = UtilsEnum.instance.parser2SelectItem(tipoImpresionGEBusiness.findAll(null));

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_ENVIO_MAIL_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                formasPago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
                envioPorFormaPago = true;
            }
            param = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrir(String urlFile) {
        visible = true;
        codPeriodo = null;
        codImpresion = null;
        fichero = null;
        email = null;
        this.urlFile = urlFile;
        try {
            pic = ProcesoImpresionConfig.parser.obtenerDatos(this.urlFile);
            list = pic.getParams();
        } catch (Exception e) {
            logger.error(e.getMessage(), new BusinessException(e.getMessage(), e));
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    // muestra el popup y registra el listener para llamarlo cuando finalice la acción.
    public void abrir(CallBackAction cba, String urlFile) {
        cbAction = cba;
        abrir(urlFile);
    }

    public void cerrar() {
        visible = false;
    }

    public void lanzarAccion(ActionEvent evt) {
        if (this.codPeriodo != null) {
            if (this.codImpresion != null) {
                boolean valid = true;
                if (list != null && !list.isEmpty()) {
                    for (FieldItemDTO item : list) {
                        if (!item.validar()) { // Recorremos todas las validaciones pero sólo asignamos a valid en caso de que fallen.
                            valid = false;
                        }
                    }
                }
                if (valid) {
                    cbAction.action();
                }

            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_IMPRESION)));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_PERIODOS)));
        }
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    /**
     * @return the tipoImpresionGEBusiness
     */
    public ITipoImpresionGEBusiness getTipoImpresionGEBusiness() {
        return tipoImpresionGEBusiness;
    }

    /**
     * @param tipoImpresionGEBusiness
     *            the tipoImpresionGEBusiness to set
     */
    public void setTipoImpresionGEBusiness(ITipoImpresionGEBusiness tipoImpresionGEBusiness) {
        this.tipoImpresionGEBusiness = tipoImpresionGEBusiness;
    }

    /**
     * @return the periodos
     */
    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    /**
     * @return the tipoImpresion
     */
    public List<SelectItem> getTipoImpresion() {
        return tipoImpresion;
    }

    /**
     * @param tipoImpresion
     *            the tipoImpresion to set
     */
    public void setTipoImpresion(List<SelectItem> tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    /**
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the codImpresion
     */
    public Long getCodImpresion() {
        return codImpresion;
    }

    /**
     * @param codImpresion
     *            the codImpresion to set
     */
    public void setCodImpresion(Long codImpresion) {
        this.codImpresion = codImpresion;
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
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return the list
     */
    public List<FieldItemDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<FieldItemDTO> list) {
        this.list = list;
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
     * @return the items
     */
    public List<SelectItem> getItems() {
        return items;
    }

    /**
     * @param items
     *            the items to set
     */
    public void setItems(List<SelectItem> items) {
        this.items = items;
    }

    /**
     * @return the urlFile
     */
    public String getUrlFile() {
        return urlFile;
    }

    /**
     * @param urlFile
     *            the urlFile to set
     */
    public void setUrlFile(String urlFile) {
        this.urlFile = urlFile;
    }

    /**
     * @return the pic
     */
    public PIConfigDTO getPic() {
        return pic;
    }

    /**
     * @param pic
     *            the pic to set
     */
    public void setPic(PIConfigDTO pic) {
        this.pic = pic;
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
     * @return the envioPorFormaPago
     */
    public final boolean isEnvioPorFormaPago() {
        return envioPorFormaPago;
    }

    /**
     * @param envioPorFormaPago
     *            the envioPorFormaPago to set
     */
    public final void setEnvioPorFormaPago(boolean envioPorFormaPago) {
        this.envioPorFormaPago = envioPorFormaPago;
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
     * @return the formasPago
     */
    public final List<SelectItem> getFormasPago() {
        return formasPago;
    }

    /**
     * @param formasPago
     *            the formasPago to set
     */
    public final void setFormasPago(List<SelectItem> formasPago) {
        this.formasPago = formasPago;
    }

    /**
     * @return the codFormaPago
     */
    public final Long getCodFormaPago() {
        return codFormaPago;
    }

    /**
     * @param codFormaPago
     *            the codFormaPago to set
     */
    public final void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

}
