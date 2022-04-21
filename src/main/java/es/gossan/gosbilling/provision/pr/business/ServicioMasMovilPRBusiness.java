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
import es.gossan.gosbilling.provision.pr.dto.MasMovilTarifTypeEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasMovilPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasMovilPRMapper;

public class ServicioMasMovilPRBusiness extends AdapterBasicBusiness<ServicioMasMovilPRDTO, ServicioMasMovilPRMapper>
        implements IServicioMasMovilPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -8600413742655322184L;

    @Override
    public void init() {
    }

    private void validate(ServicioMasMovilPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getRefMasMovil())) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_REFERENCIA_MASMOVIL_OBLIGATORIA));
            }

            if (dto.getIndTarifa() == null) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_TIPO_TARIFA_OBLIGATORIA));
            }

            if (MasMovilTarifTypeEnum.of(dto.getIndTarifa()) == null) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_TIPO_TARIFA_NO_VALIDO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioMasMovilPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioMasMovilPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }
}