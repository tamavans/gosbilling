package es.gossan.gosbilling.cajas.co.bean;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

/**
 * Gestiona las cajas del usuario logado en el sistema
 * 
 * @author jmsanchezmartagon
 * 
 */
public class MisCajasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1200663180911932866L;

    private static Logger logger = Logger.getLogger(MisCajasBean.class);

    private ICajasCOBusiness cajasCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;

    private List<CajasCODTO> list;
    private CajasCODTO selected;
    private String outcome;
    private boolean sinoperaciones = false;
    private IParamGSBusiness paramGSBusiness;
    private boolean modoDia = false;
    private String message;
    private String urlInforme = null;
    private String informeId = null;

    @Override
    public void init() {
        GosUserDTO gosUser = JSFUtils.instance.getUser();
        CajasCODTO filtro = new CajasCODTO();
        selected = null;
        message = null;

        try {
            filtro.setTxtUsuario(gosUser.getUsername());
            list = cajasCOBusiness.find(filtro);

            if (list != null && !list.isEmpty()) {
                CajasCODTO caja = list.get(0);
                CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                List<CabecerasCajaCODTO> clist = null;
                cabecera.setCaja(caja);
                cabecera.setActiva(true);
                clist = cabecerasCajaCOBusiness.find(cabecera);
                if (clist != null && !clist.isEmpty()) {
                    cabecera = clist.get(0);
                    float dias = diasEntreFechas(cabecera.getFecApertura(), new Date());
                    if (dias > 1) {
                        message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIS_CAJAS_AVIS_CIERRE_CAJA, caja.getName(),
                                String.valueOf((int) dias));
                    }
                }
            }
            modoDia = false;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAJA_MODO_CIERRE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                if (param.getValor().trim().equals("1")) {
                    modoDia = true;
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAJA_INFORME);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                informeId = param.getValor();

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

    private float diasEntreFechas(Date fechaInicial, Date fechaFinal) {
        float fechaInicialMs = fechaInicial.getTime();
        float fechaFinalMs = fechaFinal.getTime();
        float diferencia = fechaFinalMs - fechaInicialMs;
        return diferencia / (1000 * 60 * 60 * 24);
    }

    public void onSelectedRow(SelectEvent<CajasCODTO> evt) {
        try {
            if (!modoDia) {
                sinoperaciones = !cajasCOBusiness.operacionesEnCurso(selected);
            } else {
                sinoperaciones = false;
            }
            updateURLInforme();
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void updateURLInforme() {
        urlInforme = null;
        if (selected != null && !StringUtils.isBlank(informeId)) {
            String dia = new SimpleDateFormat(Constantes.DateFormat.SHORT).format(new Date());
            StringBuilder sbuild = new StringBuilder();
            sbuild.append(StaticRed.INFORMES_DESCARGA).append(StaticRed.HTTP_STATIC_REDIRECT);
            sbuild.append("name=Informe_Caja_").append(selected.getId()).append("&informe=").append(informeId);
            sbuild.append("&COD_CAJA=").append(String.valueOf(selected.getId()));
            sbuild.append("&Fecha%20apertura=").append(dia);
            sbuild.append("&Fecha%20cierre=").append(dia);
            urlInforme = sbuild.toString();
        }
    }

    public void offSelectedRow(UnselectEvent evt) {
        sinoperaciones = false;
    }

    public void cerrarCaja(ActionEvent evt) {
        if (selected != null) {
            // validar que la caja tiene operaciones, en otro caso no se puede cerrar.
            outcome = StaticRed.CERRAR_CAJA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.CAJA.name().toLowerCase() + "=" + selected.getId();
        }
    }

    public void listarOperaciones(ActionEvent evt) {
        if (selected != null) {
            outcome = StaticRed.LISTAR_OPERACIONES + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.CAJA.name().toLowerCase() + "="
                    + String.valueOf(selected.getId());
        }
    }

    public String action() {
        if (StringUtils.isBlank(outcome)) {
            return null;
        } else {
            return outcome;
        }
    }

    /**
     * @return the cajasCOBusiness
     */
    public ICajasCOBusiness getCajasCOBusiness() {
        return cajasCOBusiness;
    }

    /**
     * @param cajasCOBusiness
     *            the cajasCOBusiness to set
     */
    public void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    /**
     * @return the list
     */
    public List<CajasCODTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<CajasCODTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public CajasCODTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(CajasCODTO selected) {
        this.selected = selected;
    }

    /**
     * @return the outcome
     */
    public String getOutcome() {
        return outcome;
    }

    /**
     * @param outcome
     *            the outcome to set
     */
    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    /**
     * @return the sinoperaciones
     */
    public boolean isSinoperaciones() {
        return sinoperaciones;
    }

    /**
     * @param sinoperaciones
     *            the sinoperaciones to set
     */
    public void setSinoperaciones(boolean sinoperaciones) {
        this.sinoperaciones = sinoperaciones;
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
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    public String getUrlInforme() {
        return urlInforme;
    }

    public void setUrlInforme(String urlInforme) {
        this.urlInforme = urlInforme;
    }

}
