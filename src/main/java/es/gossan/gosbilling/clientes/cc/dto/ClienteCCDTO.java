package es.gossan.gosbilling.clientes.cc.dto;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.xml.bind.annotation.XmlTransient;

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
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

public class ClienteCCDTO extends BasicDTO {

    /**
     * serial uid
     */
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

    // private Long codCatimpositiva;

    private String numDiasvenc; // En algunos clientes se utiliza para indicar una facturación en A o B

    private String txtNombre;
    private String txtApellido;
    private String txtLastApellido;
    private String txtNumformatopago;
    private String txtIndfiscal;
    private Integer indCensado;

    /**
     * 0 si no tiene hijos 1 si tiene hijos.
     */
    private Long codTipcliente;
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

    private Long codPassToken = null; // para leer
    private Long codPassTokenSave = null; // para actualizar

    private Long domain;

    private List<DireccionClienteCCDTO> direcciones;

    private TipoIdentificadorCCDTO tipoIdentificador;
    private FormaPagoCODTO formapago;
    private CATClienteDTO catCliente;
    private GRPImpresionDTO grpImpresion;
    // private Integer indImpresion;
    private TipoImpresionGEDTO tipoImpresion;
    private AgrupacionesMKDTO agrupacion;
    private CiclosBIDTO ciclo;
    private CatImpositivaBIDTO catImpositiva;
    private List<ClienteAtributoCCDTO> atributos;
    private transient List<ClienteAtributoCCDTO> atributosEliminar;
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
    private List<IncidenciasSPDTO> incidencias;

    // para las incidencias, se asigna la direccion de facturacion
    private DireccionCCDTO direccion;

    // filtro para seleccionar las de facturación = 2 en el buscador de cliente.
    private Integer tipoDireccion;

    private transient List<ViewFacturaBIDTO> facturas;

    // solo representación servicios /clientes
    private Double deuda;
    private Double cantidadAFavor;
    private Boolean tieneIncidencias = null;
    private Boolean tieneIncidenciasPendientes = null;
    private Boolean modoCodigoCliente; // false o null automático, true manual: el usuario informma el codigo
    private Boolean bloqueado;

    private Boolean activeFelix = null;

    private transient Long limiteResultados = null;

    // filtro para buscar por atributo.
    private Long codAtributo = null;
    private String txtAtributo = null;
    private Long codPeriodo = null; // codigo de periodo para el cambio de ciclo

    private boolean cicloModificado = false;

    private transient Integer filtrarAltaBaja = null; // filtro que se usa en el buscador de clientes para indicar con 3 q solo altas fecbaja is null
                                                      // o solo

    private List<DomainDTO> listadoDominio;

    private transient Boolean tieneJerarquia = null;

    private List<AlarmasRADTO> alarmas = null;

    private transient Boolean historico = null;

    private transient Boolean updated = null;

    private Date fecHastaNumFormatoPago;
    private Integer indVisible;

    // baja fec_baja <>null con un 4

    public ClienteCCDTO() {

        // Se inicializa los atributos complejos para su posterior uso directo en formularios de alta y actualización
        catImpositiva = new CatImpositivaBIDTO();
        formapago = new FormaPagoCODTO();
        tipoIdentificador = new TipoIdentificadorCCDTO();
        catCliente = new CATClienteDTO();
        grpImpresion = new GRPImpresionDTO();
        agrupacion = new AgrupacionesMKDTO();
        tipoImpresion = new TipoImpresionGEDTO();
        ciclo = new CiclosBIDTO();
    }

