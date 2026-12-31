package model;

import java.io.Serializable;

/** A product brand. */
public final class BrandModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;

    public BrandModel(int id, String name) {
        this.id = id;
        this.name = Validation.requireText(name, "Brand name");
    }

    public int getId() { return id; }
    public String getName() { return name; }
}
