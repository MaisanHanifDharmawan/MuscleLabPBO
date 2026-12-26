package com.musclelab.model.contract;

import java.io.File;

/** Kontrak ekspor: Invoice dan Report. */
public interface Exportable {
    File export(String format);
}
