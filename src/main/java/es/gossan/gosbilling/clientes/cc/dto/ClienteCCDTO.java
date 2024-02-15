package es.gossan.gosbilling.clientes.cc.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import jakarta.xml.bind.annotation.XmlTransient;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;
import es.gossan.gosbilling.ge.dto.TipoImpresionGEDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

public class ClienteCCDTO extends BasicDTO {

    private static final long serialVersionUID = 5084469883115805534L;
    private static final int MAX_INTENTOS_WEB = 5;

    /*
     * COD_CLIENTE --> super.id
     * 
     * pk super.id + codSec
     */

    private Long codSec;
    private Long codClienteP;
    private Date fecAlta;
    private Date fecBaja;
    private Date fecDesde;
    private Date fecHasta;
    private Integer indAlta;
    private Integer indActuacion;
    private Integer indFacturable;
    private String numDiasvenc; // En algunos clientes se utiliza para indicar una facturación en A o B
    private String txtNombre;
    private String txtApellido;
    private String txtLastApellido;
    private String txtNumformatopago;
    private String txtIndfiscal;
    private Integer indCensado;
    private Long codTipcliente; // 0 si no tiene hijos 1 si tiene hijos.
    private String txtNumtelf1;
    private String txtNumtelf2;
    private String txtDesctelf1;
    private String txtDesctelf2;
    private String txtNumfax;
    private String txtEmail;
    private String txtObservaciones;
    private String txtTitular;
    private String txtObsFactura;
    private String txtUsuarioWeb;
    private String txtPasswordWeb;
    private String repeatTxtPasswordWeb;
    private String passwordActual;
    private Integer indNumIntentosWeb;
    private Date fecNacimiento;
    private Integer indGenero;
    private Long codPassToken = null; // Para leer
    private Long codPassTokenSave = null; // Para actualizar
    private Long domain;
    private List<DireccionClienteCCDTO> direcciones;
    private TipoIdentificadorCCDTO tipoIdentificador;
    private FormaPagoCODTO formapago;
    private CATClienteDTO catCliente;
    private GRPImpresionDTO grpImpresion;
    private TipoImpresionGEDTO tipoImpresion;
    private AgrupacionesMKDTO agrupacion;
    private CiclosBIDTO ciclo;
    private CatImpositivaBIDTO catImpositiva;
    private List<ClienteAtributoCCDTO> atributos;
    private List<ClienteAtributoCCDTO> atributosEliminar;
    private List<IVStocksAtributosCCDTO> articulos;
    private NumSerieBIDTO numSerie;
    private List<AbonadosCCDTO> abonados;
    private List<AbonadoArticuloCCDTO> articulosAbonados;
    private PaisGEDTO nacionalidad;
    private String txtCalle;
    private String txtPostal;
    private Long codProv;
    private String localidad;
    private Long codLocalidad;
    private DireccionCCDTO direccion;
    private Integer tipoDireccion; // Filtro para seleccionar las de facturación = 2 en el buscador de cliente.
    private List<ViewFacturaBIDTO> facturas;
    private Long limiteResultados = null;
    private Double deuda;
    private Double cantidadAFavor;
    private Boolean tieneIncidencias = null;
    private Boolean tieneIncidenciasPendientes = null;
    private Boolean modoCodigoCliente; // False o null automático, true manual: el usuario informma el codigo
    private Boolean bloqueado;
    private Boolean activeFelix = null;
    private Long codAtributo = null; // Filtro para buscar por atributo.
    private String txtAtributo = null; // Filtro para buscar por atributo.
    private Long codPeriodo = null; // Código de periodo para el cambio de ciclo
    private boolean cicloModificado = false;
    private Integer filtrarAltaBaja = null; // Filtro que se usa en el buscador de clientes para indicar con 3 q solo altas fecbaja is null o solo
    private List<DomainDTO> listadoDominio;
    private Boolean tieneJerarquia = null;
    private List<AlarmasRADTO> alarmas = null;
    private Boolean historico = null;
    private Date fecHastaNumFormatoPago;
    private Boolean updated = null;

    public ClienteCCDTO() {

    }

    public ClienteCCDTO(Long idCliente) {
        setId(idCliente);
    }

    public ClienteCCDTO(Long idCliente, Long codSec) {
        setId(idCliente);
        setCodSec(codSec);
    }

