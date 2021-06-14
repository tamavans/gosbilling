package es.gossan.gosbilling.process.bean;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.IProcessDevolucionesBancariasBusiness;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class RecepcionCSBBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private static final Logger logger = Logger.getLogger(RecepcionCSBBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IProcessDevolucionesBancariasBusiness processDevolucionesBancariasBusiness;
    private IMailBusiness mailBusiness;

    private List<ErroresRecepcionCSBDTO> errores = null;

    private List<SelectItem> tiposFichero = null;
    private Integer tipo = TipoFicheroDevolucion.SEPA_XML.ordinal();
    private Date fecha;
    private Boolean validarCodigoRemesa = Boolean.TRUE;
    private Boolean validarReferenciaSEPA = Boolean.TRUE;
    private String mailUsuario;

    private UploadedFile file;
    private String fileName;
    private String url = "";

    // flags
    private boolean enabledSubmit;// hablita/des el botón que lanza la recepción del fichero

    @Override
    public void init() {
        fecha = new Date();
        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GETDEBITO);
            url = param.getValor() + System.getProperty("file.separator");

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_SEPA_N19);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tiposFichero = new ArrayList<SelectItem>();

                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_XML.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA)));
                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.SEPA_TXT.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_SEPA_TEXTO)));
                tiposFichero.add(new SelectItem(TipoFicheroDevolucion.N19.ordinal(),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_TIPO_FICHERO_N19)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        file = event.getFile();
        if (file != null) {
            enabledSubmit = true;
        }
    }

    private void loggerRequestInfo(GenCSBSEPADTO dto) {
        logger.info(new StringBuilder("#### Inicio devoluciones bancarias #########:").append(" fileName: [").append(fileName)

                .append("] fecha: [").append(fecha).append("]").append(" tipo: [").append(tipo).append("] ")

                .append(" valida_codigo_remesa: [").append(validarCodigoRemesa).append("]")

                .append(" valida_ref_sepa: [").append(validarReferenciaSEPA).append("]").toString());
    }

    public void lanzarAccion(ActionEvent evt) {
        enabledSubmit = false;
        if (file != null) {
            fileName = file.getFileName();
            if (!StringUtils.isBlank(fileName)) {
                try {
                    if (createBackup()) {

                        GenCSBSEPADTO dto = new GenCSBSEPADTO();
                        dto.setIs(file.getInputstream());
                        dto.setFileName(fileName);
                        dto.setFechaDevolucion(fecha);
                        dto.setTipoFichero(tipo);
                        dto.setValidarCodigoRemesa(validarCodigoRemesa);
                        dto.setValidarReferenciaSEPA(validarReferenciaSEPA);
                        loggerRequestInfo(dto);

                        errores = processDevolucionesBancariasBusiness.loadFromFile(dto);

                        if (!StringUtils.isBlank(mailUsuario)) {
                            avisarPorMail(errores);
                        }

                        if (errores != null && !errores.isEmpty()) {
                            logger.info("#### Errores ####");
                            for (ErroresRecepcionCSBDTO it : errores) {
                                logger.info(">>>> [Error: " + it.getCodigo() + "] [Nombre: " + it.getNombre() + "] [Detalle: " + it.getDetalleError()
                                        + "] ");
                            }
                        }
                        logger.info("#### Fin devoluciones bancarias ########");
                        if (errores == null || errores.isEmpty()) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_FIN_EXITO)));
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_FIN_ERRORES)));

                        }

                    } else {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_NO_BACKUP)));
                    }
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                } catch (RuleException re) {
                    logger.debug(re.getMessage(), re);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                } catch (BusinessException be) {
                    logger.error(be.getMessage(), be);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
        }
        System.out.println(System.currentTimeMillis());
    }

    /**
     * crea una copia del subido por el usuario.
     * 
     * @return
     */
    private boolean createBackup() {
        FileOutputStream fbackup = null;
        BufferedReader breader = null;
        boolean success = true;
        int dato = 0;
        String nombreCompleto = "";

        try {
            nombreCompleto = url + fileName;
            File f = new File(nombreCompleto);
            if (f.exists()) {
                nombreCompleto = url + new SimpleDateFormat("yyyyMMddhhmmss").format(new Date()) + "_" + fileName;
            }
            fbackup = new FileOutputStream(nombreCompleto);
            breader = new BufferedReader(new InputStreamReader(file.getInputstream()));

            while ((dato = breader.read()) != -1) {
                fbackup.write(dato);
            }

        } catch (FileNotFoundException e) {
            success = false;
            logger.error(e.getMessage(), e);
        } catch (IOException e) {
            success = false;
            logger.error(e.getMessage(), e);
        } finally {
            if (breader != null) {
                try {
                    breader.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }

            if (fbackup != null) {
                try {
                    fbackup.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        return success;
    }

    private void avisarPorMail(List<ErroresRecepcionCSBDTO> listadoErrores) {

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Map<String, String> mapMail = new HashMap<String, String>();
                    List<String> mails = new ArrayList<>();
                    for (String em : StringUtils.split(StringUtils.replace(mailUsuario, ",", ";"), ";")) {
                        mails.add(em);
                    }

                    StringBuilder sbuild = new StringBuilder();
                    if (listadoErrores != null && !listadoErrores.isEmpty()) {
                        sbuild.append("<br/> Errores Detectados: <br />\n");
                        for (ErroresRecepcionCSBDTO it : errores) {
                            sbuild.append(">>>> [Error: ").append(it.getCodigo()).append("] [Nombre: ").append(it.getNombre()).append("] [Detalle: ")
                                    .append(it.getDetalleError()).append("]  <br />\n");
                        }
                    } else {
                        sbuild.append("Finalizó Sin errores.");
                    }
                    mapMail.put("resumen", sbuild.toString());

                    mapMail.put("proceso", "GOSBILLING DEVOLUCIONES");
                    mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "Proceso Devoluciones finalizado", mails, mapMail,
                            (AttachementDTO[]) null);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }).start();
        ;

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
     * @return the file
     */
    public UploadedFile getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(UploadedFile file) {
        this.file = file;
    }

    /**
     * @return the errores
     */
    public List<ErroresRecepcionCSBDTO> getErrores() {
        return errores;
    }

    /**
     * @param errores
     *            the errores to set
     */
    public void setErrores(List<ErroresRecepcionCSBDTO> errores) {
        this.errores = errores;
    }

    /**
     * @return the enabledSubmit
     */
    public boolean isEnabledSubmit() {
        return enabledSubmit;
    }

    /**
     * @param enabledSubmit
     *            the enabledSubmit to set
     */
    public void setEnabledSubmit(boolean enabledSubmit) {
        this.enabledSubmit = enabledSubmit;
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

    public void setProcessDevolucionesBancariasBusiness(IProcessDevolucionesBancariasBusiness processDevolucionesBancariasBusiness) {
        this.processDevolucionesBancariasBusiness = processDevolucionesBancariasBusiness;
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

    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

}
