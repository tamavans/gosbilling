package es.gossan.gosbilling.cobros.co.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.gosbilling.cobros.co.dto.RemesaCODTO;
import es.gossan.gosbilling.cobros.co.mapper.RemesaCOMapper;

public class RemesaCOBusiness extends AdapterBasicBusiness<RemesaCODTO, RemesaCOMapper> implements IRemesaCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7521548805624822137L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(RemesaCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        dto.setFecRemesa(new Date());
        dto.setFecSistema(new Date());
        if (StringUtils.isBlank(dto.getUsuario()))
            dto.setUsuario(JSFUtils.instance.getUser().getUsername());
    }
}