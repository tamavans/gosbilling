package es.gossan.gosbilling.comercial.mk.business;

import java.sql.SQLException;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteCategoriaClienteMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteCategoriaClienteMKMapper;

public class PaqueteCategoriaClienteMKBusiness extends AdapterBasicBusiness<PaqueteCategoriaClienteMKDTO, PaqueteCategoriaClienteMKMapper>
        implements IPaqueteCategoriaClienteMKBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 80719919103883146L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaqueteCategoriaClienteMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validate(dto);
        try {
            Long count = getDao().exists(dto);
            if (count != null && count > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_VAL_EXISTS));
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(PaqueteCategoriaClienteMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validate(dto);
    }

    private void validate(PaqueteCategoriaClienteMKDTO dto) throws RuleException {
        if (dto.getCatCliente() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_CAT_CLICENTE));
        }
        if (dto.getPaquete() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_COD_PAQUETE));
        }
    }

}
