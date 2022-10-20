package es.gossan.gosbilling.integracion.telefonia;

import java.util.Date;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.CambioTarifaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.DocumentoTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;

public interface IAireBusiness {

    ErrorDTO createUser(ClienteCCDTO dto, Date birthdate, String documento, String nameDoc, String tipoCliente, String consentimientoSelect)
            throws BusinessException;

    ErrorDTO modifyUser(ClienteCCDTO dto) throws BusinessException;

    ClienteCCDTO buscarCliente(ClienteCCDTO dto) throws BusinessException;

    List<CodDescDTO> obtenerTipoCliente() throws BusinessException;

    List<CodDescDTO> obtenerConsentimientos() throws BusinessException;

    List<CodDescDTO> obtenerModalidadContrato() throws BusinessException;

    List<TarifaTelefoniaDTO> obtenerTarifas() throws BusinessException;

    ErrorDTO altaLinea(LineaTelefonicaDTO linea) throws BusinessException;

    LineaTelefonicaDTO consultaLinea(AbonadosCCDTO dto) throws BusinessException;

    void canclearSolicitud(AbonadosCCDTO ab) throws BusinessException;

    List<BonoDTO> obtenerBonos(BonoDTO filtro) throws BusinessException;

    void actualizarLinea(LineaTelefonicaDTO linea) throws BusinessException;

    List<CodDescDTO> obtenerReservaTelefonos() throws BusinessException;

    DocumentoTelefoniaDTO descargaDocumento(DocumentoTelefoniaDTO dto) throws BusinessException;

    ErrorDTO subirDocumento(DocumentoTelefoniaDTO dto) throws BusinessException;

    ErrorDTO setTarifas(CambioTarifaDTO dto) throws BusinessException;
}
