package es.gossan.gosbilling.io;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class CircularByteArrayInputStream extends ByteArrayInputStream {

    public CircularByteArrayInputStream(byte buf[]) {
        super(buf);
    }

    public CircularByteArrayInputStream(byte buf[], int offset, int length) {
        super(buf, offset, length);
    }

    @Override
    public synchronized int read() {
        int res = super.read();
        if (res < 0) {
            super.reset();
        }
        return res;
    }

    @Override
    public synchronized int read(byte b[]) throws IOException {
        int res = super.read(b);
        if (res < 0) {
            super.reset();
        }
        return res;
    }

    @Override
    public synchronized int read(byte b[], int off, int len) {
        int res = super.read(b, off, len);
        if (res < 0) {
            super.reset();
        }
        return res;
    }

}
