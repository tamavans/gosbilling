package es.gossan.gosbilling.provision.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFtthPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVFtthPRMapper;

public class ServicioPTVFtthPRBusiness extends AdapterBasicBusiness<ServicioPTVFtthPRDTO, ServicioPTVFtthPRMapper>
        implements IServicioPTVFtthPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -699855968616746794L;

    @Override
    public void init() {
    }

    private void validate(ServicioPTVFtthPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getIdPTV())) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_ID_PTV_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioPTVFtthPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVFtthPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }
}