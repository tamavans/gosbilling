package es.gossan.gosbilling.param.re.reporting.parser;

import java.io.InputStream;
import java.sql.Connection;
import java.util.List;

import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;

public interface IReportingParser {

    List<FieldItemDTO> parserData() throws ReportingException;

    List<FieldItemDTO> parserControl() throws ReportingException;

    InputStream generar(Connection conn, TipoReportingEnum tipo, List<FieldItemDTO> params) throws ReportingException;

    String parserQuery() throws ReportingException;
}
