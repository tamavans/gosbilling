package es.gossan.gosbilling.process.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.ICtasPagosCOBusiness;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.business.GetRecepcionCSBLogDTO;
import es.gossan.gosbilling.process.business.IGenRecepcionCSBBusiness;
import es.gossan.gosbilling.process.business.ParamsRecepcionCSBDTO;
import jakarta.annotation.PostConstruct;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

@Component
@Scope("view")
public class RecepcionCSBBean extends BasicBean {

    private static final long serialVersionUID = 6653484679099974913L;
    private static final Logger logger = Logger.getLogger(RecepcionCSBBean.class);

    private final IParamGSBusiness paramGSBusiness;
    private final transient IGenRecepcionCSBBusiness genRecepcionCSBBusiness;
    private final ICtasPagosCOBusiness ctasPagosCOBusiness;

    private ParamsRecepcionCSBDTO paramsRecepcion;

    private boolean activeShippingProcess = false;
    private boolean stopShipping;
    private boolean enabledSubmit;

    private List<SelectItem> listCtasPagos;
    private List<SelectItem> tiposFichero = new ArrayList<>();
    private transient List<UploadedFile> uploadedFiles = new ArrayList<>();

    @Autowired
    public RecepcionCSBBean(//
            @Qualifier(value = "paramGSBusiness") IParamGSBusiness paramGSBusiness, //
            IGenRecepcionCSBBusiness genRecepcionCSBBusiness, //
            ICtasPagosCOBusiness ctasPagosCOBusiness) {

        this.paramGSBusiness = paramGSBusiness;
        this.genRecepcionCSBBusiness = genRecepcionCSBBusiness;
        this.ctasPagosCOBusiness = ctasPagosCOBusiness;
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            resetParamsRecepcion();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_SEPA_N19);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_XML.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA)));
                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_TXT.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA_TEXTO)));
                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.N19.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_N19)));
            }

            activeShippingProcess = genRecepcionCSBBusiness.isSending() || !genRecepcionCSBBusiness.getListRecepcionCSBLog().isEmpty();

            listCtasPagos = UtilsEnum.instance.parser2SelectItem(ctasPagosCOBusiness.findAll(null));
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            UploadedFile file = event.getFile();

            if (file == null || StringUtils.isBlank(file.getFileName())) {
                setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL);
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
            genRecepcionCSBBusiness.send(uploadedFiles, paramsRecepcion);
            enabledSubmit = false;
            activeShippingProcess = true;
            stopShipping = false;
            uploadedFiles = new ArrayList<>();
            resetParamsRecepcion();
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void resetParamsRecepcion() throws BusinessException {
        paramsRecepcion = new ParamsRecepcionCSBDTO();
        paramsRecepcion.setTipo(TipoFicheroDevolucion.SEPA_XML.ordinal());
        paramsRecepcion.setFecha(new Date());
        paramsRecepcion.setValidarReferenciaSEPA(true);
        paramsRecepcion.setValidarCodigoRemesa(true);

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GETDEBITO);
        if (param == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.CO_DIR_GETDEBITO.getKey()));

        paramsRecepcion.setUrl(param.getValor() + System.getProperty("file.separator"));
    }

    public List<UploadedFile> getUploadedFiles() {
        return uploadedFiles;
    }

    public void setUploadedFiles(List<UploadedFile> uploadedFiles) {
        this.uploadedFiles = uploadedFiles;
    }

    public boolean isEnabledSubmit() {
        return enabledSubmit;
    }

    public void setEnabledSubmit(boolean enabledSubmit) {
        this.enabledSubmit = enabledSubmit;
    }

    public List<SelectItem> getTiposFichero() {
        return tiposFichero;
    }

    public void setTiposFichero(List<SelectItem> tiposFichero) {
        this.tiposFichero = tiposFichero;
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

    public ParamsRecepcionCSBDTO getParamsRecepcion() {
        return paramsRecepcion;
    }

    public void setParamsRecepcion(ParamsRecepcionCSBDTO paramsRecepcion) {
        this.paramsRecepcion = paramsRecepcion;
    }

    public List<SelectItem> getListCtasPagos() {
        return listCtasPagos;
    }

    public void setListCtasPagos(List<SelectItem> listCtasPagos) {
        this.listCtasPagos = listCtasPagos;
    }
}
