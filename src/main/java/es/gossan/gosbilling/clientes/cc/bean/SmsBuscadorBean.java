package es.gossan.gosbilling.clientes.cc.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioSMSBusqueda;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import jakarta.annotation.PostConstruct;

@Component
@Scope("view")
public class SmsBuscadorBean extends BasicBean {

    private static final long serialVersionUID = -4122287345956294199L;

    private static final Logger logger = Logger.getLogger(SmsBuscadorBean.class);

    private final ILogCCBusiness logCCBusiness;

    private ClienteCCDTO filtroCliente;
    private AbonadosCCDTO filtroAbonado;
    private String texto;
    private String mailNotificacion;

    @Autowired
    public SmsBuscadorBean(//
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
            if (StringUtils.isBlank(texto)) {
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
                log.setDescription("Envío SMS a través de búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.ENVIO_EMAIL.name());
                log.setClase(SmsBuscadorBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioSMSBusqueda proceso = new ProcesoEnvioSMSBusqueda(texto, //
                        filtroCliente, //
                        filtroAbonado, //
                        mailNotificacion, //
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_INFO));

                proceso.start();

                cleanPropiedades();

                setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_OPERATION);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void cleanPropiedades() {
        filtroCliente = null;
        filtroAbonado = null;
        texto = null;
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

    public String getTexto() {
        return texto;
    }

    public void setTexto(String cuerpo) {
        this.texto = cuerpo;
    }

    public String getMailNotificacion() {
        return mailNotificacion;
    }

    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

}
