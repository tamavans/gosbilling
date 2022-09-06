package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.context.annotation.Scope;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.bean.CambiarAbonadoClienteBean;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.lucene.bean.GosLuCliente;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

@Scope("view")
public class AsignadorArticulosClientesBean extends BasicBean {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -5192447092465144671L;
    private static Logger logger = Logger.getLogger(CambiarAbonadoClienteBean.class);

    private IGosLuceneBusiness gosLuceneBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private GosLuceneDataDTO clienteGosLucene;
    private List<AbonadosCCDTO> abonados;
    private AbonadosCCDTO abonado;
    private Long codigoArticulo;
    private IVArticulosCCDTO articulo;
    private Double unidades;
    private Date fechaInstalacion;
    private IVStocksAtributosCCDTO stocksAtributos;
    private List<IVAlmacenCCDTO> almacenes;
    private IVAlmacenCCDTO almacen;

    @Override
    public void init() {
        ParamGSDTO vParam;
        List<GosLuceneDataDTO> vList = null;
        GosLuceneQueryDTO vLuceneQueryDto = new GosLuceneQueryDTO();

        try {
            abonado = new AbonadosCCDTO();
            articulo = new IVArticulosCCDTO();
            unidades = null;
            fechaInstalacion = new Date();

            vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASIGNADOR_ARTICULOS_CLIENTES_CLIENTE_DEFAULT);

            if (vParam == null || StringUtils.isBlank(vParam.getValor())) {
                clienteGosLucene = null;
            } else {
                vLuceneQueryDto.setQueryString(vParam.getValor().trim());

                vList = gosLuceneBusiness.search(vLuceneQueryDto, new String[] { GosLuCliente.COD_CLIENTE.getValue() });

                if (!vList.isEmpty()) {
                    clienteGosLucene = new GosLuceneDataDTO();
                    clienteGosLucene.setCliente(vList.get(0).getCliente());
                    cargaAbonados(null);
                }
            }

            almacenes = ivAlmacenCCBusiness.findAll(new IVAlmacenCCDTO());

            vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASIGNADOR_ARTICULOS_CLIENTES_ALMACEN_DEFAULT);

            if (vParam == null || StringUtils.isBlank(vParam.getValor())) {
                almacen = new IVAlmacenCCDTO();
            } else {
                almacen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(Long.parseLong(vParam.getValor())));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public List<IVStocksAtributosCCDTO> completeReferencia(String pQuery) {
        List<IVStocksAtributosCCDTO> vList = null;
        IVStocksAtributosCCDTO vIVStocksAtributosCCDTO;
        IVStocksCCDTO vIVStocksCCDTO;

        vIVStocksCCDTO = new IVStocksCCDTO();
        vIVStocksCCDTO.setArticulo(articulo);
        vIVStocksCCDTO.setAlmacen(almacen);

        vIVStocksAtributosCCDTO = new IVStocksAtributosCCDTO();
        vIVStocksAtributosCCDTO.setStock(vIVStocksCCDTO);
        vIVStocksAtributosCCDTO.setTxtAtributo("%" + pQuery + "%");
        vIVStocksAtributosCCDTO.setLibres(true);
        vIVStocksAtributosCCDTO.setCodAtributo(1l);

        try {
            vList = ivStocksAtributosCCBusiness.findReferencia(vIVStocksAtributosCCDTO);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        return vList;
    }

    public List<IVArticulosCCDTO> completeArticulo(String pQuery) {
        List<IVArticulosCCDTO> vList = null;
        IVArticulosCCDTO vArticulo = null;

        vArticulo = new IVArticulosCCDTO();
        vArticulo.setName("%" + pQuery.trim().replace(" ", "%") + "%");

        try {
            vList = ivArticulosCCBusiness.findArticuloMarcaModelo(vArticulo);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            vList = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        return vList;
    }

    public List<GosLuceneDataDTO> completeCliente(String pQuery) {
        List<GosLuceneDataDTO> vList = null;
        GosLuceneQueryDTO vLuceneQueryDto = new GosLuceneQueryDTO();

        if (!StringUtils.isEmpty(pQuery)) {

            vLuceneQueryDto.setQueryString(pQuery.trim());

            try {
                vList = gosLuceneBusiness.search(vLuceneQueryDto, new String[] { GosLuCliente.COD_CLIENTE.getValue(), GosLuCliente.NOMBRE.getValue(),
                        GosLuCliente.PRIMER_APELLIDO.getValue(), GosLuCliente.SEGUNDO_APELLIDO.getValue() });
            } catch (RuleException e) {
                vList = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                vList = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return vList;
    }

    public void almacenChanged(ValueChangeEvent e) {
        codigoArticulo = null;
        articulo = null;
        unidades = null;
        stocksAtributos = null;
    }

    public void buscarArticulo(AjaxBehaviorEvent pEvent) {
        try {
            if (codigoArticulo != null) {
                articulo = ivArticulosCCBusiness.findById(new IVArticulosCCDTO(codigoArticulo));

                if (articulo.getNumAtributos() != null && articulo.getNumAtributos() == 0) {
                    unidades = null;
                } else {
                    unidades = 1d;
                }
            } else {
                articulo = null;
                unidades = null;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cargaAbonados(AjaxBehaviorEvent pEvent) {
        AbonadosCCDTO vAbonado;

        vAbonado = new AbonadosCCDTO();
        vAbonado.setFiltroFechaAltaBaja(3); // Nos quedamos con los abonados que están de alta
        vAbonado.setCliente(clienteGosLucene.getCliente());

        try {
            abonados = abonadosCCBusiness.findFineGranular(vAbonado, false);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cargaCodigoArticulo(AjaxBehaviorEvent pEvent) {
        if (articulo != null) {
            codigoArticulo = articulo.getId();

            if (articulo.getNumAtributos() != null && articulo.getNumAtributos() == 0) {
                unidades = null;
            } else {
                unidades = 1d;
            }
        } else {
            codigoArticulo = null;
            unidades = null;
        }
    }

    public void guardar() {
        AbonadoArticuloCCDTO vAbonadoArticuloCCDTO;
        IVStocksCCDTO vIVStocksCCDTO;

        try {

            if (abonado == null || abonado.getId() == null || abonado.getId() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASIGNADOR_ARTICULOS_CLIENTES_ABONADO_OBLIGATORIO));
            }

            if (almacen == null || almacen.getId() == null || almacen.getId() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASIGNADOR_ARTICULOS_CLIENTES_ALMACEN_OBLIGATORIO));
            }

            if (articulo == null || articulo.getId() == null || articulo.getId() == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASIGNADOR_ARTICULOS_CLIENTES_ARTICULO_OBLIGATORIO));
            }

            if (unidades == null || unidades == 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASIGNADOR_ARTICULOS_CLIENTES_UNIDADES_OBLIGATORIO));
            }

            if (articulo.getNumAtributos() != null && articulo.getNumAtributos() > 0 && (stocksAtributos == null
                    || stocksAtributos.getTxtAtributo() == null || StringUtils.isBlank(stocksAtributos.getTxtAtributo()))) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASIGNADOR_ARTICULOS_CLIENTES_REFERENCIA_OBLIGATORIO));
            }

