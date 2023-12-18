package es.gossan.gosbilling.abonado.cc.business;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoPaqueteRelacionados;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadosCCBusiness extends IBasicBusiness<AbonadosCCDTO, AbonadosCCMapper> {

    static final Long LIMIT_SEARCH_BY_CUSTOMER = 20l;

    List<AbonadosCCDTO> findFineGranular(AbonadosCCDTO criteria, boolean showDescTarif) throws BusinessException, RuleException;

    /**
     * devuelve el número de versiones posteriores a la fecha de baja
     * 
     * @param dto
     *            obligatorio informar id y fecBaja
     * @return
     */
    Long consultaVersionesAbonadoPostFecBaja(AbonadosCCDTO dto) throws BusinessException;

    /**
     * aplica la baja al abonado y a los servicios dejando constancia de las tablas cc_log y en qe_operaciones; las versionesa futuro del abonado
     * serán eliminadas.
     * 
     * @param dto
     *            será obligatorio el codigo del abonado, la fecha de baja y abonado observacioesn
     * @throws BusinessException
     * @throws RuleException
     */
    void bajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException;

    /**
     * Consulta si el abonado esta activo en la fecha baja indicada. Pueno no existir, estar ya de baja, etc... Si se da el caso dev null en otro caso
     * dev el cod sec del abonado.
     * 
     * @param dto
     *            id del abonado obligatorio y fec_baja.
     * @return null si no está vigente, entero positivo en otro caso.
     * @throws BusinessException
     *             error interno, falta de parametros, etc...
     */
    Long consultaAbonadoVigenteFecBaja(AbonadosCCDTO dto) throws BusinessException;

    /**
     * Anula la baja del abonado, recuperando sus servicios e información de la operación en qe_operaciones.
     * 
     * @param dto
     *            id y codsec será obligatorios
     * @throws BusinessException
     */
    void anularBajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException;

    /**
     * permite rehabilitar un abonado.
     * 
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     *             en caso de no cumplir con los permisos.
     */
    void rehabilitarAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException;

    /**
     * DEvuelve el historico de abonados cod_abonado, sec, fec desde y hasta.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<AbonadosCCDTO> obtenerHistoricoAbonado(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> obtenerAbonadosCombo(AbonadosCCDTO dto) throws BusinessException;

    Double costeTotalPaqueteContratado(AbonadosCCDTO dto) throws BusinessException;

    Double costeTotalPaqueteContratado(AbonadosCCDTO dto, CosteTotalPaqueteContratadoConsultaEnum costeTotalPaqueteContratadoConsulta)
            throws BusinessException;

    boolean existeTxtTerminal(AbonadosCCDTO dto) throws BusinessException;

    Long consultaSecEnBIAbonado(AbonadosCCDTO dto) throws BusinessException;

    Date obtenerFecDesdeInicial(AbonadosCCDTO dto) throws BusinessException;

    Long obtenerCodPassToken(AbonadosCCDTO dto) throws BusinessException;

    void modificarArticulosAbonados(AbonadosCCDTO dto) throws BusinessException, RuleException;

    List<AbonadosCCDTO> obtenerAbonadosPlantarifario(AbonadosCCDTO dto) throws BusinessException;

    List<Long> obtenerTodoServiciosOpcionales(AbonadosCCDTO dto) throws BusinessException;

    void actualizarAboandoIPTV(AbonadosCCDTO dto) throws BusinessException;

    void asignarArticulosAbonado(AbonadosCCDTO pAbonado) throws RuleException, BusinessException;

    /**
     * Realizada un findFineGranular y devuelve directamente los datos obtenidos del base de datos.
     */
    List<AbonadosCCDTO> threadFindGranular(AbonadosCCDTO criteria) throws BusinessException;

    AbonadosCCDTO getMinimalById(AbonadosCCDTO dto) throws BusinessException;

    List<String> descuentosAbonado(AbonadosCCDTO dto) throws BusinessException;

    void desinstalar(AbonadosCCDTO dto) throws BusinessException, RuleException;

    List<String> obtenerAbonadosTelefonos(AbonadosCCDTO dto) throws BusinessException;

    Long obtenerCodSec(AbonadosCCDTO dto) throws BusinessException;

    Long obtenerCliente(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> getChilds(AbonadosCCDTO dto) throws BusinessException;

    void lockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException;

    void unLockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException;

    List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(AbonadosCCDTO dto) throws BusinessException, RuleException;

    Optional<DomainDTO> obtenerDominio(AbonadosCCDTO dto) throws BusinessException;

    void updateMigraManual(AbonadosCCDTO dto) throws BusinessException;

    Long countSubscriberByCustomer(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> searchByCustomerAndTxtTerminal(AbonadosCCDTO dto) throws BusinessException;

}