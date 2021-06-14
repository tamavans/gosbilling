package es.gossan.gosbilling.ge.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.ge.dto.OperacionesLogGEDTO;
import es.gossan.gosbilling.ge.mapper.OperacionesLogGEMapper;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class OperacionesLogGEBusiness extends AdapterBasicBusiness<OperacionesLogGEDTO, OperacionesLogGEMapper> implements IOperacionesLogGEBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3196815797980953172L;
    private static final Logger logger = Logger.getLogger(OperacionesLogGEBusiness.class);

    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
    public synchronized void addOperacion(USERTASK... operations) {

        if (isEnable()) {

            synchronized (OperacionesLogGEBusiness.class) {
                for (USERTASK op : operations) {
                    OperacionesLogGEDTO dto = new OperacionesLogGEDTO();
                    dto.setName(op.name());
                    dto.setFecEjecucion(UtilsEnum.instance.limpiarFecha(new Date()));
                    try {
                        if (getDao().updateOneMore(dto) <= 0) {
                            getDao().createOp(dto);
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                    }
                }
            }
        }
    }

    private boolean isEnable() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DISABLE_OPLOG);
            return param == null || StringUtils.isBlank(param.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return false;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}