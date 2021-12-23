package es.gossan.gosbilling.provision.pr.bean;

public enum ProvisionEnum {

    NO_PROVISION(0),

    FELIX(1),

    CALIX(2),

    AIRENETWORK(3),

    MASMOVIL(4),

    KRILL(5),

    SAGE(6),

    TVUP(7),

    ATENEA(8),

    GOLIX(9),

    PTV_MOVIL(10),

    GOLIX_VOIP(11),

    ;

    private int v;

    private ProvisionEnum(int v) {
        this.v = v;
    }

    public int getValue() {
        return v;
    }

    public static ProvisionEnum inverse(int v) {
        for (ProvisionEnum p : ProvisionEnum.values()) {
            if (p.v == v)
                return p;
        }
        return null;
    }
}
