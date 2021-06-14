package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.tarificacion.ra.dto.PTarifDTarifServiciosRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.PTarifDTarifServiciosRAMapper;

public class PTarifDTarifServiciosRABusiness extends AdapterBasicBusiness<PTarifDTarifServiciosRADTO, PTarifDTarifServiciosRAMapper> implements
        IPTarifDTarifServiciosRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -4977401421750783207L;

    @Override
    public void init() {
    }

    private void validarObligatorios(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException {
        List<PTarifDTarifServiciosRADTO> listDTO;

        if (dto.getPaqueteMKDTO().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        if (dto.getPlanTarifarioRADTO().getCodPlantarif() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        /*
         * Verifico que para un paquete sólo se tienen configurado un sólo descuento tarifario
         */
        listDTO = find(new PTarifDTarifServiciosRADTO(dto.getPaqueteMKDTO()));

        for (PTarifDTarifServiciosRADTO loopDTO : listDTO) {

            if (dto.getId() == null || dto.getId().compareTo(loopDTO.getId()) != 0) {
                if (!loopDTO.getPlanTarifarioRADTO().getCodPlantarif().equalsIgnoreCase(dto.getPlanTarifarioRADTO().getCodPlantarif())) {
                    throw new RuleException(
                            UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MANAGER_PTARIF_DTARIF_SERVICIOS_UN_PLAN_TARIFARIO_POR_PAQUETE));
                }
            }
        }
    }

    @Override
    protected void beforeCreate(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException {
        // TODO Auto-generated method stub
        super.beforeCreate(dto);

        validarObligatorios(dto);
    }

    @Override
    protected void beforeModify(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException {
        // TODO Auto-generated method stub
        super.beforeModify(dto);

        validarObligatorios(dto);
    }
}