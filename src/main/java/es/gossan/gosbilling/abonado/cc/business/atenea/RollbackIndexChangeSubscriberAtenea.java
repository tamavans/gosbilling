package es.gossan.gosbilling.abonado.cc.business.atenea;

public interface RollbackIndexChangeSubscriberAtenea {

    public void rollbackIndexlucene(long origenCliente, long destinoCliente);
}
