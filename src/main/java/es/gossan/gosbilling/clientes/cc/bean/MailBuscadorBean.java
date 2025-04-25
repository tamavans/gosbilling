package es.gossan.gosbilling.clientes.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioCorreoBusqueda;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import jakarta.annotation.PostConstruct;

@Component
@Scope("view")
public class MailBuscadorBean extends BasicBean {

    private static final long serialVersionUID = -4122287345956294199L;

    private static final Logger logger = Logger.getLogger(MailBuscadorBean.class);

    private final ILogCCBusiness logCCBusiness;

    private ClienteCCDTO filtroCliente;
    private AbonadosCCDTO filtroAbonado;
    private String asunto;
    private String cuerpo;
    private transient List<AdjuntoDTO> adjuntos;
    private String mailNotificacion;
    private FileDTO plantilla;

    @Autowired
    public MailBuscadorBean(//
            @Qualifier("logCCBusiness") ILogCCBusiness logCCBusiness //
    ) {
        this.logCCBusiness = logCCBusiness;
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            cleanPropiedades();
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    public void actionSend() {
        boolean ok = true;

        try {
            if (StringUtils.isBlank(asunto)) {
                ok = false;
                setFacesMessageWarn(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_ASUNTO);
            }

            if (StringUtils.isBlank(cuerpo)) {
                ok = false;
                setFacesMessageWarn(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_MENSAJE);
            }

            if (!StringUtils.isBlank(mailNotificacion) && !EmailValidator.getInstance().isValid(StringUtils.trim(mailNotificacion))) {
                ok = false;
                setFacesMessageWarn(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_NOTIF);
            }

            if (ok) {
                LogCCDTO log = new LogCCDTO();
                log.setCodAbonado(null);
                log.setCodCliente(null);
                log.setDescription("Envío correo a través de búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.ENVIO_EMAIL.name());
                log.setClase(MailBuscadorBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioCorreoBusqueda proceso = new ProcesoEnvioCorreoBusqueda(asunto, //
                        cuerpo, //
                        filtroCliente, //
                        filtroAbonado, //
                        mailNotificacion,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_INFO), //
                        adjuntos, plantilla);

                proceso.start();

                cleanPropiedades();

                setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_OPERATION);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void handleAdjuntoUpload(FileUploadEvent event) {
        try {
            if (event.getFile() != null) {
                adjuntos.add(new AdjuntoDTO(event.getFile().getFileName(), event.getFile().getContent()));
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void handlePlantillaUpload(FileUploadEvent event) {
        try {
            UploadedFile uploadedFile = event.getFile();

            if (uploadedFile != null) {
                boolean extensionValida = uploadedFile.getFileName().toLowerCase().endsWith(".html")
                        || uploadedFile.getFileName().toLowerCase().endsWith(".htm");
                boolean mimeValido = "text/html".equals(uploadedFile.getContentType());

                if (!extensionValida || !mimeValido) {
                    setFacesMessageInfo(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_MESSAGES_ARCHIVO_INVALIDO);
                } else {
                    plantilla = new FileDTO(uploadedFile.getFileName(), uploadedFile.getContent());
                }
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void cleanPropiedades() {
        filtroCliente = null;
        filtroAbonado = null;
        plantilla = null;
        asunto = null;
        cuerpo = null;
        adjuntos = new ArrayList<>();
        mailNotificacion = null;
    }

    public void actionClean() {
        try {
            cleanPropiedades();
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public ClienteCCDTO getFiltroCliente() {
        return filtroCliente;
    }

    public void setFiltroCliente(ClienteCCDTO filtroCliente) {
        this.filtroCliente = filtroCliente;
    }

    public AbonadosCCDTO getFiltroAbonado() {
        return filtroAbonado;
    }

    public void setFiltroAbonado(AbonadosCCDTO filtroAbonado) {
        this.filtroAbonado = filtroAbonado;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public void setCuerpo(String cuerpo) {
        this.cuerpo = cuerpo;
    }

    public List<AdjuntoDTO> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<AdjuntoDTO> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public String getMailNotificacion() {
        return mailNotificacion;
    }

    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

    public FileDTO getPlantilla() {
        return plantilla;
    }

    public void setPlantilla(FileDTO plantilla) {
        this.plantilla = plantilla;
    }

}
