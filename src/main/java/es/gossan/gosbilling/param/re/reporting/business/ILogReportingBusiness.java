package es.gossan.gosbilling.param.re.reporting.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.param.re.reporting.dto.LogReportDTO;

public interface ILogReportingBusiness {

    void addTrace(LogReportDTO dto) throws BusinessException;
}
