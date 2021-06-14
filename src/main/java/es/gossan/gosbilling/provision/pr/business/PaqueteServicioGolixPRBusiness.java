package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.PaqueteServicioGolixPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.PaqueteServicioGolixPRMapper;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteServicioGolixPRBusiness extends AdapterBasicBusiness<PaqueteServicioGolixPRDTO, PaqueteServicioGolixPRMapper>
        implements IPaqueteServicioGolixPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 140063097356177574L;

    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

    private void validar(PaqueteServicioGolixPRDTO dto) throws BusinessException {
        if (dto.getPaquete() == null || dto.getPaquete().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Indique el paquete");
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Indique el servicio");
        }

        if (StringUtils.isBlank(dto.getTemplate()) && !dto.getbCatv() && !dto.getbIptv() && !dto.getbVoip() && !dto.getbCustom1()
                && !dto.getbCustom2() && !dto.getbCustom3()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Indique algún valor: Template, CATV, IPTV, VOIP, Custom1, Custom2 o Custom3");
        }
    }

    @Override
    protected void beforeCreate(PaqueteServicioGolixPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validar(dto);
    }

    @Override
    protected void beforeModify(PaqueteServicioGolixPRDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validar(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException {
        if (dto != null && !dto.isEmpty()) {
            for (PaqueteServicioGolixPRDTO item : dto) {
                modify(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void createAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException {
        if (dto != null && !dto.isEmpty()) {
            for (PaqueteServicioGolixPRDTO item : dto) {
                create(item);
            }
        }
    }
}