package es.gossan.gosbilling.direccion.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;

public interface TipoCalleCCMapper extends BaseMapperInterface<TipoCalleCCDTO> {
    Long exists(TipoCalleCCDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(TipoCalleCCDTO dto) throws GossanMapperException, SQLException;
}