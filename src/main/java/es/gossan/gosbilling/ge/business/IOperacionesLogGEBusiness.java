package es.gossan.gosbilling.ge.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.gosbilling.ge.dto.OperacionesLogGEDTO;
import es.gossan.gosbilling.ge.mapper.OperacionesLogGEMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IOperacionesLogGEBusiness extends IBasicBusiness<OperacionesLogGEDTO, OperacionesLogGEMapper> {

    enum USERTASK {

        ALTA_CLIENTE,

        BAJA_CLIENTE,

        EDITAR_CLIENTE,

        ELIMINAR_CLIENTE,

        REHABILITAR_CLIENTE,

        ALTA_ABONADO,

        BAJA_ABONADO,

        EDITAR_ABONADO,

        INSTALAR_ABONADO,

        ELIMINAR_ABONADO,

        REHABILITAR_ABONADO,

        ANULAR_BAJA_ABONADO,

        ALTA_SUSPENSION,

        EDITAR_SUSPENSION,

        ELIMINAR_SUSPENSION,

        CAMBIAR_CLIENTE,

        ALTA_INCIDENCIA,

        EDITAR_INCIDENCIA
    };

    void addOperacion(USERTASK... dto);

}