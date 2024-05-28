package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;

public class AbonadoBuscadorCCDTO extends BasicDTO {

    private static final long serialVersionUID = 2026311304932448781L;

    private String identificador;
    private String alias;

    private Long codCliente;
    private String nombreCliente;
    private String direccion;

    private Date fecAlta;
    private Date fecBaja;
    private Date fecInstalacion;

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

        dto.fecAlta = abonado.getFecAlta();
        dto.fecBaja = abonado.getFecBaja();
        dto.fecInstalacion = abonado.getFecInstalacion();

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

        return dto;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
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

    public Date getFecInstalacion() {
        return fecInstalacion;
    }

    public void setFecInstalacion(Date fecInstalacion) {
        this.fecInstalacion = fecInstalacion;
    }

    public String getPaquete() {
        return paquete;
    }

    public void setPaquete(String paquete) {
        this.paquete = paquete;
    }

    public String getServicios() {
        return servicios;
    }

    public void setServicios(String servicios) {
        this.servicios = servicios;
    }

    public String getAgrupacionDescuento() {
        return agrupacionDescuento;
    }

    public void setAgrupacionDescuento(String agrupacionDescuento) {
        this.agrupacionDescuento = agrupacionDescuento;
    }

    public String getPlanTarifario() {
        return planTarifario;
    }

    public void setPlanTarifario(String planTarifario) {
        this.planTarifario = planTarifario;
    }

    public String getDescuentoTarifario() {
        return descuentoTarifario;
    }

    public void setDescuentoTarifario(String descuentoTarifario) {
        this.descuentoTarifario = descuentoTarifario;
    }

    public String getCiclo() {
        return ciclo;
    }

    public void setCiclo(String ciclo) {
        this.ciclo = ciclo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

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

    public final void setMail(String mail) {
        this.mail = mail;
    }

}
