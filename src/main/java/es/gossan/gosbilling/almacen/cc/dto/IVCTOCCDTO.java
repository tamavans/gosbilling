package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class IVCTOCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7961854746657367359L;

    // id --> COD_CTO NUMBER(10,0) NOT NULL
    private String txtReferencia; // ,TXT_REFERNCIA VARCHAR2(200) NOT NULL
    private IVCTOModeloCCDTO modelo; // ,COD_MODELO NUMBER(10,0) NOT NULL
    private DireccionCCDTO direccion; // ,COD_DIRECCION NUMBER(10) NOT NULL
    private IVCTOTipoInstalacionCCDTO tipoInstalacion; // ,COD_TIPO_INSTALACION NUMBER(1) NOT NULL
    private String txtFibra; // ,TXT_FIBRA VARCHAR2(500) NOT NULL
    private String txtObservaciones; // ,TXT_OBSERVACIONES VARCHAR2(500)

    public IVCTOCCDTO() {
    }

    public IVCTOCCDTO(Long id) {
        setId(id);
    }

    public IVCTOCCDTO(String referencia) {
        this.txtReferencia = referencia;
    }

    public String getTxtReferencia() {
        return txtReferencia;
    }

    public void setTxtReferencia(String txtReferencia) {
        this.txtReferencia = txtReferencia;
    }

    public IVCTOCCDTO setTxtReferenciaObj(String txtReferencia) {
        this.txtReferencia = txtReferencia;
        return this;
    }

    public IVCTOModeloCCDTO getModelo() {
        return modelo;
    }

    public void setModelo(IVCTOModeloCCDTO modelo) {
        this.modelo = modelo;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public IVCTOTipoInstalacionCCDTO getTipoInstalacion() {
        return tipoInstalacion;
    }

    public void setTipoInstalacion(IVCTOTipoInstalacionCCDTO tipoInstalacion) {
        this.tipoInstalacion = tipoInstalacion;
    }

    public String getTxtFibra() {
        return txtFibra;
    }

    public void setTxtFibra(String txtFibra) {
        this.txtFibra = txtFibra;
    }

    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

}