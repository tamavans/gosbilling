package es.gossan.gosbilling.param.re.reporting.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.param.re.reporting.dto.LogReportDTO;
import es.gossan.gosbilling.param.re.reporting.mapper.LogReportingMapper;

public class LogReportingBusiness implements ILogReportingBusiness {

    private LogReportingMapper dao;

    @Override
    public void addTrace(LogReportDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumIni()) || StringUtils.isBlank(dto.getNumFin()) || StringUtils.isBlank(dto.getTxtNombre())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            dto.setFecEjecucion(new Date());
            dao.trace(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the dao
     */
    public LogReportingMapper getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public void setDao(LogReportingMapper dao) {
        this.dao = dao;
    }

}
