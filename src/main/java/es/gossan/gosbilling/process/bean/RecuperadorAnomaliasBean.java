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
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.llamadas.ra.business.IAnomaliaRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.ICarrierRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.AnomaliaRADTO;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class RecuperadorAnomaliasBean extends BasicBean {

    private static final long LIMITE_TASADOR = 4900;
    private static final int RETASAR_LLAMADAS = 50;
    private static final long COD_ANOMALIA_TASAR = 500;
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4638660563347991661L;
    private static final Logger logger = Logger.getLogger(RecuperadorAnomaliasBean.class);

    // NEgocio
    private ICarrierRABusiness carrierRABusiness;
    private IAnomaliaRABusiness anomaliaRABusiness;
    private ISSHBusiness sshBusiness;

    // Atributos
    private List<SelectItem> carriers = null;
    private List<SelectItem> anomalias = null;
    private Long selectedCarrier;
    private Long selectedAnomalia;
    private String codCliente;

    // Flags
    private boolean visible;

    @Override
    public void init() {
        try {
            visible = false;
            carriers = UtilsEnum.instance.parser2SelectItem(carrierRABusiness.findAll(null));
            anomalias = new ArrayList<SelectItem>();
            anomalias.add(new SelectItem(99, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_COMBO_SIN_PLAN)));
            anomalias.add(new SelectItem(98, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_COMBO_NO_EXISTE)));
            anomalias.add(new SelectItem(RETASAR_LLAMADAS,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_COMBO_RETRASAR)));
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
        selectedCarrier = null;
        selectedAnomalia = null;
        codCliente = null;
        visible = true;

    }

    public void cerrar() {
        visible = false;
    }

    public void lanzarAccion(ActionEvent evt) {
        if (this.selectedAnomalia == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_VAL_ANOMALIA)));
        } else {
            if (this.selectedCarrier == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_VAL_CARRIER)));
            } else {
                boolean error = false;
                if (selectedAnomalia == RETASAR_LLAMADAS) {
                    if (!StringUtils.isBlank(codCliente)) {
                        try {
                            AnomaliaRADTO filtro = new AnomaliaRADTO();
                            filtro.setCodCliente(Long.parseLong(codCliente));
                            filtro.setCodCarrier(selectedCarrier);
                            this.anomaliaRABusiness.prepararRetasa(filtro);
                        } catch (BusinessException be) {
                            error = true;
                            logger.error(be.getMessage(), be);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getError(be.getMessage())));
                        } catch (Exception ex) {
                            error = true;
                            logger.error(ex.getMessage(), ex);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_REC_ANOMALIA_VAL_CLIENTE)));
                        }
                    }
                }
                if (!error) {
                    tasarLlamadas();
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                }
            }
        }
    }

    public void tasarLlamadas() {
        try {

            Long totalAnomalia = anomaliaRABusiness.consultaTotalAnomalias(new AnomaliaRADTO(selectedAnomalia, selectedCarrier));
            if (totalAnomalia != null && totalAnomalia > 0) {
                while (totalAnomalia > 0) {
                    anomaliaRABusiness
                            .prepararRetasaPorBloques(new AnomaliaRADTO(selectedAnomalia, COD_ANOMALIA_TASAR, selectedCarrier, LIMITE_TASADOR));
                    sshBusiness.ejecutarComando(FinalParamGSEnum.RA_STARTCLIENTERECU, " anomalia " + String.valueOf(selectedCarrier),
                            String.valueOf(COD_ANOMALIA_TASAR));
                    totalAnomalia -= LIMITE_TASADOR;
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

    /**
     * @return the carrierRABusiness
     */
    public ICarrierRABusiness getCarrierRABusiness() {
        return carrierRABusiness;
    }

    /**
     * @param carrierRABusiness
     *            the carrierRABusiness to set
     */
    public void setCarrierRABusiness(ICarrierRABusiness carrierRABusiness) {
        this.carrierRABusiness = carrierRABusiness;
    }

    /**
     * @return the carriers
     */
    public List<SelectItem> getCarriers() {
        return carriers;
    }

    /**
     * @param carriers
     *            the carriers to set
     */
    public void setCarriers(List<SelectItem> carriers) {
        this.carriers = carriers;
    }

    /**
     * @return the anomalias
     */
    public List<SelectItem> getAnomalias() {
        return anomalias;
    }

    /**
     * @param anomalias
     *            the anomalias to set
     */
    public void setAnomalias(List<SelectItem> anomalias) {
        this.anomalias = anomalias;
    }

    /**
     * @return the selectedCarrier
     */
    public Long getSelectedCarrier() {
        return selectedCarrier;
    }

    /**
     * @param selectedCarrier
     *            the selectedCarrier to set
     */
    public void setSelectedCarrier(Long selectedCarrier) {
        this.selectedCarrier = selectedCarrier;
    }

    /**
     * @return the selectedAnomalia
     */
    public Long getSelectedAnomalia() {
        return selectedAnomalia;
    }

    /**
     * @param selectedAnomalia
     *            the selectedAnomalia to set
     */
    public void setSelectedAnomalia(Long selectedAnomalia) {
        this.selectedAnomalia = selectedAnomalia;
    }

    /**
     * @return the codCliente
     */
    public String getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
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
     * @return the anomaliaRABusiness
     */
    public IAnomaliaRABusiness getAnomaliaRABusiness() {
        return anomaliaRABusiness;
    }

    /**
     * @param anomaliaRABusiness
     *            the anomaliaRABusiness to set
     */
    public void setAnomaliaRABusiness(IAnomaliaRABusiness anomaliaRABusiness) {
        this.anomaliaRABusiness = anomaliaRABusiness;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

}
