package es.gossan.gosbilling.integracion.aeat.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.xml.bind.JAXB;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.integracion.aeat.business.AEATSIIBusiness;
import es.gossan.gosbilling.integracion.aeat.business.IAEATSIIBusiness;
import es.gossan.gosbilling.integracion.aeat.dto.AEATSIIResponse;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.ISIILogManualPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;
import es.gossan.it.aeat.sii.model.EnvelopeSII;

public class AEATEnvioSIIBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -7858781564459876014L;
    private static final Logger logger = Logger.getLogger(AEATEnvioSIIBean.class);

    private IAEATSIIBusiness aeatSIIBusiness;
    private ISIILogManualPRBusiness siiLogManualPRBusiness;
    private IParamGSBusiness paramGSBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;

    private SIILogManualPRDTO file;
    private AEATSIIResponse aeatResponse;
    private String passwdCert = null;

    // descarga
    private GosStreamedContent downloadfile = null;

    private String serie;
    private String periodo;
    private String comunicationType;
    private String titular;
    private String fiscalId;

    @Override
    public void init() {

        try {
            aeatResponse = null;
            String aeatFileName = null;
            String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            file = siiLogManualPRBusiness.findById(new SIILogManualPRDTO(Long.parseLong(id)));

            periodo = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + (file.getIndPeriodo() - 1));
            setUpSerie();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                aeatFileName = param.getValor();

            Path path = Paths.get(aeatFileName + AEATSIIBusiness.GEN_DIR + file.getFichero());
            try (InputStream reader = Files.newInputStream(path)) {
                EnvelopeSII envelop = JAXB.unmarshal(reader, EnvelopeSII.class);
                titular = envelop.getBody().getSuministroLRFacturasEmitidas().getCabecera().getTitular().getNombreRazon();
                fiscalId = envelop.getBody().getSuministroLRFacturasEmitidas().getCabecera().getTitular().getNIF();
                comunicationType = getComunicationType(envelop);
            } catch (IOException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

        } catch (BusinessException e) {
            file = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            file = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void setUpSerie() {
        serie = StringUtils.EMPTY;

        if (file.getNumSerie() != null) {
            try {
                NumSerieBIDTO nserie = new NumSerieBIDTO();
                nserie.setId(file.getNumSerie());
                nserie = numSerieBIBusiness.findById(nserie);
                serie = nserie.getName();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String getComunicationType(EnvelopeSII doc) {
        return UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SII_TIPO_COMUNICACION
                + doc.getBody().getSuministroLRFacturasEmitidas().getCabecera().getTipoComunicacion().value());
    }

    public void sendFile() {
        try {
            aeatResponse = aeatSIIBusiness.send(file, passwdCert);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void descargar() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
            File pathFile = new File(param.getValor() + AEATSIIBusiness.REC_DIR + "/" + aeatResponse.getResponseFile().getFichero());
            downloadfile = new GosStreamedContent(new FileInputStream(pathFile), pathFile.getName(), "text/plain");
        } catch (FileNotFoundException | BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public IAEATSIIBusiness getAeatSIIBusiness() {
        return aeatSIIBusiness;
    }

    public void setAeatSIIBusiness(IAEATSIIBusiness aeatSIIBusiness) {
        this.aeatSIIBusiness = aeatSIIBusiness;
    }

    public ISIILogManualPRBusiness getSiiLogManualPRBusiness() {
        return siiLogManualPRBusiness;
    }

    public void setSiiLogManualPRBusiness(ISIILogManualPRBusiness siiLogManualPRBusiness) {
        this.siiLogManualPRBusiness = siiLogManualPRBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public SIILogManualPRDTO getFile() {
        return file;
    }

    public void setFile(SIILogManualPRDTO file) {
        this.file = file;
    }

    public String getPasswdCert() {
        return passwdCert;
    }

    public void setPasswdCert(String passwdCert) {
        this.passwdCert = passwdCert;
    }

    public String getComunicationType() {
        return comunicationType;
    }

    public void setComunicationType(String comunicationType) {
        this.comunicationType = comunicationType;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getFiscalId() {
        return fiscalId;
    }

    public void setFiscalId(String fiscalId) {
        this.fiscalId = fiscalId;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public AEATSIIResponse getAeatResponse() {
        return aeatResponse;
    }

    public void setAeatResponse(AEATSIIResponse aeatResponse) {
        this.aeatResponse = aeatResponse;
    }

    public GosStreamedContent getDownloadfile() {
        return downloadfile;
    }

    public void setDownloadfile(GosStreamedContent downloadfile) {
        this.downloadfile = downloadfile;
    }

}
