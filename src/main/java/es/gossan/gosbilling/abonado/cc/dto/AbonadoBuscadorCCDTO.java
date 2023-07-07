package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;

public class AbonadoBuscadorCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2026311304932448781L;

    private String identificador;
    private String alias;

    private Long codCliente;
    private String nombreCliente;
    private String direccion;

    // las fechas deben indicarse formateadas por que ela generar las columnas dinámicamente no se permite el formateo.
    private String fecAlta;
    private String fecBaja;
    private String fecInstalacion;

    private String paquete;
    private String servicios;
    private String agrupacionDescuento;
    private String planTarifario;
    private String descuentoTarifario;
    private String ciclo;

    private String observaciones;
    private String localidad;
    private String mail;

    private ClienteCCDTO cliente;

    public static final AbonadoBuscadorCCDTO toObject(AbonadosCCDTO abonado) {
        AbonadoBuscadorCCDTO dto = new AbonadoBuscadorCCDTO();
        DireccionCCConverter dconv = new DireccionCCConverter(true);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd"); // new SimpleDateFormat("dd/MM/yyyy");

        dto.identificador = abonado.getTxtTerminal();
        dto.alias = abonado.getTxtAlias();
        if (abonado.getCliente() != null) {
            dto.codCliente = abonado.getCliente().getCodCliente();
            dto.nombreCliente = (!StringUtils.isBlank(abonado.getCliente().getTxtNombre()) ? abonado.getCliente().getTxtNombre() + " " : "")
                    + (!StringUtils.isBlank(abonado.getCliente().getTxtApellido()) ? abonado.getCliente().getTxtApellido() + " " : "")
                    + (!StringUtils.isBlank(abonado.getCliente().getTxtLastApellido()) ? abonado.getCliente().getTxtLastApellido() : "");
        }

        if (abonado.getDireccion() != null) {
            dto.direccion = dconv.getAsString(null, null, abonado.getDireccion());
        }

        if (abonado.getFecAlta() != null) {
            dto.fecAlta = sdf.format(abonado.getFecAlta());
        }

        if (abonado.getFecBaja() != null) {
            dto.fecBaja = sdf.format(abonado.getFecBaja());
        }

        if (abonado.getFecInstalacion() != null) {
            dto.fecInstalacion = sdf.format(abonado.getFecInstalacion());
        }

        if (abonado.getPaquete() != null) {
            dto.paquete = abonado.getPaquete().getName();
        }

        if (abonado.getAgrupaciones() != null) {
            dto.agrupacionDescuento = abonado.getAgrupaciones().getName();
        }

        if (abonado.getAgrupaciones() != null) {
            dto.agrupacionDescuento = abonado.getAgrupaciones().getName();
        }
        if (abonado.getPlanTarifario() != null) {
            dto.planTarifario = abonado.getPlanTarifario().getName();
        }

        dto.descuentoTarifario = "";
        if (abonado.getDescuentosTarif() != null && !abonado.getDescuentosTarif().isEmpty()) {
            for (AbonadosDescTarifCCDTO item : abonado.getDescuentosTarif()) {
                if (!StringUtils.isBlank(item.getDescuento().getName())) {
                    dto.descuentoTarifario += item.getDescuento().getName() + ", ";
                }
            }

            if (!StringUtils.isBlank(dto.descuentoTarifario)) {
                dto.descuentoTarifario = dto.descuentoTarifario.substring(0, dto.descuentoTarifario.length() - 2);
            }
        }

        if (abonado.getCiclo() != null) {
            dto.ciclo = abonado.getCiclo().getName();
        }

        dto.setId(abonado.getId());

        dto.observaciones = abonado.getTxtObservaciones();

        dto.cliente = abonado.getCliente();

        dto.localidad = abonado.getLocalidad();

        dto.mail = abonado.getCliente().getTxtEmail();

        // TODO: servicios y articulos

        return dto;
    }

    /**
     * @return the identificador
     */
    public String getIdentificador() {
        return identificador;
    }

    /**
     * @param identificador
     *            the identificador to set
     */
    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    /**
     * @return the alias
     */
    public String getAlias() {
        return alias;
    }

    /**
     * @param alias
     *            the alias to set
     */
    public void setAlias(String alias) {
        this.alias = alias;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the nombreCliente
     */
    public String getNombreCliente() {
        return nombreCliente;
    }

    /**
     * @param nombreCliente
     *            the nombreCliente to set
     */
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    /**
     * @return the direccion
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the fecAlta
     */
    public String getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(String fecAlta) {
        this.fecAlta = fecAlta;
    }

    /**
     * @return the fecBaja
     */
    public String getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(String fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the fecInstalacion
     */
    public String getFecInstalacion() {
        return fecInstalacion;
    }

    /**
     * @param fecInstalacion
     *            the fecInstalacion to set
     */
    public void setFecInstalacion(String fecInstalacion) {
        this.fecInstalacion = fecInstalacion;
    }

    /**
     * @return the paquete
     */
    public String getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(String paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the servicios
     */
    public String getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(String servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the agrupacionDescuento
     */
    public String getAgrupacionDescuento() {
        return agrupacionDescuento;
    }

    /**
     * @param agrupacionDescuento
     *            the agrupacionDescuento to set
     */
    public void setAgrupacionDescuento(String agrupacionDescuento) {
        this.agrupacionDescuento = agrupacionDescuento;
    }

    /**
     * @return the planTarifario
     */
    public String getPlanTarifario() {
        return planTarifario;
    }

    /**
     * @param planTarifario
     *            the planTarifario to set
     */
    public void setPlanTarifario(String planTarifario) {
        this.planTarifario = planTarifario;
    }

    /**
     * @return the descuentoTarifario
     */
    public String getDescuentoTarifario() {
        return descuentoTarifario;
    }

    /**
     * @param descuentoTarifario
     *            the descuentoTarifario to set
     */
    public void setDescuentoTarifario(String descuentoTarifario) {
        this.descuentoTarifario = descuentoTarifario;
    }

    /**
     * @return the ciclo
     */
    public String getCiclo() {
        return ciclo;
    }

    /**
     * @param ciclo
     *            the ciclo to set
     */
    public void setCiclo(String ciclo) {
        this.ciclo = ciclo;
    }

    /**
     * @return the observaciones
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * @param observaciones
     *            the observaciones to set
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public final String getLocalidad() {
        return localidad;
    }

    public final void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public final String getMail() {
        return mail;
    }

    public final void setMail(String localidad) {
        this.mail = mail;
    }

}
