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
import es.gossan.gosbilling.provision.pr.dto.PTVMovilServicioTipoEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVMovilPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVMovilPRMapper;

public class ServicioPTVMovilPRBusiness extends AdapterBasicBusiness<ServicioPTVMovilPRDTO, ServicioPTVMovilPRMapper>
        implements IServicioPTVMovilPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -4699922407812203918L;

    @Override
    public void init() {
    }

    private void validate(ServicioPTVMovilPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getIdPTV())) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_ID_PTV_OBLIGATORIO));
            }

            if (dto.getIndTipo() == null) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_IND_TIPO_OBLIGATORIO));
            }

            if (PTVMovilServicioTipoEnum.of(dto.getIndTipo()) == null) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_IND_TIPO_NO_VALIDO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioPTVMovilPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_REGISTRO_DUPLICADO));
            }

            // Verifico que no haya otro entrada del tipo tarifa para el mismo servicio
            ServicioPTVMovilPRDTO filter = new ServicioPTVMovilPRDTO(dto.getCodServicio(), null, PTVMovilServicioTipoEnum.TARIFA.ordinal());
            list = getDao().find(filter);

            if (!list.isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_UN_SERVICIO_UNA_TARIFA));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVMovilPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }
}