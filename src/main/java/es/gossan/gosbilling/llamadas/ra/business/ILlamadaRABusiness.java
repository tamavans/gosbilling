package es.gossan.gosbilling.llamadas.ra.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILlamadaRABusiness extends IBasicBusiness<LlamadaRADTO, LlamadaRAMapper> {
    // sysdate - DIAS_MES_CuRSOS
    public static final int DIAS_MES_CURSO = -2;

    void cambiarAbonadoCliente(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> legacySearch(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> numLlamadasPorCarrierMesCurso() throws BusinessException;

    List<LlamadaRADTO> minNumLlamadasPorCarrierMesAnterior() throws BusinessException;
}