package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.DescuLlamadaMKRAMapper;

public class DescuLlamadaMKRABusiness extends AdapterBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> implements IDescuLlamadaMKRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2818739089254736061L;

    private IBolsasMKRABusiness bolsasMKRABusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(DescuLlamadaMKRADTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getImpEstablecimiento() == null || dto.getImpEstablecimiento().doubleValue() < 0) {
            dto.setImpEstablecimiento(0d);
        }

        if (dto.getTipValor() == null || dto.getTipValor().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        // el tipo 9 aplica el importe el resto de tipos que tienen bolsa no lo hacen
        if (dto.getTipValor().getIndBolsa() != null && dto.getTipValor().getIndBolsa().intValue() == 1 && dto.getTipValor().getId().longValue() != 9) {
            dto.setImpDescuento(0d);
        }

        if (dto.getBolsa() != null && dto.getBolsa().getId() == null) {
            if ((dto.getBolsa().getNumMinutos() != null && dto.getBolsa().getNumMinutos().longValue() > 0)
                    || (dto.getBolsa().getImpConsumoMinimo() != null && dto.getBolsa().getImpConsumoMinimo().doubleValue() > 0)) {
                bolsasMKRABusiness.create(dto.getBolsa());
            }
        }
    }

    @Override
    public List<String> obtenerPrefijos() throws BusinessException {
        try {
            return getDao().obtenerPrefijos();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the bolsasMKRABusiness
     */
    public IBolsasMKRABusiness getBolsasMKRABusiness() {
        return bolsasMKRABusiness;
    }

    /**
     * @param bolsasMKRABusiness
     *            the bolsasMKRABusiness to set
     */
    public void setBolsasMKRABusiness(IBolsasMKRABusiness bolsasMKRABusiness) {
        this.bolsasMKRABusiness = bolsasMKRABusiness;
    }

}