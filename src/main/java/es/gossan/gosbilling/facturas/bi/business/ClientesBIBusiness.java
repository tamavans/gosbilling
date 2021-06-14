package es.gossan.gosbilling.facturas.bi.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ClientesBIMapper;

public class ClientesBIBusiness extends AdapterBasicBusiness<ClientesBIDTO, ClientesBIMapper> implements IClientesBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2992740012753125913L;

    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void marcarClienteNoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecDesde() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            getDao().actualizarPeriodoANoFacturado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(ClientesBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        try {
            Long numP = getDao().contarPeriodosNofacturados(dto);
            // si no hay versiones sin facturar del cliente en bi se crean.
            if (numP == null || numP.longValue() == 0) {
                PeriodosBIDTO periodo = new PeriodosBIDTO();
                periodo.setCodCliente(dto.getId());
                periodo = periodosBIBusiness.obtenerSiguientePeriodoCliente(periodo);

                if (periodo != null) {
                    dto.setCodPeriodo(periodo.getId());
                    dto.setFecDesde(periodo.getFecDesde());
                    dto.setFecHasta(periodo.getFecHasta());
                    getDao().duplicarCliente(dto);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateDir(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtCalle()) || StringUtils.isBlank(dto.getCodPostal()) || dto.getLocalidad() == null
                || dto.getLocalidad().getId() == null || dto.getLocalidad().getProvinciaGEDTO() == null
                || dto.getLocalidad().getProvinciaGEDTO().getId() == null || dto.getLocalidad().getPaisGEDTO() == null
                || dto.getLocalidad().getPaisGEDTO().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.name(), "Faltan Parametros");
        }
        try {
            getDao().updateDir(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bajaCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecBaja() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            Long codPeriodo = getDao().obtenerPeriodoCliente(dto);
            if (codPeriodo != null) {
                dto.setCodPeriodo(codPeriodo);
                getDao().actualizarActuacionEnBaja(dto);
                getDao().bajaCliente(dto);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta código de periodo");
            }
        } catch (SQLException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } catch (GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void duplicarCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getFecDesde() == null || dto.getFecHasta() == null || dto.getCiclo() == null
                || dto.getCiclo().getId() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros duplicar cliente");
        }
        try {
            getDao().duplicarCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @param dto
     *            obligatorio informar codcliente, fec_desde, codciclo,
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void generarPeriodosClienteAltaAbonado(ClientesBIDTO dto) throws BusinessException {
        // duplicar cliente para el periodo de instalación
        PeriodosBIDTO filtro = new PeriodosBIDTO();
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(dto.getFecDesde());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        añadirPeriodoBICliente(dto, filtro);

        // duplicamos para dos periodos anteriores
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(dto.getFecDesde());
        gc.add(GregorianCalendar.MONTH, -1);
        filtro = new PeriodosBIDTO();
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(gc.getTime());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        añadirPeriodoBICliente(dto, filtro);

        filtro = new PeriodosBIDTO();
        gc.setTime(dto.getFecDesde());
        gc.add(GregorianCalendar.MONTH, -2);
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(gc.getTime());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        añadirPeriodoBICliente(dto, filtro);

        // crear los periodos hasta el actual
        filtro = new PeriodosBIDTO();
        filtro.setCodCiclo(dto.getCiclo().getId());
        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
        if (periodos != null && periodos.size() == 1) {
            Date maxDate = periodos.get(0).getFecHasta();

            gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(GregorianCalendar.MONTH, 1);
            while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                añadirPeriodoBICliente(dto, filtro);
                gc.add(GregorianCalendar.MONTH, 1);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void generarPeriodosClienteCambioAbonado(ClientesBIDTO dto) throws BusinessException {
        // duplicar cliente para el periodo de instalación
        PeriodosBIDTO filtro = new PeriodosBIDTO();
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(dto.getFecDesde());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        añadirPeriodoBICliente(dto, filtro);

        // crear los periodos hasta el actual
        filtro = new PeriodosBIDTO();
        filtro.setCodCiclo(dto.getCiclo().getId());
        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
        if (periodos != null && periodos.size() == 1) {
            Date maxDate = periodos.get(0).getFecHasta();

            GregorianCalendar gc = new GregorianCalendar();
            gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(GregorianCalendar.MONTH, 1);
            while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                añadirPeriodoBICliente(dto, filtro);
                gc.add(GregorianCalendar.MONTH, 1);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros consulta bi cliente");
        }
        try {
            return getDao().comprobarClientePeriodoFacturado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @param dto
     * @param filtro
     * @throws BusinessException
     */
    private void añadirPeriodoBICliente(ClientesBIDTO dto, PeriodosBIDTO filtro) throws BusinessException {

        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodosClienteFecDesde(filtro);
        filtro = null;

        if (periodos != null && !periodos.isEmpty()) {
            ClientesBIDTO bicli = new ClientesBIDTO();
            bicli.setId(dto.getCodCliente());
            bicli.setCiclo(dto.getCiclo());
            for (PeriodosBIDTO item : periodos) {
                bicli.setFecDesde(item.getFecDesde());
                bicli.setFecHasta(item.getFecHasta());
                bicli.setCodPeriodo(item.getId());
                this.duplicarCliente(bicli);
            }
        }
        periodos = null;
    }

    public boolean estaFacturadoElPeriodoActual(ClienteCCDTO dto) throws BusinessException {

        if (dto.getId() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Es obligatorio id y ciclo");

        // obtener periodo actual para el cliente
        List<PeriodosBIDTO> list = periodosBIBusiness.obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(dto.getCiclo().getId()));

        if (list != null && !list.isEmpty()) {
            PeriodosBIDTO periodo = list.get(0);
            try {
                List<ClientesBIDTO> periodosClientes = getDao().find(new ClientesBIDTO(dto.getId()).setCodPeriodoObject(periodo.getId()));
                if (periodosClientes != null && !periodosClientes.isEmpty()) {
                    for (ClientesBIDTO bic : periodosClientes) {
                        if (bic.getCiclo() != null && bic.getCiclo().getId() != null && bic.getCiclo().getId().equals(dto.getCiclo().getId())) {
                            return bic.getIndFacturado() != null && bic.getIndFacturado().intValue() > 0;
                        }
                    }
                }
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

        }

        return false;
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

}