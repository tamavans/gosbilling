package es.gossan.gosbilling.integracion.telefonia;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.services.dto.telefonia.fijo.AltaLineaFijaAireDTO;
import es.gossan.services.dto.telefonia.fijo.ConsultaPortabilidadDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;

public interface IAireFijoBusiness {

    List<CodDescDTO> obtenerEstadosPortabilidad();

    List<CodDescDTO> obtenerTarifas();

    List<CodDescDTO> obtenerTiposClientes();

    List<CodDescDTO> obtenerTiposPortabilidad();

    List<CodDescDTO> obtenerTiposDocumento();

    List<ConsultaPortabilidadDTO> buscarPortabilidades(String estado) throws BusinessException;

    ErrorDTO altaLineaFijoPortabilidad(AltaLineaFijaAireDTO dto) throws BusinessException;
}
