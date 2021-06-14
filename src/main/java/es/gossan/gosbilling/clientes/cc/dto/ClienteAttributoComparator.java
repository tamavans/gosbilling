package es.gossan.gosbilling.clientes.cc.dto;

import java.util.Comparator;

public enum ClienteAttributoComparator implements Comparator<ClienteAtributoCCDTO> {
    instance;

    @Override
    public int compare(ClienteAtributoCCDTO o1, ClienteAtributoCCDTO o2) {
        if (o1 == o2)
            return 0;
        if (o1 != null && o2 == null)
            return 1;
        if (o2 != null && o1 == null)
            return -1;
        if (o1.getAtributo() == o2.getAtributo())
            return 0;
        if (o1.getAtributo() != null && o2.getAtributo() == null)
            return 1;
        if (o2.getAtributo() != null && o1.getAtributo() == null)
            return -1;

        return o1.getAtributo().getName().compareTo(o2.getAtributo().getName());
    }
}