            List<AbonadoArticuloCCDTO> vAbonadosArticulos;

            vAbonadoArticuloCCDTO = new AbonadoArticuloCCDTO();
            vAbonadoArticuloCCDTO.setAbonado(abonado);
            vAbonadoArticuloCCDTO.setCodAlmacen(almacen.getId());
            vAbonadoArticuloCCDTO.setArticulo(articulo);
            vAbonadoArticuloCCDTO.setNumUnidades(unidades);
            vAbonadoArticuloCCDTO.setFecInst(fechaInstalacion);

            if (articulo.getNumAtributos() != null && articulo.getNumAtributos() > 0) {
                vIVStocksCCDTO = new IVStocksCCDTO();
                vIVStocksCCDTO.setAlmacen(almacen);
                vIVStocksCCDTO.setArticulo(articulo);
                stocksAtributos.setStock(vIVStocksCCDTO);

                vAbonadoArticuloCCDTO.setRefArticulo(stocksAtributos.getTxtAtributo());
                vAbonadoArticuloCCDTO.setEquipo(stocksAtributos);
            }

            vAbonadosArticulos = new ArrayList<AbonadoArticuloCCDTO>();
            vAbonadosArticulos.add(vAbonadoArticuloCCDTO);

            abonado.setCliente(clienteGosLucene.getCliente());
            abonado.setArticulos(vAbonadosArticulos);

            abonadosCCBusiness.asignarArticulosAbonado(abonado);
            /*
             * Restablezco los valores para permitir una una entrada de datos sin recargar la página
             */
            codigoArticulo = null;
            articulo = new IVArticulosCCDTO();
            unidades = 1d;
            stocksAtributos = new IVStocksAtributosCCDTO();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public final IGosLuceneBusiness getGosLuceneBusiness() {
        return gosLuceneBusiness;
    }

    public final void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    public final IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public final void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public final List<AbonadosCCDTO> getAbonados() {
        return abonados;
    }

    public final AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public final void setAbonados(List<AbonadosCCDTO> abonados) {
        this.abonados = abonados;
    }

    public final void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public final IVArticulosCCDTO getArticulo() {
        return articulo;
    }

    public final void setArticulo(IVArticulosCCDTO articulo) {
        this.articulo = articulo;
    }

    public final IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public final Double getUnidades() {
        return unidades;
    }

    public final void setUnidades(Double unidades) {
        this.unidades = unidades;
    }

    public Date getFechaInstalacion() {
        return fechaInstalacion;
    }

    public void setFechaInstalacion(Date fechaInstalacion) {
        this.fechaInstalacion = fechaInstalacion;
    }

    public final IVStocksAtributosCCDTO getStocksAtributos() {
        return stocksAtributos;
    }

    public final void setStocksAtributos(IVStocksAtributosCCDTO stocksAtributos) {
        this.stocksAtributos = stocksAtributos;
    }

    public final GosLuceneDataDTO getClienteGosLucene() {
        return clienteGosLucene;
    }

    public final void setClienteGosLucene(GosLuceneDataDTO clienteGosLucene) {
        this.clienteGosLucene = clienteGosLucene;
    }

    public final IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    public final void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    public IIVAlmacenCCBusiness getIvAlmacenCCBusiness() {
        return ivAlmacenCCBusiness;
    }

    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    public List<IVAlmacenCCDTO> getAlmacenes() {
        return almacenes;
    }

    public void setAlmacenes(List<IVAlmacenCCDTO> almacenes) {
        this.almacenes = almacenes;
    }

    public IVAlmacenCCDTO getAlmacen() {
        return almacen;
    }

    public void setAlmacen(IVAlmacenCCDTO almacen) {
        this.almacen = almacen;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final Long getCodigoArticulo() {
        return codigoArticulo;
    }

    public final void setCodigoArticulo(Long codigoArticulo) {
        this.codigoArticulo = codigoArticulo;
    }
}
