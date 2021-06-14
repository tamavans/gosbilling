package es.gossan.gosbilling.cajas.co.bean;

import java.text.DecimalFormat;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ControladorCajasEnum;
import es.gossan.gosbilling.cajas.co.business.IArqueosCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IOperacionesCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.ArqueosCODTO;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class CerrarCajaBean extends BasicBean {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 5396671965194519419L;

    private static Logger logger = Logger.getLogger(CerrarCajaBean.class);

    private IArqueosCOBusiness arqueosCOBusiness;
    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<ArqueosCODTO> list;
    private CabecerasCajaCODTO cabecera;
    private boolean visible = false;
    private String message = "";
    private String outcome = null;
    private boolean cuadrar = false;

    private boolean sinoperaciones = false;
    private boolean popupConfirmacionCierreVisible = false;

    /*
     * TODO Validar que todos las cantidades son enteras postivas.
     * 
     * No se puede cerrar una caja vacía.
     */

    /*
     * (non-Javadoc)
     * 
     * @see es.gossan.core.bean.BasicBean#init()
     */
    @Override
    public void init() {
        try {
            CajasUsuariosCODTO caja = processRequest();
            cabecera = null;
            // obtener la cabecera del usuario y verificar que tiene acceso a la caja.
            if (caja != null && caja.getCodCaja() != null) {
                GosUser user = JSFUtils.instance.getUser();
                if (user != null && !StringUtils.isBlank(user.getUsername())) {
                    List<CajasUsuariosCODTO> cuList = null;
                    CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
                    filtro.setCodCaja(caja.getCodCaja());
                    filtro.setTxtUsuario(user.getUsername());

                    ControladorCajasEnum.instance.bloquearCaja(caja.getCodCaja());

                    cuList = cajasUsuariosCOBusiness.find(filtro);
                    filtro = null;

                    if (cuList != null && !cuList.isEmpty()) {
                        cuList = null; // liberamos las referencias
                        cabecera = new CabecerasCajaCODTO();
                        cabecera.setCaja(new CajasCODTO());
                        cabecera.getCaja().setId(caja.getCodCaja());
                        cabecera.setActiva(true);
                        List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                        if (clist != null && !clist.isEmpty()) {
                            cabecera = clist.get(0);
                            clist = null;

                            list = arqueosCOBusiness.obtenerMonedasArqueo();
                            cabecera.setArqueos(list);
                            if (list != null && !list.isEmpty()) {
                                cuadrar = list.size() % 2 == 1;
                            }
                        }
                    }
                }
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAJA_MODO_CIERRE);
            if (param != null && !StringUtils.isBlank(param.getValor()) && param.getValor().trim().equals("1")) {
                sinoperaciones = false;
            } else {
                sinoperaciones = cabecera != null && !cajasCOBusiness.operacionesEnCurso(cabecera.getCaja());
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

    public void popupConfirmacionCierreContinuar(ActionEvent evt) {
        outcome = StaticRed.MIS_CAJAS + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void realizarArqueo(ActionEvent evt) {
        DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);

        if (validar()) {
            try {
                arqueo();
                // La caja cuadra!!
                if ((cabecera.getImpSobrante() == null || cabecera.getImpSobrante().doubleValue() == 0)
                        && (cabecera.getImpFaltante() == null || cabecera.getImpFaltante().doubleValue() == 0)) {
                    cabecerasCajaCOBusiness.cerrarCaja(cabecera);
                    popupConfirmacionCierreVisible = true;
                } else {
                    if (cabecera.getImpSobrante() != null && cabecera.getImpSobrante().doubleValue() > 0) {
                        visible = true;
                        cabecera.setDescription("");
                        message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_AVISO_SOBRANTE,
                                df.format(cabecera.getImpSobrante()));
                    } else {
                        visible = true;
                        cabecera.setDescription("");
                        message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_AVISO_FALTANTE,
                                df.format(cabecera.getImpFaltante()));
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
    }

    public String finalizarSobranteFaltante() {
        try {
            DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
            cabecerasCajaCOBusiness.cerrarCaja(cabecera);
            if (cabecera.getImpSobrante() != null && cabecera.getImpSobrante().doubleValue() > 0) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_INFO_SOBRANTE, df.format(cabecera.getImpSobrante()))));
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_INFO_FALTANTE, df.format(cabecera.getImpFaltante()))));
            }
            ControladorCajasEnum.instance.liberarCaja(this.cabecera.getCaja().getId());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            return null;
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            return null;
        }
        return StaticRed.MIS_CAJAS + StaticRed.JSF_STATIC_REDIRECT;
    }

    private boolean validar() {

        if (list != null && !list.isEmpty()) {

            // validamos que ningún número sea negativo.
            for (ArqueosCODTO item : list) {
                if (item.getNumCantidad() != null && item.getNumCantidad().intValue() < 0) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_VALIDAR_NUM_NEGATIVO, item.getMoneda().getName())));
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * arqueo
     * 
     * @throws BusinessException
     */
    private void arqueo() throws BusinessException, RuleException {
        OperacionesCajaCODTO operaciones = null;
        double totalCaja = 0;
        double totalArqueo = 0;

        operaciones = new OperacionesCajaCODTO();
        operaciones.setCabecera(cabecera);
        Double d = operacionesCajaCOBusiness.calcularTotalEnCaja(operaciones);
        try {
            totalCaja = (double) Math.round(d * 100) / 100;
        } catch (Exception ex) {
            totalCaja = d;
        }
        d = null;

        // si la caja esta vacía no será necesario introducir valores para cerrarla.
        if (totalCaja > 0d) {
            boolean encontrado = false;
            for (ArqueosCODTO item : list) {
                if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CERRAR_CAJA_VALIDAR_CAJA_VACIA));
            }
        }

        if (list != null && !list.isEmpty()) {
            for (ArqueosCODTO item : list) {
                if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                    totalArqueo += item.getNumCantidad().intValue() * item.getMoneda().getImpMoneda().doubleValue();
                }
            }
        }

        cabecera.setImpTotal(totalArqueo);

        if (totalCaja > totalArqueo) {
            // se produce un faltante si el arqueo es inferior a la cantidad de la caja
            cabecera.setImpFaltante(Math.abs(totalCaja - totalArqueo));
            cabecera.setImpSobrante(null);
        } else {
            if (totalCaja == totalArqueo) {
                // la caja cuadra !!!
                cabecera.setImpFaltante(null);
                cabecera.setImpSobrante(null);
            } else {
                // se produce un sobrante si el arqueo es inferior a la cantidad de la caja
                cabecera.setImpSobrante(Math.abs(totalCaja - totalArqueo));
                cabecera.setImpFaltante(null);
            }
        }
    }

    public String redireccion() {
        return outcome;
    }

    public String volver() {
        ControladorCajasEnum.instance.liberarCaja(this.cabecera.getCaja().getId());
        return StaticRed.MIS_CAJAS + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void cerrar() {
        visible = false;
        ControladorCajasEnum.instance.liberarCaja(this.cabecera.getCaja().getId());
    }

    /**
     * @return the arqueosCOBusiness
     */
    public IArqueosCOBusiness getArqueosCOBusiness() {
        return arqueosCOBusiness;
    }

    /**
     * @param arqueosCOBusiness
     *            the arqueosCOBusiness to set
     */
    public void setArqueosCOBusiness(IArqueosCOBusiness arqueosCOBusiness) {
        this.arqueosCOBusiness = arqueosCOBusiness;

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
     * @return the list
     */
    public List<ArqueosCODTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ArqueosCODTO> list) {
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
     * @return the cuadrar
     */
    public boolean isCuadrar() {
        return cuadrar;
    }

    /**
     * @param cuadrar
     *            the cuadrar to set
     */
    public void setCuadrar(boolean cuadrar) {
        this.cuadrar = cuadrar;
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

    public boolean isPopupConfirmacionCierreVisible() {
        return popupConfirmacionCierreVisible;
    }

    public void setPopupConfirmacionCierreVisible(boolean popupConfirmacionCierreVisible) {
        this.popupConfirmacionCierreVisible = popupConfirmacionCierreVisible;
    }

}
