package es.gossan.gosbilling.integracion.aeat.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.WrapperDTO;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.integracion.aeat.business.AEATSIIBusiness;
import es.gossan.gosbilling.integracion.aeat.business.IAEATSIIBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.ISIILogManualPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;

public class AEATManualSIIBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -7858781564459876014L;
    private static final Logger logger = Logger.getLogger(AEATManualSIIBean.class);

    private IAEATSIIBusiness aeatSIIBusiness;
    private ISIILogManualPRBusiness siiLogManualPRBusiness;
    private IParamGSBusiness paramGSBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;

    private List<SIILogManualPRDTO> ficheros;

    // generar fichero
    private List<WrapperDTO<String, String>> listaPeriodos;
    private List<NumSerieBIDTO> listaSeries;
    private String periodo;
    private Integer ejercicio;
    private String numFactura;
    private String aeatDirGen;
    private String aeatDirRec;
    private Long nserie;

    // descarga
    private GosStreamedContent file = null;
    // subida
    private UploadedFile fileUpload;

    private List<String> errores = null;
    private int screenMode = 0; // 0: Generar ficheros ; 1 : subir respuesta.
    // fitrar resultados
    private Date maxFecha;
    private Date minFecha;

    @Override
    public void init() {

        screenMode = "response".equalsIgnoreCase(JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase())) ? 1 : 0;

        listaPeriodos = aeatSIIBusiness.obtenerPeriodos();
        GregorianCalendar gc = new GregorianCalendar();
        int mes = gc.get(GregorianCalendar.MONTH) + 1;
        periodo = new DecimalFormat("00").format(mes);

        ejercicio = gc.get(GregorianCalendar.YEAR);
        gc = null;

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                aeatDirGen = param.getValor() + AEATSIIBusiness.GEN_DIR;
                aeatDirRec = param.getValor() + AEATSIIBusiness.REC_DIR;
            }

            listaSeries = numSerieBIBusiness.findAll(null);
        } catch (BusinessException | RuleException e) {
            logger.error(e.getMessage(), e);
        }

    }

    public void generar() {
        try {
            ficheros = null;
            List<SIILogManualPRDTO> listaEnvio = aeatSIIBusiness.generarXMLSii(ejercicio, periodo, numFactura, nserie,
                    new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()));
            if (listaEnvio != null && !listaEnvio.isEmpty()) {
                ficheros = new ArrayList<SIILogManualPRDTO>();
                for (SIILogManualPRDTO f : listaEnvio) {
                    ficheros.add(f);
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SII_TIPO_COMUNICACION_SINCASOS)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        fileUpload = event.getFile();
    }

    public void recibir() {
        if (fileUpload != null && fileUpload.getSize() > 0) {
            try {
                errores = aeatSIIBusiness.procesarRespuestaXMLSii(fileUpload.getFileName(), fileUpload.getContent());
                logger.info("RECEPCION Finalizada");
                fileUpload = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "",
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void buscarRegistros() {
        try {
            SIILogManualPRDTO filtro = new SIILogManualPRDTO();
            filtro.setFecMax(UtilsEnum.instance.limpiarFecha(maxFecha));
            filtro.setFecMin(UtilsEnum.instance.limpiarFecha(minFecha));
            filtro.setIndTipo(screenMode);
            ficheros = siiLogManualPRBusiness.find(filtro);
            Collections.sort(ficheros, new Comparator<SIILogManualPRDTO>() {
                @Override
                public int compare(SIILogManualPRDTO o1, SIILogManualPRDTO o2) {
                    if (o1.getId() == o2.getId())
                        return 0;

                    if (o1.getId() == null && o2.getId() != null)
                        return 1;

                    if (o1.getId() != null && o2.getId() == null)
                        return -1;

                    return o2.getId().compareTo(o1.getId());
                }
            });
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void descargar(ActionEvent evt) {
        SIILogManualPRDTO item = (SIILogManualPRDTO) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            try {
                File f = null;
                if (screenMode == 1) {
                    f = new File(this.aeatDirRec + item.getFichero());
                } else {
                    f = new File(this.aeatDirGen + item.getFichero());
                }
                file = new GosStreamedContent(new FileInputStream(f), f.getName(), "text/plain");
            } catch (FileNotFoundException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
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

    public List<SIILogManualPRDTO> getFicheros() {
        return ficheros;
    }

    public void setFicheros(List<SIILogManualPRDTO> ficheros) {
        this.ficheros = ficheros;
    }

    public List<WrapperDTO<String, String>> getListaPeriodos() {
        return listaPeriodos;
    }

    public void setListaPeriodos(List<WrapperDTO<String, String>> listaPeriodos) {
        this.listaPeriodos = listaPeriodos;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public Integer getEjercicio() {
        return ejercicio;
    }

    public void setEjercicio(Integer ejercicio) {
        this.ejercicio = ejercicio;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    public GosStreamedContent getFile() {
        return file;
    }

    public void setFile(GosStreamedContent file) {
        this.file = file;
    }

    public int getScreenMode() {
        return screenMode;
    }

    public void setScreenMode(int screenMode) {
        this.screenMode = screenMode;
    }

    public Date getMaxFecha() {
        return maxFecha;
    }

    public void setMaxFecha(Date maxFecha) {
        this.maxFecha = maxFecha;
    }

    public Date getMinFecha() {
        return minFecha;
    }

    public void setMinFecha(Date minFecha) {
        this.minFecha = minFecha;
    }

    public UploadedFile getFileUpload() {
        return fileUpload;
    }

    public void setFileUpload(UploadedFile fileUpload) {
        this.fileUpload = fileUpload;
    }

    public List<String> getErrores() {
        return errores;
    }

    public void setErrores(List<String> errores) {
        this.errores = errores;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public List<NumSerieBIDTO> getListaSeries() {
        return listaSeries;
    }

    public void setListaSeries(List<NumSerieBIDTO> listaSeries) {
        this.listaSeries = listaSeries;
    }

    public Long getNserie() {
        return nserie;
    }

    public void setNserie(Long nserie) {
        this.nserie = nserie;
    }

}