    public ClienteCCDTO(Long idCliente) {
        this();
        setId(idCliente);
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
                                                                    if (StringUtils.equals(this.getTxtIndfiscal(), cliente.getTxtIndfiscal())) {
                                                                        if (UtilsEnum.instance.equalsObject(this.codTipcliente,
                                                                                cliente.getCodTipcliente())) {
                                                                            if (StringUtils.equals(this.txtNumtelf1, cliente.getTxtNumtelf1())) {
                                                                                if (StringUtils.equals(this.txtNumtelf2, cliente.getTxtNumtelf2())) {
                                                                                    if (StringUtils.equals(this.txtNumfax, cliente.getTxtNumfax())) {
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
                                                                                                                                                /*
                                                                                                                                                 * if
                                                                                                                                                 * (
                                                                                                                                                 * this
                                                                                                                                                 * .
                                                                                                                                                 * direcciones
                                                                                                                                                 * ==
                                                                                                                                                 * cliente
                                                                                                                                                 * .
                                                                                                                                                 * getDirecciones
                                                                                                                                                 * ())
                                                                                                                                                 * {
                                                                                                                                                 * return
                                                                                                                                                 * true
                                                                                                                                                 * ; }
                                                                                                                                                 * else
                                                                                                                                                 * {
                                                                                                                                                 * if
                                                                                                                                                 * (
                                                                                                                                                 * this
                                                                                                                                                 * .
                                                                                                                                                 * direccion
                                                                                                                                                 * !=
                                                                                                                                                 * null
                                                                                                                                                 * &&
                                                                                                                                                 * cliente
                                                                                                                                                 * .
                                                                                                                                                 * getDirecciones
                                                                                                                                                 * ()
                                                                                                                                                 * !=
                                                                                                                                                 * null
                                                                                                                                                 * &&
                                                                                                                                                 * this
                                                                                                                                                 * .
                                                                                                                                                 * direcciones
                                                                                                                                                 * .
                                                                                                                                                 * size
                                                                                                                                                 * ()
                                                                                                                                                 * ==
                                                                                                                                                 * cliente
                                                                                                                                                 * .
                                                                                                                                                 * getDirecciones
                                                                                                                                                 * ()
                                                                                                                                                 * .
                                                                                                                                                 * size
                                                                                                                                                 * ())
                                                                                                                                                 * {
                                                                                                                                                 * for
                                                                                                                                                 * (
                                                                                                                                                 * int
                                                                                                                                                 * i =
                                                                                                                                                 * 0,
                                                                                                                                                 * max
                                                                                                                                                 * =
                                                                                                                                                 * this
                                                                                                                                                 * .
                                                                                                                                                 * direcciones
                                                                                                                                                 * .
                                                                                                                                                 * size
                                                                                                                                                 * ();
                                                                                                                                                 * i <
                                                                                                                                                 * max
                                                                                                                                                 * ;
                                                                                                                                                 * i++
                                                                                                                                                 * ) {
                                                                                                                                                 * if
                                                                                                                                                 * (
                                                                                                                                                 * !this
                                                                                                                                                 * .
                                                                                                                                                 * direcciones
                                                                                                                                                 * .
                                                                                                                                                 * get
                                                                                                                                                 * (i)
                                                                                                                                                 * .
                                                                                                                                                 * equals
                                                                                                                                                 * (
                                                                                                                                                 * cliente
                                                                                                                                                 * .
                                                                                                                                                 * getDirecciones
                                                                                                                                                 * ()
                                                                                                                                                 * .
                                                                                                                                                 * get
                                                                                                                                                 * (
                                                                                                                                                 * i))
                                                                                                                                                 * ) {
                                                                                                                                                 * return
                                                                                                                                                 * false
                                                                                                                                                 * ; }
                                                                                                                                                 * }
                                                                                                                                                 * return
                                                                                                                                                 * true
                                                                                                                                                 * ; }
                                                                                                                                                 * }
                                                                                                                                                 */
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

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return super.getId();
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        super.setId(codCliente);

    }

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

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return codSec;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    /**
     * @return the codClienteP
     */
    public Long getCodClienteP() {
        return codClienteP;
    }

    /**
     * @param codClienteP
     *            the codClienteP to set
     */
    public void setCodClienteP(Long codClienteP) {
        this.codClienteP = codClienteP;
    }

    /**
     * @return the fecAlta
     */
    public Date getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the txtNombre
     */
    public String getTxtNombre() {
        return txtNombre;
    }

    /**
     * @param txtNombre
     *            the txtNombre to set
     */
    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the txtApellido
     */
    public String getTxtApellido() {
        return txtApellido;
    }

    /**
     * @param txtApellido
     *            the txtApellido to set
     */
    public void setTxtApellido(String txtApellido) {
        this.txtApellido = txtApellido;
    }

    /**
     * @return the txtLastApellido
     */
    public String getTxtLastApellido() {
        return txtLastApellido;
    }

    /**
     * @param txtLastApellido
     *            the txtLastApellido to set
     */
    public void setTxtLastApellido(String txtLastApellido) {
        this.txtLastApellido = txtLastApellido;
    }

    /**
     * @return the txtNumformatopago
     */
    public String getTxtNumformatopago() {
        return txtNumformatopago;
    }

    /**
     * @param txtNumformatopago
     *            the txtNumformatopago to set
     */
    public void setTxtNumformatopago(String txtNumformatopago) {
        this.txtNumformatopago = txtNumformatopago;
    }

    /**
     * @return the txtIndfiscal
     */
    public String getTxtIndfiscal() {
        return txtIndfiscal;
    }

    /**
     * @param txtIndfiscal
     *            the txtIndfiscal to set
     */
    public void setTxtIndfiscal(String txtIndfiscal) {
        this.txtIndfiscal = txtIndfiscal;
    }

    /**
     * @return the codTipcliente
     */
    public Long getCodTipcliente() {
        return codTipcliente;
    }

    /**
     * @param codTipcliente
     *            the codTipcliente to set
     */
    public void setCodTipcliente(Long codTipcliente) {
        this.codTipcliente = codTipcliente;
    }

    /**
     * @return the txtNumtelf1
     */
    public String getTxtNumtelf1() {
        return txtNumtelf1;
    }

    /**
     * @param txtNumtelf1
     *            the txtNumtelf1 to set
     */
    public void setTxtNumtelf1(String txtNumtelf1) {
        this.txtNumtelf1 = txtNumtelf1;
    }

    /**
     * @return the txtNumtelf2
     */
    public String getTxtNumtelf2() {
        return txtNumtelf2;
    }

    /**
     * @param txtNumtelf2
     *            the txtNumtelf2 to set
     */
    public void setTxtNumtelf2(String txtNumtelf2) {
        this.txtNumtelf2 = txtNumtelf2;
    }

    /**
     * @return the txtNumfax
     */
    public String getTxtNumfax() {
        return txtNumfax;
    }

    /**
     * @param txtNumfax
     *            the txtNumfax to set
     */
    public void setTxtNumfax(String txtNumfax) {
        this.txtNumfax = txtNumfax;
    }

    /**
     * @return the txtEmail
     */
    public String getTxtEmail() {
        return txtEmail;
    }

    /**
     * @param txtEmail
     *            the txtEmail to set
     */
    public void setTxtEmail(String txtEmail) {
        this.txtEmail = txtEmail;
    }

    /**
     * @return the txtObservaciones
     */
    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    /**
     * @param txtObservaciones
     *            the txtObservaciones to set
     */
    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    /**
     * @return the txtTitular
     */
    public String getTxtTitular() {
        return txtTitular;
    }

    /**
     * @param txtTitular
     *            the txtTitular to set
     */
    public void setTxtTitular(String txtTitular) {
        this.txtTitular = txtTitular;
    }

    /**
     * @return the txtObsFactura
     */
    public String getTxtObsFactura() {
        return txtObsFactura;
    }

    /**
     * @param txtObsFactura
     *            the txtObsFactura to set
     */
    public void setTxtObsFactura(String txtObsFactura) {
        this.txtObsFactura = txtObsFactura;
    }

    /**
     * @return the txtUsuarioWeb
     */
    public String getTxtUsuarioWeb() {
        return txtUsuarioWeb;
    }

    /**
     * @param txtUsuarioWeb
     *            the txtUsuarioWeb to set
     */
    public void setTxtUsuarioWeb(String txtUsuarioWeb) {
        this.txtUsuarioWeb = txtUsuarioWeb;
    }

    /**
     * @return the txtPasswordWeb
     */
    public String getTxtPasswordWeb() {
        return txtPasswordWeb;
    }

    /**
     * @param txtPasswordWeb
     *            the txtPasswordWeb to set
     */
    public void setTxtPasswordWeb(String txtPasswordWeb) {
        this.txtPasswordWeb = txtPasswordWeb;
    }

    public String getRepeatTxtPasswordWeb() {
        return repeatTxtPasswordWeb;
    }

    public void setRepeatTxtPasswordWeb(String repeatTxtPasswordWeb) {
        this.repeatTxtPasswordWeb = repeatTxtPasswordWeb;
    }

    /**
     * @return the direcciones
     */
    public List<DireccionClienteCCDTO> getDirecciones() {
        return direcciones;
    }

    /**
     * @param direcciones
     *            the direcciones to set
     */
    public void setDirecciones(List<DireccionClienteCCDTO> direcciones) {
        this.direcciones = direcciones;
    }

    /**
     * @return the tipoIdentificador
     */
    public TipoIdentificadorCCDTO getTipoIdentificador() {
        return tipoIdentificador;
    }

    /**
     * @param tipoIdentificador
     *            the tipoIdentificador to set
     */
    public void setTipoIdentificador(TipoIdentificadorCCDTO tipoIdentificador) {
        this.tipoIdentificador = tipoIdentificador;
    }

    /**
     * @return the indAlta
     */
    public Integer getIndAlta() {
        return indAlta;
    }

    /**
     * @param indAlta
     *            the indAlta to set
     */
    public void setIndAlta(Integer indAlta) {
        this.indAlta = indAlta;
    }

    /**
     * @return the indActuacion
     */
    public Integer getIndActuacion() {
        return indActuacion;
    }

    /**
     * @param indActuacion
     *            the indActuacion to set
     */
    public void setIndActuacion(Integer indActuacion) {
        this.indActuacion = indActuacion;
    }

    /**
     * @return the indFacturable
     */
    public Integer getIndFacturable() {
        return indFacturable;
    }

    /**
     * @param indFacturable
     *            the indFacturable to set
     */
    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
    }

    /**
     * @return the catImpositiva
     */
    public CatImpositivaBIDTO getCatImpositiva() {
        return catImpositiva;
    }

    /**
     * @param catImpositiva
     *            the catImpositiva to set
     */
    public void setCatImpositiva(CatImpositivaBIDTO catImpositiva) {
        this.catImpositiva = catImpositiva;
    }

    /**
     * @return the numDiasvenc
     */
    public String getNumDiasvenc() {
        return numDiasvenc;
    }

    /**
     * @param numDiasvenc
     *            the numDiasvenc to set
     */
    public void setNumDiasvenc(String numDiasvenc) {
        this.numDiasvenc = numDiasvenc;
    }

    /**
     * @return the formapago
     */
    public FormaPagoCODTO getFormapago() {
        return formapago;
    }

    /**
     * @param formapago
     *            the formapago to set
     */
    public void setFormapago(FormaPagoCODTO formapago) {
        this.formapago = formapago;
    }

    /**
     * @return the catCliente
     */
    public CATClienteDTO getCatCliente() {
        return catCliente;
    }

    /**
     * @param catCliente
     *            the catCliente to set
     */
    public void setCatCliente(CATClienteDTO catCliente) {
        this.catCliente = catCliente;
    }

    /**
     * @return the grpImpresion
     */
    public GRPImpresionDTO getGrpImpresion() {
        return grpImpresion;
    }

    /**
     * @param grpImpresion
     *            the grpImpresion to set
     */
    public void setGrpImpresion(GRPImpresionDTO grpImpresion) {
        this.grpImpresion = grpImpresion;
    }

    /**
     * @return the ciclo
     */
    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    /**
     * @param ciclo
     *            the ciclo to set
     */
    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    public boolean isFacturable() {
        return indFacturable != null && indFacturable.intValue() == 1;
    }

    public void setFacturable(boolean facturable) {
        indFacturable = (facturable) ? 1 : 0;
    }

    /**
     * @return the tipoImpresion
     */
    public TipoImpresionGEDTO getTipoImpresion() {
        return tipoImpresion;
    }

    /**
     * @param tipoImpresion
     *            the tipoImpresion to set
     */
    public void setTipoImpresion(TipoImpresionGEDTO tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    /**
     * @return the agrupacion
     */
    public AgrupacionesMKDTO getAgrupacion() {
        return agrupacion;
    }

    /**
     * @param agrupacion
     *            the agrupacion to set
     */
    public void setAgrupacion(AgrupacionesMKDTO agrupacion) {
        this.agrupacion = agrupacion;
    }

    /**
     * @return the atributos
     */
    public List<ClienteAtributoCCDTO> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public void setAtributos(List<ClienteAtributoCCDTO> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the articulos
     */
    public List<IVStocksAtributosCCDTO> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<IVStocksAtributosCCDTO> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the abonados
     */
    public List<AbonadosCCDTO> getAbonados() {
        return abonados;
    }

    /**
     * @param abonados
     *            the abonados to set
     */
    public void setAbonados(List<AbonadosCCDTO> abonados) {
        this.abonados = abonados;
    }

    /**
     * @return the articulosAbonados
     */
    public List<AbonadoArticuloCCDTO> getArticulosAbonados() {
        return articulosAbonados;
    }

    /**
     * @param articulosAbonados
     *            the articulosAbonados to set
     */
    public void setArticulosAbonados(List<AbonadoArticuloCCDTO> articulosAbonados) {
        this.articulosAbonados = articulosAbonados;
    }

    /**
     * @return the txtCalle
     */
    public String getTxtCalle() {
        return txtCalle;
    }

    /**
     * @param txtCalle
     *            the txtCalle to set
     */
    public void setTxtCalle(String txtCalle) {
        this.txtCalle = txtCalle;
    }

    /**
     * @return the codProv
     */
    public Long getCodProv() {
        return codProv;
    }

    /**
     * @param codProv
     *            the codProv to set
     */
    public void setCodProv(Long codProv) {
        this.codProv = codProv;
    }

    /**
     * @return the txtPostal
     */
    public String getTxtPostal() {
        return txtPostal;
    }

    /**
     * @param txtPostal
     *            the txtPostal to set
     */
    public void setTxtPostal(String txtPostal) {
        this.txtPostal = txtPostal;
    }

    /**
     * @return the localidad
     */
    public String getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the incidencias
     */
    public List<IncidenciasSPDTO> getIncidencias() {
        return incidencias;
    }

    /**
     * @param incidencias
     *            the incidencias to set
     */
    public void setIncidencias(List<IncidenciasSPDTO> incidencias) {
        this.incidencias = incidencias;
    }

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the facturas
     */
    @XmlTransient
    public List<ViewFacturaBIDTO> getFacturas() {
        return facturas;
    }

    /**
     * @param facturas
     *            the facturas to set
     */
    public void setFacturas(List<ViewFacturaBIDTO> facturas) {
        this.facturas = facturas;
    }

    /**
     * @return the tipoDireccion
     */
    public Integer getTipoDireccion() {
        return tipoDireccion;
    }

    /**
     * @param tipoDireccion
     *            the tipoDireccion to set
     */
    public void setTipoDireccion(Integer tipoDireccion) {
        this.tipoDireccion = tipoDireccion;
    }

    /**
     * @return the codLocalidad
     */
    public Long getCodLocalidad() {
        return codLocalidad;
    }

    /**
     * @param codLocalidad
     *            the codLocalidad to set
     */
    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
    }

    /**
     * @return the deuda
     */
    public Double getDeuda() {
        return deuda;
    }

    /**
     * @param deuda
     *            the deuda to set
     */
    public void setDeuda(Double deuda) {
        this.deuda = deuda;
    }

    /**
     * @return the tieneIncidencias
     */
    public Boolean getTieneIncidencias() {
        return tieneIncidencias;
    }

    /**
     * @param tieneIncidencias
     *            the tieneIncidencias to set
     */
    public void setTieneIncidencias(Boolean tieneIncidencias) {
        this.tieneIncidencias = tieneIncidencias;
    }

    /**
     * @return the tieneIncidenciasPendientes
     */
    public Boolean getTieneIncidenciasPendientes() {
        return tieneIncidenciasPendientes;
    }

    /**
     * @param tieneIncidenciasPendientes
     *            the tieneIncidenciasPendientes to set
     */
    public void setTieneIncidenciasPendientes(Boolean tieneIncidenciasPendientes) {
        this.tieneIncidenciasPendientes = tieneIncidenciasPendientes;
    }

    /**
     * @return the modoCodigoCliente
     */
    public Boolean getModoCodigoCliente() {
        return modoCodigoCliente;
    }

    /**
     * @param modoCodigoCliente
     *            the modoCodigoCliente to set
     */
    public void setModoCodigoCliente(Boolean modoCodigoCliente) {
        this.modoCodigoCliente = modoCodigoCliente;
    }

    /**
     * @return the bloqueado
     */
    public Boolean getBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(Boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    /**
     * @return the activeFelix
     */
    public Boolean getActiveFelix() {
        return activeFelix;
    }

    /**
     * @param activeFelix
     *            the activeFelix to set
     */
    public void setActiveFelix(Boolean activeFelix) {
        this.activeFelix = activeFelix;
    }

    /**
     * @return the limiteResultados
     */
    public Long getLimiteResultados() {
        return limiteResultados;
    }

    /**
     * @param limiteResultados
     *            the limiteResultados to set
     */
    public void setLimiteResultados(Long limiteResultados) {
        this.limiteResultados = limiteResultados;
    }

    /**
     * @return the codAtributo
     */
    public Long getCodAtributo() {
        return codAtributo;
    }

    /**
     * @param codAtributo
     *            the codAtributo to set
     */
    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    /**
     * @return the txtAtributo
     */
    public String getTxtAtributo() {
        return txtAtributo;
    }

    /**
     * @param txtAtributo
     *            the txtAtributo to set
     */
    public void setTxtAtributo(String txtAtributo) {
        this.txtAtributo = txtAtributo;
    }

    /**
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the cicloModificado
     */
    public boolean isCicloModificado() {
        return cicloModificado;
    }

    /**
     * @param cicloModificado
     *            the cicloModificado to set
     */
    public void setCicloModificado(boolean cicloModificado) {
        this.cicloModificado = cicloModificado;
    }

    /**
     * @return the filtrarAltaBaja
     */
    public Integer getFiltrarAltaBaja() {
        return filtrarAltaBaja;
    }

    /**
     * @param filtrarAltaBaja
     *            the filtrarAltaBaja to set
     */
    public void setFiltrarAltaBaja(Integer filtrarAltaBaja) {
        this.filtrarAltaBaja = filtrarAltaBaja;
    }

    /**
     * @return the txtDesctelf1
     */
    public final String getTxtDesctelf1() {
        return txtDesctelf1;
    }

    /**
     * @param txtDesctelf1
     *            the txtDesctelf1 to set
     */
    public final void setTxtDesctelf1(String txtDesctelf1) {
        this.txtDesctelf1 = txtDesctelf1;
    }

    /**
     * @return the txtDesctelf2
     */
    public final String getTxtDesctelf2() {
        return txtDesctelf2;
    }

    /**
     * @param txtDesctelf2
     *            the txtDesctelf2 to set
     */
    public final void setTxtDesctelf2(String txtDesctelf2) {
        this.txtDesctelf2 = txtDesctelf2;
    }

    /**
     * @return the domain
     */
    public final Long getDomain() {
        return domain;
    }

    /**
     * @param domain
     *            the domain to set
     */
    public final void setDomain(Long domain) {
        this.domain = domain;
    }

    public final void setListadoDominio(List<DomainDTO> listadoDominio) {
        this.listadoDominio = listadoDominio;
    }

    public final List<DomainDTO> getListadoDominio() {
        return listadoDominio;
    }

    /**
     * @return the tieneJerarquia
     */
    public final Boolean getTieneJerarquia() {
        return tieneJerarquia;
    }

    /**
     * @param tieneJerarquia
     *            the tieneJerarquia to set
     */
    public final void setTieneJerarquia(Boolean tieneJerarquia) {
        this.tieneJerarquia = tieneJerarquia;
    }

    /**
     * @return the codPassToken
     */
    public final Long getCodPassToken() {
        return codPassToken;
    }

    /**
     * @param codPassToken
     *            the codPassToken to set
     */
    public final void setCodPassToken(Long codPassToken) {
        this.codPassToken = codPassToken;
    }

    /**
     * @return the codPassTokenSave
     */
    public final Long getCodPassTokenSave() {
        return codPassTokenSave;
    }

    /**
     * @param codPassTokenSave
     *            the codPassTokenSave to set
     */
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

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public Boolean getVisible() {
        if (indVisible == null) {
            return null;
        } else {
            return indVisible == 1;
        }
    }

    public void setVisible(Boolean visible) {
        if (visible == null) {
            indVisible = null;
        } else {
            indVisible = (visible) ? 1 : 0;
        }
    }

    public Boolean getUpdated() {
        return updated;
    }

    public void setUpdated(Boolean updated) {
        this.updated = updated;
    }

    public String getPasswordActual() {
        return passwordActual;
    }

    public void setPasswordActual(String passwordActual) {
        this.passwordActual = passwordActual;
    }

}
