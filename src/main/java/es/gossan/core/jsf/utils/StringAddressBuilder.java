package es.gossan.core.jsf.utils;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class StringAddressBuilder {

    private StringBuilder sbuild = null;
    private DireccionCCDTO address = null;

    public StringAddressBuilder(DireccionCCDTO address) {
        this.address = address;
        sbuild = new StringBuilder();
    }

    public StringAddressBuilder addSeparator(String sep) {
        if (!StringUtils.isBlank(sep)) {
            sbuild.append(sep);
        }
        return this;
    }

    public StringAddressBuilder addCountry() {
        if (address.getLocalidad() != null && address.getLocalidad().getPaisGEDTO() != null) {
            sbuild.append(address.getLocalidad().getPaisGEDTO().getName());
        }
        return this;
    }

    public StringAddressBuilder addProvince() {
        if (address.getLocalidad() != null && address.getLocalidad().getProvinciaGEDTO() != null) {
            sbuild.append(address.getLocalidad().getProvinciaGEDTO().getName());
        }
        return this;
    }

    public StringAddressBuilder addTown() {
        if (address.getLocalidad() != null) {
            sbuild.append(address.getLocalidad().getName());
        }
        return this;
    }

    public StringAddressBuilder addStreet() {
        if (!StringUtils.isBlank(address.getTxtCalle())) {
            sbuild.append(address.getTxtCalle());
        }
        return this;
    }

    public StringAddressBuilder addNumber() {
        if (!StringUtils.isBlank(address.getTxtNumero())) {
            sbuild.append(address.getTxtNumero());
        }
        return this;
    }

    public StringAddressBuilder addOthers() {

        if (!StringUtils.isBlank(address.getTxtLetra())) {
            sbuild.append(" ").append(StringUtils.trim(address.getTxtLetra()));
        }

        if (!StringUtils.isBlank(address.getTxtBloque()) && !StringUtils.equalsIgnoreCase(address.getTxtBloque(), "0")) {
            sbuild.append(" ").append(StringUtils.trim(address.getTxtBloque()));
        }

        if (!StringUtils.isBlank(address.getTxtEscalera()) && !StringUtils.equalsIgnoreCase(address.getTxtEscalera(), "0")) {
            sbuild.append(" ").append(StringUtils.trim(address.getTxtEscalera()));
        }

        if (!StringUtils.isBlank(address.getTxtPlanta()) && !StringUtils.equalsIgnoreCase(address.getTxtPlanta(), "0")) {
            sbuild.append(" ").append(StringUtils.trim(address.getTxtPlanta()));
        }

        if (!StringUtils.isBlank(address.getTxtPuerta()) && !StringUtils.equalsIgnoreCase(address.getTxtPuerta(), "0")) {
            sbuild.append(" ").append(StringUtils.trim(address.getTxtPuerta()));
        }
        return this;
    }

    public String build() {
        String out = null;
        if (sbuild != null) {
            out = sbuild.toString();
            address = null;
            sbuild = null;
        }
        return out;
    }

}
