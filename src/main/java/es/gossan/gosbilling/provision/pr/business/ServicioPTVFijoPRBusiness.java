package es.gossan.gosbilling.provision.pr.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFijoPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVFijoPRMapper;

public class ServicioPTVFijoPRBusiness extends AdapterBasicBusiness<ServicioPTVFijoPRDTO, ServicioPTVFijoPRMapper>
        implements IServicioPTVFijoPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7627092645418717606L;

    @Override
    public void init() {
    }

    private void validate(ServicioPTVFijoPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FIJO_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioPTVFijoPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FIJO_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVFijoPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }
}