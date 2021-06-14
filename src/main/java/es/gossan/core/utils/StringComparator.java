package es.gossan.core.utils;

import java.util.Comparator;

public enum StringComparator {
    instance;
    public final Comparator<String> DEFAULT = new Comparator<String>() {
        public int compare(String o1, String o2) {
            if (o1 == o2) {
                return 0;
            }
            if (o1 == null && o2 != null) {
                return -1;
            }

            if (o1 != null && o2 == null) {
                return 1;
            }
            return o1.trim().compareTo(o2.trim());
        }
    };
}
