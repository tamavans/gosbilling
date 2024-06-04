package es.gossan.core.business.error;

import es.gossan.core.security.db.bean.GossanUserOracleDetailsManagerImpl;
import es.gossan.gosbilling.abonado.cc.business.AbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.AbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.AbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.AbonadosDescTarifCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVCATArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVOrdenListaCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVOrdenesCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVProveedorCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IVStocksAtributosCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ClienteCCBusiness;
import es.gossan.gosbilling.cobros.co.business.CanceladoCOBusiness;
import es.gossan.gosbilling.cobros.co.business.CarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.CollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IntroCarteraCOBusiness;
import es.gossan.gosbilling.facturas.bi.business.FacturaBIBusiness;

public enum ClassIdEnum {

    /**
     * Class: generic
     */
    CLASS_0000("0000", "generic"),
    /**
     * Class: {@link AbonadosDescTarifCCBusiness}
     */
    CLASS_0001("0001", AbonadosDescTarifCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenesCCBusiness}
     */
    CLASS_0002("0002", IVOrdenesCCBusiness.class.getName()),
    /**
     * Class: {@link IVStocksAtributosCCBusiness}
     */
    CLASS_0003("0003", IVStocksAtributosCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenListaCCBusiness}
     */
    CLASS_0004("0004", IVOrdenListaCCBusiness.class.getName()),
    /**
     * Class: {@link ClienteCCBusiness}
     */
    CLASS_0005("0005", ClienteCCBusiness.class.getName()),
    /**
     * Class: {@link IVAlmacenCCBusiness}
     */
    CLASS_0006("0006", IVAlmacenCCBusiness.class.getName()),
    /**
     * Class: {@link IVArticulosCCBusiness}
     */
    CLASS_0007("0007", IVArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVCATArticulosCCBusiness}
     */
    CLASS_0008("0008", IVCATArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVProveedorCCBusiness}
     */
    CLASS_0009("0009", IVProveedorCCBusiness.class.getName()),
    /**
     * Class: {@link IVCTOCCBusiness}
     */
    CLASS_0010("0010", IVCTOCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadosCCBusiness}
     */
    CLASS_0011("0011", AbonadosCCBusiness.class.getName()),
    /**
     * Class: {@link CollectionCOBusiness}
     */
    CLASS_0012("0012", CollectionCOBusiness.class.getName()),
    /**
     * Class: {@link CollectionCOBusiness}
     */
    CLASS_0013("0013", GossanUserOracleDetailsManagerImpl.class.getName()),
    /**
     * Class: {@link FacturaBIBusiness}
     */
    CLASS_0014("0014", FacturaBIBusiness.class.getName()),
    /**
     * Class: {@link IntroCarteraCOBusiness}
     */
    CLASS_0015("0015", IntroCarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CarteraCOBusiness}
     */
    CLASS_0016("0016", CarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CanceladoCOBusiness}
     */
    CLASS_0017("0017", CanceladoCOBusiness.class.getName()),
    /**
     * Class: {@link ClienteAtributoCCBusiness}
     */
    CLASS_0018("0018", ClienteAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoAtributoCCBusiness}
     */
    CLASS_0019("0019", AbonadoAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoArticuloCCBusiness}
     */
    CLASS_0020("0020", AbonadoArticuloCCBusiness.class.getName()),

    ;

    private final String code;
    private final String name;

    private ClassIdEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return code + ": " + name;
    }
}
