package es.gossan.gosbilling.llamadas.ra.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.AnomaliaRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.AnomaliaRAMapper;

public class AnomaliaRABusiness extends AdapterBasicBusiness<AnomaliaRADTO, AnomaliaRAMapper> implements IAnomaliaRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 142673854653136317L;

    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private ILlamadaRABusiness llamadaRABusiness;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void crearAnomaliaCliente(AnomaliaRADTO dto) throws BusinessException {
        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el parametro codigo de cliente");
        }
        try {
            this.getDao().crearAnomaliaCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void prepararRetasa(AnomaliaRADTO dto) throws BusinessException {

        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el parametro codigo de cliente");
        }

        try {
            // no retasan tipso de llamadas entre 10 y 19 incluidos
            crearAnomaliaCliente(dto);

            LlamadaRADTO llamada = new LlamadaRADTO();
            llamada.setCodCliente(dto.getCodCliente());
            llamada.setCodCarrier(dto.getCodCarrier());
            llamadaRABusiness.delete(llamada);
            llamada = null;

            AcumuladoRADTO acumulado = new AcumuladoRADTO();
            acumulado.setCodCliente(dto.getCodCliente());
            acumulado.setCodOperador(dto.getCodCarrier());
            acumuladoRABusiness.delete(acumulado);
            acumulado = null;

            BolsasMinutosRADTO bolsa = new BolsasMinutosRADTO();
            bolsa.setCodCliente(dto.getCodCliente());
            bolsasMinutosRABusiness.delete(bolsa);
            bolsa = null;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public int prepararRetasaPorBloques(AnomaliaRADTO dto) throws BusinessException {
        try {
            return this.getDao().prepararRetasaPorBloques(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AnomaliaRADTO> obtenerCarriers(AnomaliaRADTO dto) throws BusinessException {
        try {
            // select DISTINCT(COD_CARRIER) AS COD_CARRIER from RA_ANOMALIA;
            return this.getDao().obtenerCarriers(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Date findIniLlamada(AnomaliaRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumMovil1())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long consultaTotalAnomalias(AnomaliaRADTO dto) throws BusinessException {
        try {
            return getDao().consultaTotalAnomalias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return getDao().consultaAgrupadaAnomalias(new AnomaliaRADTO());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the bolsasMinutosRABusiness
     */
    public IBolsasMinutosRABusiness getBolsasMinutosRABusiness() {
        return bolsasMinutosRABusiness;
    }

    /**
     * @param bolsasMinutosRABusiness
     *            the bolsasMinutosRABusiness to set
     */
    public void setBolsasMinutosRABusiness(IBolsasMinutosRABusiness bolsasMinutosRABusiness) {
        this.bolsasMinutosRABusiness = bolsasMinutosRABusiness;
    }

    /**
     * @return the acumuladoRABusiness
     */
    public IAcumuladoRABusiness getAcumuladoRABusiness() {
        return acumuladoRABusiness;
    }

    /**
     * @param acumuladoRABusiness
     *            the acumuladoRABusiness to set
     */
    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    /**
     * @return the llamadaRABusiness
     */
    public ILlamadaRABusiness getLlamadaRABusiness() {
        return llamadaRABusiness;
    }

    /**
     * @param llamadaRABusiness
     *            the llamadaRABusiness to set
     */
    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }
}