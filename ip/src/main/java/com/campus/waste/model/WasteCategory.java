package com.campus.waste.model;

import java.util.Locale;

public enum WasteCategory {
    BIO_DEGRADABLE,
    PLASTIC,
    PAPER,
    METAL;

    public static WasteCategory fromString(String value) {
        if (value == null) {
            return null;
        }
        try {
            return WasteCategory.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
