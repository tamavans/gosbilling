package es.gossan.gosbilling.system.util;

public class RSync<D> extends Sync<D> {
	public void execute(D data, Runnable r) {
		synchronized (getReference(data)) {
			try {
				r.run();
			} finally {
				removeReference(data);
			}
		}
	}
}
