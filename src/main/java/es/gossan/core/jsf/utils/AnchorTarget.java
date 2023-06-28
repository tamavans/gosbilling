package es.gossan.core.jsf.utils;

public enum AnchorTarget {
    /**
     * Remove the target value. This has the same effect as <code>SELF</code>.
     */
    DEFAULT(""),
    /**
     * Open a link in the current context.
     */
    SELF("_self"),
    /**
     * Open a link in a new unnamed context.
     */
    BLANK("_blank"),
    /**
     * Open a link in the parent context, or the current context if there is no parent context.
     */
    PARENT("_parent"),
    /**
     * Open a link in the top most grandparent context, or the current context if there is no parent context.
     */
    TOP("_top");

    private final String value;

    /**
     * @param value
     *            the text value to use by an {@code <a>} (anchor) tag.
     */
    private AnchorTarget(String value) {
        this.value = value;
    }

    /**
     * @return value the text value to use by an {@code <a>} (anchor) tag.
     */
    public String getValue() {
        return value;
    }

    public static AnchorTarget fromValue(String value) {
        for (AnchorTarget item : AnchorTarget.values()) {
            if (item.getValue().equals(value))
                return item;
        }
        return null;
    }
}
