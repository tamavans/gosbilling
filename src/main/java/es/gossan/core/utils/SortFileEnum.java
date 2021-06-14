package es.gossan.core.utils;

import java.io.File;
import java.util.Comparator;

public enum SortFileEnum {
    instance;

    public final Comparator<File> ordernarModificacionDescendente = new Comparator<File>() {
        @Override
        public int compare(File o1, File o2) {
            return o1.lastModified() > o2.lastModified() ? -1 : (o1.lastModified() < o2.lastModified() ? 1 : 0);
        }
    };

    public final Comparator<File> ordernarModificacionAscendente = new Comparator<File>() {
        @Override
        public int compare(File o1, File o2) {
            return o1.lastModified() > o2.lastModified() ? 1 : (o1.lastModified() < o2.lastModified() ? -1 : 0);
        }
    };
}
