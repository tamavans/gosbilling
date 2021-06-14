package es.gossan.gosbilling.direccion.cc.constantes;

public enum TipoDireccionEnum {
    PERSONAL(1l), FACTURACION(2l), CORRESPONDENCIA(3l), INSTALACION(4l), PROVEEDOR(5l), 
    
    OFICINA_CONTABLE(6l), ORGANO_GESTOR(7l), UNIDAD_TRAMITADORA(8l);

    private long valor;

    private TipoDireccionEnum(long valor) {
        this.valor = valor;
    }

    public long getValor() {
        return valor;
    }

    public static TipoDireccionEnum inverse(Long id) {
        if (id != null) {
            for (TipoDireccionEnum tipo : TipoDireccionEnum.values()) {
                if (tipo.getValor() == id.longValue()) {
                    return tipo;
                }
            }
        }
        return null;
    }
}
