package es.gossan.gosbilling.param.re.reporting.business;

import java.io.InputStream;

import org.primefaces.model.StreamedContent;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IReportingBusiness {

    /*
     * Dado un XML Parsea un xml
     */
    ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException;

    InputStream generarInforme(ReportingDTO dto) throws BusinessException;

    StreamedContent generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException;

}
