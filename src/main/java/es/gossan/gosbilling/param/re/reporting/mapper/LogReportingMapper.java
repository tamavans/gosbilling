package es.gossan.gosbilling.param.re.reporting.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.re.reporting.dto.LogReportDTO;

public interface LogReportingMapper {

    void trace(LogReportDTO dto) throws SQLException, GossanMapperException;
}
