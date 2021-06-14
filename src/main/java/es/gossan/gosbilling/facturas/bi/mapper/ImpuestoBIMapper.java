package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.ImpuestoBIDTO;

public interface ImpuestoBIMapper extends BaseMapperInterface<ImpuestoBIDTO> {

    List<ImpuestoBIDTO> obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws SQLException, GossanMapperException;

    Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws SQLException, GossanMapperException;
}
