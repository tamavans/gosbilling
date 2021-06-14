package es.gossan.gosbilling.integracion.masmovil.dto;

import java.util.Date;

public class PortabilidadMasMovilDTO {

    // datos para la portabilidad de linea
    private String iccid;
    private String iccidDonante;
    private String operadorDonante;
    private String telefono;
    private Boolean prepago;
    private Date fechaPortabilidad;
    private String codTarifa;
    private String[] bonosDAT;
    private String[] bonosOPC;
    private String[] bonosVOZ;
    private String[] bonosSMS;
    private String[] bonosComp;

    // titular
    private String name;
    private String lastName1;
    private String lastName2;
    private String identificadorFiscal;
    private String tipoIdentificador;
    private Long nacionalidad;
    private Long addressCountry;
    private Long addressPostalTown;
    private Long addressTown;
    private String addressPostalCode;
    private String addressStreet;
    private String addressNum;
    private String addressPiso;

    private String email;
    private String phone;

    public PortabilidadMasMovilDTO() {
    }

    public String getIccid() {
        return iccid;
    }

    public void setIccid(String iccid) {
        this.iccid = iccid;
    }

    public String getIccidDonante() {
        return iccidDonante;
    }

    public void setIccidDonante(String iccidDonante) {
        this.iccidDonante = iccidDonante;
    }

    public String getOperadorDonante() {
        return operadorDonante;
    }

    public void setOperadorDonante(String operadorDonante) {
        this.operadorDonante = operadorDonante;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Date getFechaPortabilidad() {
        return fechaPortabilidad;
    }

    public void setFechaPortabilidad(Date fechaPortabilidad) {
        this.fechaPortabilidad = fechaPortabilidad;
    }

    public String getCodTarifa() {
        return codTarifa;
    }

    public void setCodTarifa(String codTarifa) {
        this.codTarifa = codTarifa;
    }

    public String[] getBonosDAT() {
        return bonosDAT;
    }

    public void setBonosDAT(String[] bonosDAT) {
        this.bonosDAT = bonosDAT;
    }

    public String[] getBonosOPC() {
        return bonosOPC;
    }

    public void setBonosOPC(String[] bonosOPC) {
        this.bonosOPC = bonosOPC;
    }

    public String[] getBonosVOZ() {
        return bonosVOZ;
    }

    public void setBonosVOZ(String[] bonosVOZ) {
        this.bonosVOZ = bonosVOZ;
    }

    public String[] getBonosSMS() {
        return bonosSMS;
    }

    public void setBonosSMS(String[] bonosSMS) {
        this.bonosSMS = bonosSMS;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName1() {
        return lastName1;
    }

    public void setLastName1(String lastName1) {
        this.lastName1 = lastName1;
    }

    public String getLastName2() {
        return lastName2;
    }

    public void setLastName2(String lastName2) {
        this.lastName2 = lastName2;
    }

    public String getIdentificadorFiscal() {
        return identificadorFiscal;
    }

    public void setIdentificadorFiscal(String identificadorFiscal) {
        this.identificadorFiscal = identificadorFiscal;
    }

    public String getTipoIdentificador() {
        return tipoIdentificador;
    }

    public void setTipoIdentificador(String tipoIdentificador) {
        this.tipoIdentificador = tipoIdentificador;
    }

    public Long getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(Long nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public Long getAddressCountry() {
        return addressCountry;
    }

    public void setAddressCountry(Long addressCountry) {
        this.addressCountry = addressCountry;
    }

    public Long getAddressPostalTown() {
        return addressPostalTown;
    }

    public void setAddressPostalTown(Long addressPostalTown) {
        this.addressPostalTown = addressPostalTown;
    }

    public Long getAddressTown() {
        return addressTown;
    }

    public void setAddressTown(Long addressTown) {
        this.addressTown = addressTown;
    }

    public String getAddressPostalCode() {
        return addressPostalCode;
    }

    public void setAddressPostalCode(String addressPostalCode) {
        this.addressPostalCode = addressPostalCode;
    }

    public String getAddressStreet() {
        return addressStreet;
    }

    public void setAddressStreet(String addressStreet) {
        this.addressStreet = addressStreet;
    }

    public String getAddressNum() {
        return addressNum;
    }

    public void setAddressNum(String addressNum) {
        this.addressNum = addressNum;
    }

    public String getAddressPiso() {
        return addressPiso;
    }

    public void setAddressPiso(String addressPiso) {
        this.addressPiso = addressPiso;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Boolean getPrepago() {
        return prepago;
    }

    public void setPrepago(Boolean prepago) {
        this.prepago = prepago;
    }

    public String[] getBonosComp() {
        return bonosComp;
    }

    public void setBonosComp(String[] bonosComp) {
        this.bonosComp = bonosComp;
    }

}
