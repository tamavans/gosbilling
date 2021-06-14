package es.gossan.gosbilling.sepa.business;

import java.util.Date;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface IGenDebitoBusiness {

    void init();

    void setSimular(boolean simular);

    void setNombreFichero(String fichero);

    void setFechaCobro(Date fecCobro);

    void setIdFormaPago(Long idFormaPago);

    void setFormaCobro(Long codFormaCobro);

    void setRemesaExpress(boolean remesaExpress);

    void setUsername(String username);

    void setCorreoNotificacion(String correoNotificacion);

    void doRemesa() throws BusinessException, RuleException;
}
