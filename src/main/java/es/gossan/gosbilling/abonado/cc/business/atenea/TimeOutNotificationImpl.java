package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.atenea.ITimeOutNotification;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;

public class TimeOutNotificationImpl implements ITimeOutNotification {

    private static final Logger logger = Logger.getLogger(TimeOutNotificationImpl.class);
    private IClienteMailBusiness clienteMailBusiness;
    private IParamGSBusiness paramGSBusiness;

    public void init() {
    }

    @Override
    public void enviarNotificacion(CreateSubscriberLine line, String ateneaUsername) {

        ParamGSDTO paramMail = null;
        ParamGSDTO paramSubject = null;
        try {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_MAIL);
            paramSubject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_SUBJECT);
        } catch (BusinessException e) {
            logger.error("error", e);
        }

        MailDTO mailConfig = new MailDTO();
        mailConfig.setSubject(paramSubject.getValor());
        mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(paramMail.getValor())));
        mailConfig.setTemplate("notificacion_generico.vm");

        Map<String, Object> data = new HashMap<>();
        Map<String, String> values = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME);
        data.put("title",
                "Timeout ATENEA : Se ha recibido un timeout por parte de ATENEA a las " + sdf.format(new Date()) + " en la siguiente solicitud");
        data.put("values", values);
        values.put("Usuario ATENEA que realiza la petición: ", ateneaUsername);
        values.put("MSISDN padre: ", "-");
        values.put("Línea Adicional", "NO");

        if (line instanceof CreateAdditionalLine) {
            values.put("Línea Adicional", "SI");
            values.put("Id Cliente: ", ((CreateAdditionalLine) line).getCustomer().getCustomerId());
            values.put("MSISDN padre: ", ((CreateAdditionalLine) line).getParentMsisdn());
        } else {
            values.put("Id Cliente: ", ((CreateLine) line).getCustomer().getCustomerId());
        }

        values.put("MSISDN Afectado: ", line.getSubscribers().getMsisdn());
        values.put("offerId de la tarifa ATENEA que ha contratado: ", Long.toString(line.getSubscribers().getOfferId()));

        try {
            clienteMailBusiness.sendMailAsync(mailConfig, data);
        } catch (MailBusinessException e) {
            logger.error(e.getMessage(), e);
        }

    }

    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
