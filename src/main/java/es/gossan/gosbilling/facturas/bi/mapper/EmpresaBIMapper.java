package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;

public interface EmpresaBIMapper extends BaseMapperInterface<EmpresaBIDTO> {
    Long exists(EmpresaBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(EmpresaBIDTO dto) throws GossanMapperException, SQLException;
}
