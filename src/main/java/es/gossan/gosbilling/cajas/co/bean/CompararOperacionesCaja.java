package es.gossan.gosbilling.cajas.co.bean;

import java.util.Comparator;

import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;

public enum CompararOperacionesCaja implements Comparator<OperacionesCajaCODTO> {
    instance;

    @Override
    public int compare(OperacionesCajaCODTO o1, OperacionesCajaCODTO o2) {
        if ((o1 == null || o1 != null && o1.getFecOperacion() == null) && o2 != null && o2.getFecOperacion() != null) {
            return -1;
        }

        if (o1 != null && o1.getFecOperacion() != null && (o2 == null || o2.getFecOperacion() == null)) {
            return 1;
        }

        if ((o1 == null || o1 != null && o1.getFecOperacion() == null) && (o2 == null || o2.getFecOperacion() == null)) {
            return 0;
        }
        return o2.getFecOperacion().compareTo(o1.getFecOperacion());
    }

}
