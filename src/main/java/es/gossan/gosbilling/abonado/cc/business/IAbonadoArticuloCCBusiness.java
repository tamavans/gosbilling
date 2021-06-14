package es.gossan.gosbilling.abonado.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoArticuloCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadoArticuloCCBusiness extends IBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper> {

    void actualizarProcesoEnvio(AbonadoArticuloCCDTO abonado) throws BusinessException;

    List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException;

    List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException;
}