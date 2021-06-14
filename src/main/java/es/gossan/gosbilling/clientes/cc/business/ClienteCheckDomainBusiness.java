package es.gossan.gosbilling.clientes.cc.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteCCMapper;

public class ClienteCheckDomainBusiness implements IClienteCheckDomainBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 2565258914453107586L;

    private ClienteCCMapper dao;

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void comprobarDominio(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        GosUser user = JSFUtils.instance.getUser();
        if (user.getDominiosComoMapa() != null && !user.getDominiosComoMapa().isEmpty()) {
            Long domain = null;
            try {
                domain = dao.comprobarDominio(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }

            if (domain == null || !user.getDominiosComoMapa().containsKey(domain))
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    public void setDao(ClienteCCMapper dao) {
        this.dao = dao;
    }

}
