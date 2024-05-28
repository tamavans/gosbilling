package es.gossan.gosbilling.tarificacion.ra.business;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.Constantes;
import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestPlanTarifario;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.llamadas.ra.business.ICarrierRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CarrierRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.VigenciaImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.PlanTarifRAMapper;

public class PlanTarifRABusiness extends AdapterBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> implements IPlanTarifRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4651888488893899951L;

    private ICarrierRABusiness carrierRABusiness;
    private IAsigImportesRABusiness asigImportesRABusiness;
    private IVigenciaImportesRABusiness vigenciaImportesRABusiness;

    // Exportación a excel
    private IExcelFacade excelFacade;

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(PlanTarifRADTO dto) throws RuleException, BusinessException {
        if (dto.getCodPlantarif() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public InputStream exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException {
        String[] listCodigos = null;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter pwriter = new PrintWriter(baos);
        InputStream is = null;
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        DecimalFormat df = new DecimalFormat("#,###,##0.0000");
        // TODO: Pendiente verificar si sCodTipTarifa realmente es indTarificacion???

        if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }
        Long tipo = null;
        if (dto.getIndTarificacion() != null) {
            tipo = dto.getIndTarificacion().longValue();
        }

        if (tipo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() == null) {
            try {
                dto = getDao().getById(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
            // Venta sobre carrier
            List<CarrierRADTO> list;
            try {
                list = carrierRABusiness.findAll(null);
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (list != null && !list.isEmpty()) {
                listCodigos = new String[list.size()];
                for (int x = 0, max = listCodigos.length; x < max; x++) {
                    listCodigos[x] = String.valueOf(list.get(x).getId());
                }
            }
        } else {
            listCodigos = new String[] { dto.getCodPlantarif() };
        }

        if (listCodigos != null) {
            AsigImportesRADTO asignacion = new AsigImportesRADTO();
            try {
                asignacion.setCodTipImporte(tipo);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();

            for (String codigo : listCodigos) {
                List<AsigImportesRADTO> list = null;
                Date fecha = null;

                asignacion.setPlantarif(new PlanTarifRADTO(codigo));
                asignacion.setFiltrarTipoLlamada(false);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        volcarDatos(pwriter, codigo, item, fecha, sdf, df);
                    }
                }

                asignacion.setFiltrarTipoLlamada(true);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        volcarDatos(pwriter, codigo, item, fecha, sdf, df);
                    }
                }
            }

            // transformamos en inputstream, todo lo escrito con pwriter
            if (baos != null) {
                is = new ByteArrayInputStream(baos.toByteArray());
            }
        }

        return is;
    }

    private void volcarDatos(PrintWriter pwriter, String codigo, AsigImportesRADTO importe, Date vigencia, SimpleDateFormat sdf, DecimalFormat df) {
        // salida.println(sCodigos[i]+";"+rs.getString("COD_TIPLLAMADA")+";"+rs.getString("COD_TARIFA")+";"+sTXTDesc[i]+"
        // "+rs.getString("DES_TARIFA")+";"+rs.getString("COD_FRANHORASOC")+";"+rs.getString("DES_FRANHORASOC")+";"+sFecha+";"+cDec.format(rs.getDouble("IMP_FRACCION"))+";"+cDec.format(rs.getDouble("NUM_PORCENT_VENTA"))+";"+";"+";"+";"+rs.getInt("COD_VIGENCIA")+";"+
        // rs.getInt("COD_TIP_IMPORTE")+";");
        pwriter.println(codigo + ";" + String.valueOf(importe.getTipollamada().getId()) + ";" + importe.getPlantarif().getCodPlantarif() + "; ;"
                + String.valueOf(importe.getFranHorariaAsociada().getId()) + ";" + importe.getFranHorariaAsociada().getName() + ";"
                + (vigencia != null ? sdf.format(vigencia) : "") + ";" + (importe.getImpFraccion() != null ? df.format(importe.getImpFraccion()) : "")
                + ";" + (importe.getNumPorcentVenta() != null ? df.format(importe.getNumPorcentVenta()) : "") + ";" + ";" + ";" + ";"
                + String.valueOf(importe.getCodVigencia()) + ";" + String.valueOf(importe.getCodTipImporte()) + ";");
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public InputStream exportarPlanTarifarioEXCEL(PlanTarifRADTO dto) throws BusinessException {
        String[] listCodigos = null;
        RequestPlanTarifario request = new RequestPlanTarifario();
        request.setList(new ArrayList<RequestPlanTarifario.PlanTarifExcel>());

        if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }
        Long tipo = null;
        if (dto.getIndTarificacion() != null) {
            tipo = dto.getIndTarificacion().longValue();
        }

        if (tipo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() == null) {
            try {
                dto = getDao().getById(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
            // Venta sobre carrier
            List<CarrierRADTO> list;
            try {
                list = carrierRABusiness.findAll(null);
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (list != null && !list.isEmpty()) {
                listCodigos = new String[list.size()];
                for (int x = 0, max = listCodigos.length; x < max; x++) {
                    listCodigos[x] = String.valueOf(list.get(x).getId());
                }
            }
        } else {
            listCodigos = new String[] { dto.getCodPlantarif() };
        }

        if (listCodigos != null) {
            AsigImportesRADTO asignacion = new AsigImportesRADTO();
            try {
                asignacion.setCodTipImporte(tipo);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();

            for (String codigo : listCodigos) {
                List<AsigImportesRADTO> list = null;
                Date fecha = null;

                asignacion.setPlantarif(new PlanTarifRADTO(codigo));
                asignacion.setFiltrarTipoLlamada(false);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        request.getList().add(request.crearItem(codigo, item, fecha));
                    }
                }

                asignacion.setFiltrarTipoLlamada(true);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        request.getList().add(request.crearItem(codigo, item, fecha));
                    }
                }
            }

        }

        // pasar a excel...
        try {
            request.setTipo(TipoParser.EXPORTAR_PLAN_TARIFARIO);
            return excelFacade.exportarExcel(request).getStream();
        } catch (ExcelException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the carrierRABusiness
     */
    public ICarrierRABusiness getCarrierRABusiness() {
        return carrierRABusiness;
    }

    /**
     * @param carrierRABusiness
     *            the carrierRABusiness to set
     */
    public void setCarrierRABusiness(ICarrierRABusiness carrierRABusiness) {
        this.carrierRABusiness = carrierRABusiness;
    }

    /**
     * @return the asigImportesRABusiness
     */
    public IAsigImportesRABusiness getAsigImportesRABusiness() {
        return asigImportesRABusiness;
    }

    /**
     * @param asigImportesRABusiness
     *            the asigImportesRABusiness to set
     */
    public void setAsigImportesRABusiness(IAsigImportesRABusiness asigImportesRABusiness) {
        this.asigImportesRABusiness = asigImportesRABusiness;
    }

    /**
     * @return the vigenciaImportesRABusiness
     */
    public IVigenciaImportesRABusiness getVigenciaImportesRABusiness() {
        return vigenciaImportesRABusiness;
    }

    /**
     * @param vigenciaImportesRABusiness
     *            the vigenciaImportesRABusiness to set
     */
    public void setVigenciaImportesRABusiness(IVigenciaImportesRABusiness vigenciaImportesRABusiness) {
        this.vigenciaImportesRABusiness = vigenciaImportesRABusiness;
    }

    /**
     * @return the excelFacade
     */
    public IExcelFacade getExcelFacade() {
        return excelFacade;
    }

    /**
     * @param excelFacade
     *            the excelFacade to set
     */
    public void setExcelFacade(IExcelFacade excelFacade) {
        this.excelFacade = excelFacade;
    }
}