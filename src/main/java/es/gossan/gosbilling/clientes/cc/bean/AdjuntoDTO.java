package es.gossan.gosbilling.clientes.cc.bean;

public class AdjuntoDTO {

    private String name;
    private byte[] data;

    public AdjuntoDTO(String name, byte[] data) {
        this.name = name;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

}
