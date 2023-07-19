package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieFormatoBIDTO;

public interface NumSerieFormatoBIMapper extends BaseMapperInterface<NumSerieFormatoBIDTO> {

    Long exists(NumSerieFormatoBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(NumSerieFormatoBIDTO criteria) throws GossanMapperException, SQLException;
}
