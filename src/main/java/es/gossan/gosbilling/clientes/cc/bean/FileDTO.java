package es.gossan.gosbilling.clientes.cc.bean;

import java.io.Serializable;

public class FileDTO implements Serializable {

    private static final long serialVersionUID = -7162487421266590505L;

    private String name;
    private byte[] data;
    private String type;

    public FileDTO() {
        this(null, null);
    }

    public FileDTO(String name) {
        this(name, null);
    }

    public FileDTO(String name, byte[] data) {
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
