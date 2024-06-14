package es.gossan.gosbilling.process.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.business.GenRecepcionCSBBusiness;
import es.gossan.gosbilling.process.business.GetRecepcionCSBLogDTO;
import es.gossan.gosbilling.process.business.IGenRecepcionCSBBusiness;
import es.gossan.gosbilling.process.business.ParamsRecepcionCSBDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class RecepcionCSBBean extends BasicBean {

    private static final long serialVersionUID = 6653484679099974913L;
    private static final Logger logger = Logger.getLogger(RecepcionCSBBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IGenRecepcionCSBBusiness genRecepcionCSBBusiness;

    private boolean activeShippingProcess = false;
    private boolean stopShipping;
    private boolean enabledSubmit;

    private List<SelectItem> tiposFichero = new ArrayList<>();
    private Integer tipo = TipoFicheroDevolucion.SEPA_XML.ordinal();
    private Date fecha = new Date();

    private Boolean validarCodigoRemesa = Boolean.TRUE;
    private Boolean validarReferenciaSEPA = Boolean.TRUE;
    private String mailUsuario;
    private List<UploadedFile> uploadedFiles = new ArrayList<>();

    private String url = "";

    @Override
    public void init() {
        try {
            setParamGSBusiness();
            activeShippingProcess = genRecepcionCSBBusiness.isSending() || !genRecepcionCSBBusiness.getListRecepcionCSBLog().isEmpty();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void setParamGSBusiness() throws BusinessException {
        ParamGSDTO param = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GETDEBITO);
        url = param.getValor() + System.getProperty("file.separator");

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_SEPA_N19);

        if (param != null && !StringUtils.isBlank(param.getValor())) {
            tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_XML.ordinal(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA)));
            tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_TXT.ordinal(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA_TEXTO)));
            tiposFichero.add(new SelectItem(TipoFicheroDevolucion.N19.ordinal(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_N19)));
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            UploadedFile file = event.getFile();

            if (file == null || StringUtils.isBlank(file.getFileName())) {
                logger.error(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
                return;
            }

            uploadedFiles.add(new GossanUploadedFile(file));

            if (!uploadedFiles.isEmpty()) {
                enabledSubmit = true;
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void deleteFile(ActionEvent event) {
        try {
            UploadedFile file = (GossanUploadedFile) event.getComponent().getAttributes().get("ele");

            if (file != null) {
                uploadedFiles.remove(file);
                file.delete();
            }

            if (uploadedFiles.isEmpty()) {
                enabledSubmit = false;
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void stopShipping() {
        genRecepcionCSBBusiness.stopShipping();
        stopShipping = true;
    }

    public void restoreShipping() {
        activeShippingProcess = false;
        genRecepcionCSBBusiness.getListRecepcionCSBLog().clear();
    }

    public void send() {
        try {
            ParamsRecepcionCSBDTO params = new ParamsRecepcionCSBDTO();
            params.setValidarCodigoRemesa(validarCodigoRemesa);
            params.setValidarReferenciaSEPA(validarReferenciaSEPA);
            params.setMailUsuario(mailUsuario);
            params.setUrl(url);
            params.setFecha(fecha);
            params.setTipo(tipo);

            genRecepcionCSBBusiness.send(uploadedFiles, params);
            enabledSubmit = false;
            activeShippingProcess = true;
            stopShipping = false;
            uploadedFiles = new ArrayList<>();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String getMailUsuario() {
        return mailUsuario;
    }

    public void setMailUsuario(String mailUsuario) {
        this.mailUsuario = mailUsuario;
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
     * @return the files
     */

    public List<UploadedFile> getUploadedFiles() {
        return uploadedFiles;
    }

    /**
     * @param files
     *            the file to set
     */
    public void setUploadedFiles(List<UploadedFile> uploadedFiles) {
        this.uploadedFiles = uploadedFiles;
    }

    public boolean isEnabledSubmit() {
        return enabledSubmit;
    }

    public void setEnabledSubmit(boolean enabledSubmit) {
        this.enabledSubmit = enabledSubmit;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public List<SelectItem> getTiposFichero() {
        return tiposFichero;
    }

    public void setTiposFichero(List<SelectItem> tiposFichero) {
        this.tiposFichero = tiposFichero;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public Boolean getValidarCodigoRemesa() {
        return validarCodigoRemesa;
    }

    public void setValidarCodigoRemesa(Boolean validarCodigoRemesa) {
        this.validarCodigoRemesa = validarCodigoRemesa;
    }

    public Boolean getValidarReferenciaSEPA() {
        return validarReferenciaSEPA;
    }

    public void setValidarReferenciaSEPA(Boolean validarReferenciaSEPA) {
        this.validarReferenciaSEPA = validarReferenciaSEPA;
    }

    public boolean isSending() {
        return genRecepcionCSBBusiness.isSending();
    }

    public List<GetRecepcionCSBLogDTO> getListRecepcionCSBLog() {
        return genRecepcionCSBBusiness.getListRecepcionCSBLog();
    }

    public boolean isActiveShippingProcess() {
        return activeShippingProcess;
    }

    public void setActiveShippingProcess(boolean activeShippingProcess) {
        this.activeShippingProcess = activeShippingProcess;
    }

    public float getPercentageSent() {
        return genRecepcionCSBBusiness.getPercentageSent();
    }

    public boolean isStopShipping() {
        return stopShipping;
    }

    public void setGenRecepcionCSBBusiness(GenRecepcionCSBBusiness genRecepcionCSBBusiness) {
        this.genRecepcionCSBBusiness = genRecepcionCSBBusiness;
    }
}
