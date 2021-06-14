package es.gossan.core.mail.business;

import java.util.List;
import java.util.Map;

import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.dto.AttachementDTO;

public interface IMailBusiness {

    public void sendMail(final String template, final String mailFrom, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailBusinessException;

    public void sendMail(String template, String subject, List<String> mail, Map<String, ?> params, AttachementDTO... attachements)
            throws MailBusinessException;

    void sendMailError(Throwable th) throws MailBusinessException;

}
