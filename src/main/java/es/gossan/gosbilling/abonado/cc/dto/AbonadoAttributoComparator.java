package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Comparator;

public enum AbonadoAttributoComparator implements Comparator<AbonadoAtributoCCDTO> {
    instance;

    @Override
    public int compare(AbonadoAtributoCCDTO o1, AbonadoAtributoCCDTO o2) {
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
