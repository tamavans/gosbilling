package es.gossan.gosbilling.comunicaciones.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;

public interface IEnvioComunicacionesBusiness {

    void send() throws BusinessException, RuleException;

    boolean isSending();

    void stopShipping();

    float getPercentageSent();

    List<EnvioComunicacionesLogDTO> getListEnvioComunicacionesLog();

    void setAlarmasSeleccionadas(List<AlarmasRADTO> asList);

    void setMailNotificacion(String mailNotificaciones);
}
