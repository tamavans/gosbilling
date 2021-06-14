package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.RedondeoRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.AsigImportesRAMapper;

public class AsigImportesRABusiness extends AdapterBasicBusiness<AsigImportesRADTO, AsigImportesRAMapper> implements IAsigImportesRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5625073431194311750L;

    private IRedondeoRABusiness redondeoRABusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    public List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws BusinessException {
        List<AsigImportesRADTO> list = null;
        try {
            list = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return list;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException {
        if (dtoList != null && !dtoList.isEmpty()) {
            for (AsigImportesRADTO imp : dtoList) {
                try {
                    this.doModify(imp);
                } catch (Exception e) {
                    throw new BusinessException("### Error Al modificar el importe : " + UtilsEnum.instance.toStringObject(imp), e);
                }
                if (imp.getRedondeo() != null && Boolean.FALSE.equals(imp.getRedondeo().getValue())
                        && imp.getRedondeo().getDto().getImpEstablecimiento() != null) {
                    imp.getRedondeo().setValue(Boolean.TRUE);

                    if (imp.getRedondeo().getDto().getImpGenerico() == null) {
                        redondeoRABusiness.modify(imp.getRedondeo().getDto());
                    } else {
                        if (!imp.getRedondeo().getDto().getImpGenerico().equals(imp.getRedondeo().getDto().getImpEstablecimiento())) {
                            RedondeoRADTO r = new RedondeoRADTO();
                            try {
                                BeanUtils.copyProperties(r, imp.getRedondeo().getDto());
                            } catch (Exception e) {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                            }
                            r.setTarifa(imp.getTarifa());
                            redondeoRABusiness.create(r);
                        }
                    }
                }
            }

            LogCCDTO logDTO = new LogCCDTO();
            logDTO.setCodAbonado(null);
            logDTO.setCodCliente(null);
            logDTO.setDescription("PT [" + dtoList.get(0).getPlantarif().getCodPlantarif() + "] ");
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.EDITAR_PLAN_TARIFARIO.name());
            logDTO.setClase(AsigImportesRABusiness.class);
            logCCBusiness.create(logDTO);

        }
    }

    /**
     * @return the redondeoRABusiness
     */
    public IRedondeoRABusiness getRedondeoRABusiness() {
        return redondeoRABusiness;
    }

    /**
     * @param redondeoRABusiness
     *            the redondeoRABusiness to set
     */
    public void setRedondeoRABusiness(IRedondeoRABusiness redondeoRABusiness) {
        this.redondeoRABusiness = redondeoRABusiness;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}