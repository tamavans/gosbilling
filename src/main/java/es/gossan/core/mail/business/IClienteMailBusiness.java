package es.gossan.core.mail.business;

import java.util.Map;
import java.util.Properties;

import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.gosbilling.clientes.cc.bean.FileDTO;

public interface IClienteMailBusiness {

    void inicializarJavaMail(Map<String, String> configMail, Properties javaMailProperties);

    void enviarAlarmas(final MailDTO dto, final Map<String, ?> params) throws MailBusinessException;

    void sendMailAsync(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException;

    void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException;

    void sendMail(final MailDTO dto, final Map<String, ?> params, final String fname, final String frommail, final AttachementDTO... attachements)
            throws MailBusinessException;

    void sendMail(MailDTO dto, Map<String, ?> params, FileDTO plantillaUsuario, AttachementDTO... attachements) throws MailBusinessException;

}
