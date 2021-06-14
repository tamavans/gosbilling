package es.gossan.gosbilling.abonado.cc.business;

import java.util.Date;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.PenalizacionAbonadoCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPenalizacionAbonadoCCBusiness extends IBasicBusiness<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper> {

    boolean exists(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException;

    Double calcularImportePenalizacion(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException;

    Double calcularImportePenalizacionSinImpuestos(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException;

    Date calcularFechaFinPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

    Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto, Date fecha) throws BusinessException;

    Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

    Long diasTotalesPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

}