package es.gossan.gosbilling.servicios.usuario.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.servicios.usuario.dto.UsuarioUSDTO;

public interface UsuarioUSMapper extends BaseMapperInterface<UsuarioUSDTO> {

    public Long exists(UsuarioUSDTO dto) throws SQLException, GossanMapperException;

}
