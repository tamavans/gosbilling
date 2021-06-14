package es.gossan.gosbilling.servicios.usuario.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.gosbilling.servicios.usuario.dto.UsuarioUSDTO;
import es.gossan.gosbilling.servicios.usuario.mapper.UsuarioUSMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. *
 * 
 * * @author jmsanchezmartagon *
 */

public interface IRespaldoUsuariosBusiness extends IBasicBusiness<UsuarioUSDTO, UsuarioUSMapper> {

    void save(UsuarioUSDTO dto);
}