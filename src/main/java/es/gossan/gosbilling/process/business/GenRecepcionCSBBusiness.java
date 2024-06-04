package es.gossan.gosbilling.process.business;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.file.UploadedFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.IProcessDevolucionesBancariasBusiness;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public class GenRecepcionCSBBusiness implements IGenRecepcionCSBBusiness {

    private static final int DELAY_DEFAULT = 50;

    private static final String KEY_APPLICATION_LIST_RECEPCION_CSB_LOG = "listRecepcionCSBLog";
    private static final String KEY_APPLICATION_PERCENTAGE_SENT = "percentageSent";
    private static final String KEY_APPLICATION_STOP_SHIPPING = "stopShipping";
    private static final String KEY_APPLICATION_SENDING = "sending";

    private static final Logger logger = Logger.getLogger(GenRecepcionCSBBusiness.class);

    private int delay = DELAY_DEFAULT;

    private String applicationMapPreKey;

    private Map<String, Object> applicationMap;
    private Authentication authentication;

    private IProcessDevolucionesBancariasBusiness processDevolucionesBancariasBusiness;
    private IMailBusiness mailBusiness;

    private int keyLoop = 0;
    private int totalDevoluciones = 0;

    public void init() {
        /*
         * Neceistamos almacenar la autentificación para establecerla al contexto de ejecución del hilo para que esté disponible en los business
         */
        authentication = SecurityContextHolder.getContext().getAuthentication();

        applicationMap = FacesContext.getCurrentInstance().getExternalContext().getApplicationMap();

        applicationMapPreKey = GenRecepcionCSBBusiness.class.getName() + "." + JSFUtils.instance.getUser().getConnectionProfile() + ".";

        synchronized (GenRecepcionCSBBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING) == null) {
                applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
            }
        }
    }

    @Override
    public void send(List<UploadedFile> uploadedFiles, ParamsRecepcionCSBDTO params) throws BusinessException, RuleException {

        if (!sendingWait()) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_PROCESO_EN_EJECUCION));
        }

        if (uploadedFiles == null || uploadedFiles.isEmpty()) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_SELECCIONE_AL_MENOS_UNA_DEVOLUCION));
        }

        setStopShipping(false);
        setPercentageSent(0f);

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    setListRecepcionCSBLog(new ArrayList<>());

                    Map<String, List<DevolucionDTO>> mapDevoluciones = new HashMap<>();

                    logger.info("#### Inicio del proceso de devoluciones bancarias #########");

                    for (UploadedFile file : uploadedFiles) {
                        if (isStopShipping()) {
                            break;
                        }

                        List<DevolucionDTO> devoluciones = procesarArchivo(file, params);

                        if (devoluciones != null)
                            totalDevoluciones += devoluciones.size();

                        mapDevoluciones.put(file.getFileName(), devoluciones);
                    }

                    for (Entry<String, List<DevolucionDTO>> entry : mapDevoluciones.entrySet()) {
                        if (isStopShipping()) {
                            break;
                        }

                        logger.info(String.format("#### Inicio proceso devoluciones fichero - [%s] #########", entry.getKey()));

                        procesarDevoluciones(entry.getKey(), entry.getValue());

                        logger.info(String.format("#### Fin proceso devoluciones fichero - [%s] #########", entry.getKey()));
                    }

                    logger.info("#### Fin del proceso de devoluciones bancarias ########");

                    if (!StringUtils.isBlank(params.getMailUsuario()))
                        avisarPorMail(params.getMailUsuario());

                } catch (BusinessException be) {
                    logger.error(be.getMessage(), be);
                } catch (RuleException re) {
                    logger.error(re.getMessage(), re);
                } finally {
                    sendingSignal();
                    setStopShipping(false);
                    keyLoop = 0;
                    totalDevoluciones = 0;
                }
            }
        }).start();
    }

    public List<DevolucionDTO> procesarArchivo(UploadedFile file, ParamsRecepcionCSBDTO params) throws BusinessException {

        List<DevolucionDTO> devoluciones = new ArrayList<>();

        if (file == null || StringUtils.isBlank(file.getFileName())) {
            logger.error(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL));
            throw new BusinessException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL), "Fichero nulo");
        }

        String fileName = file.getFileName();

        try {

            if (!createBackup(file, params.getUrl())) {
                logger.error(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_NO_BACKUP));
                getListRecepcionCSBLog().add(new GetRecepcionCSBLogDTO(fileName, null, null,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_NO_BACKUP)));
                throw new BusinessException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_NO_BACKUP),
                        fileName);
            }

            GenCSBSEPADTO dto = new GenCSBSEPADTO();
            dto.setIs(file.getInputStream());
            dto.setFileName(fileName);
            dto.setFechaDevolucion(params.getFecha());
            dto.setTipoFichero(params.getTipo());
            dto.setValidarCodigoRemesa(params.getValidarCodigoRemesa());
            dto.setValidarReferenciaSEPA(params.getValidarReferenciaSEPA());

            loggerRequestInfo(dto);

            devoluciones = processDevolucionesBancariasBusiness.leerDevoucionesDesdeArchivo(dto);

            logger.info(String.format("#### Fin lectura fichero - [%s] #########", fileName));

        } catch (IOException e) {
            logger.error(e.getMessage(), e);
            getListRecepcionCSBLog().add(
                    new GetRecepcionCSBLogDTO(fileName, null, null, UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        } catch (RuleException re) {
            logger.debug(re.getMessage(), re);
            getListRecepcionCSBLog().add(new GetRecepcionCSBLogDTO(fileName, null, null, re.getMessage()));
        }

        return devoluciones;
    }

    private void loggerRequestInfo(GenCSBSEPADTO dto) {
        logger.info(String.format("#### Inicio lectura fichero - [%s] #########", dto.getFileName()));
        logger.info(String.format("Fecha: [%s] tipo: [%d] valida_codigo_remesa: [%s] valida_ref_sepa: [%s]", dto.getFechaDevolucion(),
                dto.getTipoFichero(), dto.getValidarCodigoRemesa(), dto.getValidarReferenciaSEPA()));
    }

    private boolean createBackup(UploadedFile file, String url) {
        boolean success = false;

        try {
            String nombreCompleto = url + file.getFileName();

            if (new File(nombreCompleto).exists())
                nombreCompleto = url + new SimpleDateFormat("yyyyMMddhhmmss").format(new Date()) + "_" + file.getFileName();

            try (FileOutputStream fbackup = new FileOutputStream(nombreCompleto);

                    BufferedReader breader = new BufferedReader(new InputStreamReader(file.getInputStream()));) {

                int dato;

                while ((dato = breader.read()) != -1) {
                    fbackup.write(dato);
                }
            }

            success = true;
        } catch (NullPointerException | IOException e) {
            logger.error(e.getMessage(), e);
            getListRecepcionCSBLog().add(new GetRecepcionCSBLogDTO(file.getFileName(), null, null,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_NO_BACKUP)));
        }

        return success;
    }

    private void procesarDevoluciones(String fileName, List<DevolucionDTO> devoluciones) throws RuleException, BusinessException {
        ErroresRecepcionCSBDTO error = null;

        if (devoluciones == null || devoluciones.isEmpty()) {
            error = new ErroresRecepcionCSBDTO();
            error.setDetalleError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_VACIO));
            loggerErroresRecepcionCSB(fileName, error);
            return;
        }

        for (DevolucionDTO devolucion : devoluciones) {
            if (isStopShipping()) {
                break;
            }

            try {
                error = processDevolucionesBancariasBusiness.procesarDevolucion(devolucion);
                if (error != null)
                    loggerErroresRecepcionCSB(fileName, error);

            } catch (RuleException ex) {
                error = new ErroresRecepcionCSBDTO();
                error.setCodigo(devolucion.getRefInterna());
                error.setNombre(devolucion.getNombre());
                error.setDetalleError(ex.getMessage());
                loggerErroresRecepcionCSB(fileName, error);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                error = new ErroresRecepcionCSBDTO();
                error.setCodigo(devolucion.getRefInterna());
                error.setNombre(devolucion.getNombre());
                error.setDetalleError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
                loggerErroresRecepcionCSB(fileName, error);
            }

            UtilsEnum.instance.sleep(delay);
            keyLoop++;
            float percentageSent = (keyLoop) * 100f / totalDevoluciones;
            setPercentageSent(percentageSent);
        }
    }

    private void loggerErroresRecepcionCSB(String fileName, ErroresRecepcionCSBDTO error) {
        logger.info(String.format(">>>> [Codigo: %s] [Nombre: %s] [Detalle: %s] ", error.getCodigo(), error.getNombre(), error.getDetalleError()));
        getListRecepcionCSBLog().add(new GetRecepcionCSBLogDTO(fileName, error.getNombre(), error.getCodigo(), error.getDetalleError()));
    }

    private void avisarPorMail(String mailUsuario) {

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Map<String, String> mapMail = new HashMap<>();

                    StringBuilder sbuild = new StringBuilder();
                    if (getListRecepcionCSBLog() != null && !getListRecepcionCSBLog().isEmpty()) {
                        sbuild.append(String.format("<br/> [%s]: <br />",
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_ERRORES_DETECTADOS)));
                        for (GetRecepcionCSBLogDTO error : getListRecepcionCSBLog()) {
                            sbuild.append(String.format(">>>> [%s: %s] [ %s: %s] [%s: %s] [%s: %s]  <br />",
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_ERROR_FICHERO),
                                    error.getFileName(),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_ERROR_CLIENTE),
                                    error.getCustomer(),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_ERROR_CODIGO),
                                    error.getCode(),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_ERROR_DETALLE),
                                    error.getErrorDetail()));
                        }
                    } else {
                        sbuild.append(UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_PROCESO_FINALIZADO_SIN_ERRORES));
                    }
                    mapMail.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_RESUMEN),
                            sbuild.toString());

                    mapMail.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_PROCESO),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_GOSBILLING_DEVOLUCIONES));
                    mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm",
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RECEPCION_CSB_BUSINESS_PROCESO_FINALIZADO),
                            Arrays.asList(UtilsEnum.instance.tokenizer(mailUsuario)), mapMail, (AttachementDTO[]) null);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }).start();
    }

    // Si no está el proceso en ejecución, permite la ejecución
    private boolean sendingWait() {
        synchronized (GenRecepcionCSBBusiness.class) {
            if (!isSending()) {
                applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, true);
                return true;
            } else {
                return false;
            }
        }
    }

    private void sendingSignal() {
        synchronized (GenRecepcionCSBBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
        }
    }

    @Override
    public boolean isSending() {
        return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING);
    }

    @Override
    public void stopShipping() {
        synchronized (GenRecepcionCSBBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, true);
        }
    }

    private void setStopShipping(boolean stopShipping) {
        synchronized (GenRecepcionCSBBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, stopShipping);
        }
    }

    private boolean isStopShipping() {
        if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING) == null) {
            return false;
        }

        return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING);
    }

    @Override
    public float getPercentageSent() {
        synchronized (GenRecepcionCSBBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT) == null) {
                return 0;
            } else {
                return (Float) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT);
            }
        }
    }

    private void setPercentageSent(float percentageSent) {
        synchronized (GenRecepcionCSBBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT, percentageSent);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<GetRecepcionCSBLogDTO> getListRecepcionCSBLog() {
        synchronized (GenRecepcionCSBBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_RECEPCION_CSB_LOG) == null) {
                return new ArrayList<>();
            } else {
                return (List<GetRecepcionCSBLogDTO>) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_RECEPCION_CSB_LOG);
            }
        }
    }

    private void setListRecepcionCSBLog(List<GetRecepcionCSBLogDTO> listRecepcionCSBLog) {
        synchronized (GenRecepcionCSBBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_LIST_RECEPCION_CSB_LOG, listRecepcionCSBLog);
        }
    }

    public void setProcessDevolucionesBancariasBusiness(IProcessDevolucionesBancariasBusiness processDevolucionesBancariasBusiness) {
        this.processDevolucionesBancariasBusiness = processDevolucionesBancariasBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }
}
