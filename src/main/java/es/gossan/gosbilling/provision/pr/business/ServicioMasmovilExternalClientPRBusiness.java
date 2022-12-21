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
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasmovilExternalClientPRMapper;

public class ServicioMasmovilExternalClientPRBusiness
        extends AdapterBasicBusiness<ServicioMasmovilExternalClientPRDTO, ServicioMasmovilExternalClientPRMapper>
        implements IServicioMasmovilExternalClientPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7031297512140471389L;

    @Override
    public void init() {
    }

    private void validate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodPaquete() == null || dto.getCodPaquete() == 0) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_PAQUETE_OBLIGATORIO));
            }

            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_SERVICIO_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getPackageId())) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_ID_OBLIGATORIO));
            }

            if (dto.getPackageType() == null) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_TYPE_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioMasmovilExternalClientPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }
}