    public ClienteCCDTO setTipoDireccionObject(Long tipoDireccion) {
        if (tipoDireccion != null)
            this.tipoDireccion = tipoDireccion.intValue();
        else
            this.tipoDireccion = null;
        return this;
    }

    public Optional<ClienteAtributoCCDTO> getAttribute(Long idAttribute) {
        if (this.atributos != null && !atributos.isEmpty())
            for (ClienteAtributoCCDTO attr : atributos)
                if (attr.getAtributo().getId().equals(idAttribute))
                    return Optional.of(attr);
        return Optional.empty();
    }

    @Override
    public boolean equals(Object obj) {
        ClienteCCDTO cliente = null;
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        cliente = this.getClass().cast(obj);

        if (UtilsEnum.instance.equalsObject(this.getId(), cliente.getId())) {
            if (UtilsEnum.instance.equalsObject(this.codSec, cliente.getCodSec())) {
                if (UtilsEnum.instance.equalsObject(this.codClienteP, cliente.getCodClienteP())) {
                    if (UtilsEnum.instance.equalsObject(this.fecAlta, cliente.getFecAlta())) {
                        if (UtilsEnum.instance.equalsObject(this.fecBaja, cliente.getFecBaja())) {
                            if ((UtilsEnum.instance.equalsObject(this.fecDesde, cliente.getFecDesde()))) {
                                if (UtilsEnum.instance.equalsObject(this.fecHasta, cliente.getFecHasta())) {
                                    if (UtilsEnum.instance.equalsObject(this.indAlta, cliente.getIndAlta())) {
                                        if (UtilsEnum.instance.equalsObject(this.indActuacion, cliente.getIndActuacion())) {
                                            if (UtilsEnum.instance.equalsObject(this.indFacturable, cliente.getIndFacturable())) {
                                                if (StringUtils.equals(this.numDiasvenc, cliente.getNumDiasvenc())) {
                                                    if (StringUtils.equals(this.getTxtNombre(), cliente.getTxtNombre())) {
                                                        if (StringUtils.equals(this.getTxtApellido(), cliente.getTxtApellido())) {
                                                            if (StringUtils.equals(this.getTxtLastApellido(), cliente.getTxtLastApellido())) {
                                                                if (StringUtils.equals(this.getTxtNumformatopago(), cliente.getTxtNumformatopago())) {
                                                                    if (UtilsEnum.instance.equalsObject(this.fecHastaNumFormatoPago,
                                                                            cliente.getFecHastaNumFormatoPago())) {
                                                                        if (StringUtils.equals(this.getTxtIndfiscal(), cliente.getTxtIndfiscal())) {
                                                                            if (UtilsEnum.instance.equalsObject(this.codTipcliente,
                                                                                    cliente.getCodTipcliente())) {
                                                                                if (StringUtils.equals(this.txtNumtelf1, cliente.getTxtNumtelf1())) {
                                                                                    if (StringUtils.equals(this.txtNumtelf2,
                                                                                            cliente.getTxtNumtelf2())) {
                                                                                        if (StringUtils.equals(this.txtNumfax,
                                                                                                cliente.getTxtNumfax())) {
                                                                                            if (StringUtils.equals(this.txtEmail,
                                                                                                    cliente.getTxtEmail())) {
                                                                                                if (StringUtils.equals(this.txtObservaciones,
                                                                                                        cliente.getTxtObservaciones())) {
                                                                                                    if (StringUtils.equals(this.txtTitular,
                                                                                                            cliente.getTxtTitular())) {
                                                                                                        if (StringUtils.equals(this.txtObsFactura,
                                                                                                                cliente.getTxtObsFactura())) {
                                                                                                            if (StringUtils.equals(this.txtUsuarioWeb,
                                                                                                                    cliente.getTxtUsuarioWeb())) {
                                                                                                                if (StringUtils.equals(
                                                                                                                        this.txtPasswordWeb,
                                                                                                                        cliente.getTxtPasswordWeb())) {
                                                                                                                    if (this.tipoIdentificador == cliente
                                                                                                                            .getTipoIdentificador()
                                                                                                                            || (this.tipoIdentificador != null
                                                                                                                                    && cliente
                                                                                                                                            .getTipoIdentificador() != null
                                                                                                                                    && UtilsEnum.instance
                                                                                                                                            .equalsObject(
                                                                                                                                                    this.tipoIdentificador
                                                                                                                                                            .getId(),
                                                                                                                                                    cliente.getTipoIdentificador()
                                                                                                                                                            .getId()))) {
                                                                                                                        if (this.formapago == cliente
                                                                                                                                .getFormapago()
                                                                                                                                || (this.formapago != null
                                                                                                                                        && cliente
                                                                                                                                                .getFormapago() != null
                                                                                                                                        && UtilsEnum.instance
                                                                                                                                                .equalsObject(
                                                                                                                                                        this.formapago
                                                                                                                                                                .getId(),
                                                                                                                                                        cliente.getFormapago()
                                                                                                                                                                .getId()))) {
                                                                                                                            if (this.catCliente == cliente
                                                                                                                                    .getCatCliente()
                                                                                                                                    || (this.catCliente != null
                                                                                                                                            && cliente
                                                                                                                                                    .getCatCliente() != null
                                                                                                                                            && UtilsEnum.instance
                                                                                                                                                    .equalsObject(
                                                                                                                                                            this.catCliente
                                                                                                                                                                    .getId(),
                                                                                                                                                            cliente.getCatCliente()
                                                                                                                                                                    .getId()))) {
                                                                                                                                if (this.grpImpresion == cliente
                                                                                                                                        .getGrpImpresion()
                                                                                                                                        || (this.grpImpresion != null
                                                                                                                                                && cliente
                                                                                                                                                        .getGrpImpresion() != null
                                                                                                                                                && UtilsEnum.instance
                                                                                                                                                        .equalsObject(
                                                                                                                                                                this.grpImpresion
                                                                                                                                                                        .getId(),
                                                                                                                                                                cliente.getGrpImpresion()
                                                                                                                                                                        .getId()))) {
                                                                                                                                    if (this.tipoImpresion == cliente.tipoImpresion
                                                                                                                                            || (this.tipoImpresion != null
                                                                                                                                                    && cliente
                                                                                                                                                            .getTipoImpresion() != null
                                                                                                                                                    && UtilsEnum.instance
                                                                                                                                                            .equalsObject(
                                                                                                                                                                    this.tipoImpresion
                                                                                                                                                                            .getId(),
                                                                                                                                                                    cliente.getTipoImpresion()
                                                                                                                                                                            .getId()))) {
                                                                                                                                        if (this.agrupacion == cliente
                                                                                                                                                .getAgrupacion()
                                                                                                                                                || (this.agrupacion != null
                                                                                                                                                        && cliente
                                                                                                                                                                .getAgrupacion() != null
                                                                                                                                                        && UtilsEnum.instance
                                                                                                                                                                .equalsObject(
                                                                                                                                                                        this.agrupacion
                                                                                                                                                                                .getId(),
                                                                                                                                                                        cliente.getAgrupacion()
                                                                                                                                                                                .getId()))) {
                                                                                                                                            if (this.ciclo == cliente
                                                                                                                                                    .getCiclo()
                                                                                                                                                    || (this.ciclo != null
                                                                                                                                                            && cliente
                                                                                                                                                                    .getCiclo() != null
                                                                                                                                                            && UtilsEnum.instance
                                                                                                                                                                    .equalsObject(
                                                                                                                                                                            this.ciclo
                                                                                                                                                                                    .getId(),
                                                                                                                                                                            cliente.getCiclo()
                                                                                                                                                                                    .getId()))) {
                                                                                                                                                if (catImpositiva == cliente
                                                                                                                                                        .getCatImpositiva()
                                                                                                                                                        || (this.catImpositiva != null
                                                                                                                                                                && cliente
                                                                                                                                                                        .getCatImpositiva() != null
                                                                                                                                                                && UtilsEnum.instance
                                                                                                                                                                        .equalsObject(
                                                                                                                                                                                this.catImpositiva
                                                                                                                                                                                        .getId(),
                                                                                                                                                                                cliente.getCatImpositiva()
                                                                                                                                                                                        .getId()))) {
                                                                                                                                                    if (StringUtils
                                                                                                                                                            .equals(txtDesctelf1,
                                                                                                                                                                    cliente.getTxtDesctelf1())) {
                                                                                                                                                        if (StringUtils
                                                                                                                                                                .equals(txtDesctelf2,
                                                                                                                                                                        cliente.getTxtDesctelf2())) {
                                                                                                                                                            if (UtilsEnum.instance
                                                                                                                                                                    .equalsObject(
                                                                                                                                                                            this.indNumIntentosWeb,
                                                                                                                                                                            cliente.getIndNumIntentosWeb())) {
                                                                                                                                                                if (UtilsEnum.instance
                                                                                                                                                                        .equalsObject(
                                                                                                                                                                                this.fecNacimiento,
                                                                                                                                                                                cliente.getFecNacimiento())) {
                                                                                                                                                                    if (UtilsEnum.instance
                                                                                                                                                                            .equalsObject(
                                                                                                                                                                                    this.indGenero,
                                                                                                                                                                                    cliente.getIndGenero())) {
                                                                                                                                                                        if (UtilsEnum.instance
                                                                                                                                                                                .equalsObject(
                                                                                                                                                                                        this.indCensado,
                                                                                                                                                                                        cliente.getIndCensado())) {
                                                                                                                                                                            if (UtilsEnum.instance
                                                                                                                                                                                    .equalsBASICDTO(
                                                                                                                                                                                            this.nacionalidad,
                                                                                                                                                                                            cliente.getNacionalidad())) {
                                                                                                                                                                                if (UtilsEnum.instance
                                                                                                                                                                                        .equalsBASICDTO(
                                                                                                                                                                                                this.numSerie,
                                                                                                                                                                                                cliente.getNumSerie())) {
                                                                                                                                                                                    if (UtilsEnum.instance
                                                                                                                                                                                            .equalsObject(
                                                                                                                                                                                                    this.getDomain(),
                                                                                                                                                                                                    cliente.getDomain())) {
                                                                                                                                                                                        return true;
                                                                                                                                                                                    }
                                                                                                                                                                                }
                                                                                                                                                                            }
                                                                                                                                                                        }
                                                                                                                                                                    }
                                                                                                                                                                }
                                                                                                                                                            }
                                                                                                                                                        }
                                                                                                                                                    }
                                                                                                                                                }
                                                                                                                                            }
                                                                                                                                        }
                                                                                                                                    }
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public ClienteCCDTO addAtribute(ClienteAtributoCCDTO attr) {
        if (atributos == null)
            this.atributos = new ArrayList<>();
        this.atributos.add(attr);
        return this;
    }

    public Long getCodCliente() {
        return super.getId();
    }

    public void setCodCliente(Long codCliente) {
        super.setId(codCliente);

    }

    @Override
    public String getName() {
        String name = "";
        if (StringUtils.isBlank(this.txtNombre)) {
            return null;
        } else {
            name = this.txtNombre;

            if (!StringUtils.isBlank(this.txtApellido)) {
                name += " " + this.txtApellido.trim();
            }

            if (!StringUtils.isBlank(this.txtLastApellido)) {
                name += " " + this.txtLastApellido.trim();
            }

            return name;
        }
    }

    public String getNameReverse() {
        String name = "";

        if (!StringUtils.isBlank(this.txtApellido)) {

            name += this.txtApellido.trim();
        }

        if (!StringUtils.isBlank(this.txtLastApellido)) {
            name += (StringUtils.isBlank(name) ? "" : " ") + this.txtLastApellido.trim();
        }

        if (!StringUtils.isBlank(this.txtNombre)) {
            name += (StringUtils.isBlank(name) ? "" : " ") + this.txtNombre.trim();
        }

        return name;
    }

    public Long getCodSec() {
        return codSec;
    }

    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    public Long getCodClienteP() {
        return codClienteP;
    }

    public void setCodClienteP(Long codClienteP) {
        this.codClienteP = codClienteP;
    }

    public Date getFecAlta() {
        return fecAlta;
    }

    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public String getTxtNombre() {
        return txtNombre;
    }

    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    public String getTxtApellido() {
        return txtApellido;
    }

    public void setTxtApellido(String txtApellido) {
        this.txtApellido = txtApellido;
    }

    public String getTxtLastApellido() {
        return txtLastApellido;
    }

    public void setTxtLastApellido(String txtLastApellido) {
        this.txtLastApellido = txtLastApellido;
    }

    public String getTxtNumformatopago() {
        return txtNumformatopago;
    }

    public void setTxtNumformatopago(String txtNumformatopago) {
        this.txtNumformatopago = txtNumformatopago;
    }

    public String getTxtIndfiscal() {
        return txtIndfiscal;
    }

    public void setTxtIndfiscal(String txtIndfiscal) {
        this.txtIndfiscal = txtIndfiscal;
    }

    public Long getCodTipcliente() {
        return codTipcliente;
    }

    public void setCodTipcliente(Long codTipcliente) {
        this.codTipcliente = codTipcliente;
    }

    public String getTxtNumtelf1() {
        return txtNumtelf1;
    }

    public void setTxtNumtelf1(String txtNumtelf1) {
        this.txtNumtelf1 = txtNumtelf1;
    }

    public String getTxtNumtelf2() {
        return txtNumtelf2;
    }

    public void setTxtNumtelf2(String txtNumtelf2) {
        this.txtNumtelf2 = txtNumtelf2;
    }

    public String getTxtNumfax() {
        return txtNumfax;
    }

    public void setTxtNumfax(String txtNumfax) {
        this.txtNumfax = txtNumfax;
    }

    public String getTxtEmail() {
        return txtEmail;
    }

    public void setTxtEmail(String txtEmail) {
        this.txtEmail = txtEmail;
    }

    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    public String getTxtTitular() {
        return txtTitular;
    }

    public void setTxtTitular(String txtTitular) {
        this.txtTitular = txtTitular;
    }

    public String getTxtObsFactura() {
        return txtObsFactura;
    }

    public void setTxtObsFactura(String txtObsFactura) {
        this.txtObsFactura = txtObsFactura;
    }

    public String getTxtUsuarioWeb() {
        return txtUsuarioWeb;
    }

    public void setTxtUsuarioWeb(String txtUsuarioWeb) {
        this.txtUsuarioWeb = txtUsuarioWeb;
    }

    public String getTxtPasswordWeb() {
        return txtPasswordWeb;
    }

    public void setTxtPasswordWeb(String txtPasswordWeb) {
        this.txtPasswordWeb = txtPasswordWeb;
    }

    public String getRepeatTxtPasswordWeb() {
        return repeatTxtPasswordWeb;
    }

    public void setRepeatTxtPasswordWeb(String repeatTxtPasswordWeb) {
        this.repeatTxtPasswordWeb = repeatTxtPasswordWeb;
    }

    public List<DireccionClienteCCDTO> getDirecciones() {
        return direcciones;
    }

    public void setDirecciones(List<DireccionClienteCCDTO> direcciones) {
        this.direcciones = direcciones;
    }

    public TipoIdentificadorCCDTO getTipoIdentificador() {
        return tipoIdentificador;
    }

    public void setTipoIdentificador(TipoIdentificadorCCDTO tipoIdentificador) {
        this.tipoIdentificador = tipoIdentificador;
    }

    public Integer getIndAlta() {
        return indAlta;
    }

    public void setIndAlta(Integer indAlta) {
        this.indAlta = indAlta;
    }

    public Integer getIndActuacion() {
        return indActuacion;
    }

    public void setIndActuacion(Integer indActuacion) {
        this.indActuacion = indActuacion;
    }

    public Integer getIndFacturable() {
        return indFacturable;
    }

    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
    }

    public CatImpositivaBIDTO getCatImpositiva() {
        return catImpositiva;
    }

    public void setCatImpositiva(CatImpositivaBIDTO catImpositiva) {
        this.catImpositiva = catImpositiva;
    }

    public String getNumDiasvenc() {
        return numDiasvenc;
    }

    public void setNumDiasvenc(String numDiasvenc) {
        this.numDiasvenc = numDiasvenc;
    }

    public FormaPagoCODTO getFormapago() {
        return formapago;
    }

    public void setFormapago(FormaPagoCODTO formapago) {
        this.formapago = formapago;
    }

    public CATClienteDTO getCatCliente() {
        return catCliente;
    }

    public void setCatCliente(CATClienteDTO catCliente) {
        this.catCliente = catCliente;
    }

    public GRPImpresionDTO getGrpImpresion() {
        return grpImpresion;
    }

    public void setGrpImpresion(GRPImpresionDTO grpImpresion) {
        this.grpImpresion = grpImpresion;
    }

    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    public boolean isFacturable() {
        return indFacturable != null && indFacturable.intValue() == 1;
    }

    public void setFacturable(boolean facturable) {
        indFacturable = (facturable) ? 1 : 0;
    }

    public TipoImpresionGEDTO getTipoImpresion() {
        return tipoImpresion;
    }

    public void setTipoImpresion(TipoImpresionGEDTO tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    public AgrupacionesMKDTO getAgrupacion() {
        return agrupacion;
    }

    public void setAgrupacion(AgrupacionesMKDTO agrupacion) {
        this.agrupacion = agrupacion;
    }

    public List<ClienteAtributoCCDTO> getAtributos() {
        return atributos;
    }

    public void setAtributos(List<ClienteAtributoCCDTO> atributos) {
        this.atributos = atributos;
    }

    public List<IVStocksAtributosCCDTO> getArticulos() {
        return articulos;
    }

    public void setArticulos(List<IVStocksAtributosCCDTO> articulos) {
        this.articulos = articulos;
    }

    public List<AbonadosCCDTO> getAbonados() {
        return abonados;
    }

    public void setAbonados(List<AbonadosCCDTO> abonados) {
        this.abonados = abonados;
    }

    public List<AbonadoArticuloCCDTO> getArticulosAbonados() {
        return articulosAbonados;
    }

    public void setArticulosAbonados(List<AbonadoArticuloCCDTO> articulosAbonados) {
        this.articulosAbonados = articulosAbonados;
    }

    public String getTxtCalle() {
        return txtCalle;
    }

    public void setTxtCalle(String txtCalle) {
        this.txtCalle = txtCalle;
    }

    public Long getCodProv() {
        return codProv;
    }

    public void setCodProv(Long codProv) {
        this.codProv = codProv;
    }

    public String getTxtPostal() {
        return txtPostal;
    }

    public void setTxtPostal(String txtPostal) {
        this.txtPostal = txtPostal;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    @XmlTransient
    public List<ViewFacturaBIDTO> getFacturas() {
        return facturas;
    }

    public void setFacturas(List<ViewFacturaBIDTO> facturas) {
        this.facturas = facturas;
    }

    public Integer getTipoDireccion() {
        return tipoDireccion;
    }

    public void setTipoDireccion(Integer tipoDireccion) {
        this.tipoDireccion = tipoDireccion;
    }

    public Long getCodLocalidad() {
        return codLocalidad;
    }

    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
    }

    public Double getDeuda() {
        return deuda;
    }

    public void setDeuda(Double deuda) {
        this.deuda = deuda;
    }

    public Boolean getTieneIncidencias() {
        return tieneIncidencias;
    }

    public void setTieneIncidencias(Boolean tieneIncidencias) {
        this.tieneIncidencias = tieneIncidencias;
    }

    public Boolean getTieneIncidenciasPendientes() {
        return tieneIncidenciasPendientes;
    }

    public void setTieneIncidenciasPendientes(Boolean tieneIncidenciasPendientes) {
        this.tieneIncidenciasPendientes = tieneIncidenciasPendientes;
    }

    public Boolean getModoCodigoCliente() {
        return modoCodigoCliente;
    }

    public void setModoCodigoCliente(Boolean modoCodigoCliente) {
        this.modoCodigoCliente = modoCodigoCliente;
    }

    public Boolean getBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(Boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public Boolean getActiveFelix() {
        return activeFelix;
    }

    public void setActiveFelix(Boolean activeFelix) {
        this.activeFelix = activeFelix;
    }

    public Long getLimiteResultados() {
        return limiteResultados;
    }

    public void setLimiteResultados(Long limiteResultados) {
        this.limiteResultados = limiteResultados;
    }

    public Long getCodAtributo() {
        return codAtributo;
    }

    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    public String getTxtAtributo() {
        return txtAtributo;
    }

    public void setTxtAtributo(String txtAtributo) {
        this.txtAtributo = txtAtributo;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public boolean isCicloModificado() {
        return cicloModificado;
    }

    public void setCicloModificado(boolean cicloModificado) {
        this.cicloModificado = cicloModificado;
    }

    public Integer getFiltrarAltaBaja() {
        return filtrarAltaBaja;
    }

    public void setFiltrarAltaBaja(Integer filtrarAltaBaja) {
        this.filtrarAltaBaja = filtrarAltaBaja;
    }

    public final String getTxtDesctelf1() {
        return txtDesctelf1;
    }

    public final void setTxtDesctelf1(String txtDesctelf1) {
        this.txtDesctelf1 = txtDesctelf1;
    }

    public final String getTxtDesctelf2() {
        return txtDesctelf2;
    }

    public final void setTxtDesctelf2(String txtDesctelf2) {
        this.txtDesctelf2 = txtDesctelf2;
    }

    public final Long getDomain() {
        return domain;
    }

    public final void setDomain(Long domain) {
        this.domain = domain;
    }

    public final void setListadoDominio(List<DomainDTO> listadoDominio) {
        this.listadoDominio = listadoDominio;
    }

    public final List<DomainDTO> getListadoDominio() {
        return listadoDominio;
    }

    public final Boolean getTieneJerarquia() {
        return tieneJerarquia;
    }

    public final void setTieneJerarquia(Boolean tieneJerarquia) {
        this.tieneJerarquia = tieneJerarquia;
    }

    public final Long getCodPassToken() {
        return codPassToken;
    }

    public final void setCodPassToken(Long codPassToken) {
        this.codPassToken = codPassToken;
    }

    public final Long getCodPassTokenSave() {
        return codPassTokenSave;
    }

    public final void setCodPassTokenSave(Long codPassTokenSave) {
        this.codPassTokenSave = codPassTokenSave;
    }

    public List<AlarmasRADTO> getAlarmas() {
        return alarmas;
    }

    public void setAlarmas(List<AlarmasRADTO> alarmas) {
        this.alarmas = alarmas;
    }

    public List<ClienteAtributoCCDTO> getAtributosEliminar() {
        return atributosEliminar;
    }

    public void setAtributosEliminar(List<ClienteAtributoCCDTO> atributosEliminar) {
        this.atributosEliminar = atributosEliminar;
    }

    public Double getCantidadAFavor() {
        return cantidadAFavor;
    }

    public void setCantidadAFavor(Double cantidadAFavor) {
        this.cantidadAFavor = cantidadAFavor;
    }

    public Boolean getHistorico() {
        return historico;
    }

    public void setHistorico(Boolean historico) {
        this.historico = historico;
    }

    public boolean getIndBloqueoWeb() {
        return indNumIntentosWeb != null && indNumIntentosWeb >= MAX_INTENTOS_WEB;
    }

    public void setIndBloqueoWeb(boolean indBloqueoWeb) {
        this.indNumIntentosWeb = indBloqueoWeb ? MAX_INTENTOS_WEB : 0;
    }

    public Integer getIndNumIntentosWeb() {
        return indNumIntentosWeb;
    }

    public void setIndNumIntentosWeb(Integer indNumIntentosWeb) {
        this.indNumIntentosWeb = indNumIntentosWeb;
    }

    public Date getFecNacimiento() {
        return fecNacimiento;
    }

    public void setFecNacimiento(Date fecNacimiento) {
        this.fecNacimiento = fecNacimiento;
    }

    public Integer getIndGenero() {
        return indGenero;
    }

    public void setIndGenero(Integer indGenero) {
        this.indGenero = indGenero;
    }

    public boolean getCensado() {
        return indCensado != null && indCensado.intValue() == 1;
    }

    public void setCensado(boolean censado) {
        indCensado = censado ? 1 : 0;
    }

    public Integer getIndCensado() {
        return indCensado;
    }

    public void setIndCensado(Integer indCensado) {
        this.indCensado = indCensado;
    }

    public PaisGEDTO getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(PaisGEDTO nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

    public Date getFecHastaNumFormatoPago() {
        return fecHastaNumFormatoPago;
    }

    public void setFecHastaNumFormatoPago(Date fecHastaNumFormatoPago) {
        this.fecHastaNumFormatoPago = fecHastaNumFormatoPago;
    }

    public Boolean getUpdated() {
        return updated;
    }

    public void setUpdated(Boolean updated) {
        this.updated = updated;
    }

    public Map<Long, String> getAttributeMap() {
        if (this.atributos == null)
            return Collections.emptyMap();

        Map<Long, String> map = new TreeMap<>();
        for (ClienteAtributoCCDTO attr : this.atributos) {
            map.put(attr.getAtributo().getId(), attr.getValue());
        }
        return map;
    }

    public String getPasswordActual() {
        return passwordActual;
    }

    public void setPasswordActual(String passwordActual) {
        this.passwordActual = passwordActual;
    }

}
