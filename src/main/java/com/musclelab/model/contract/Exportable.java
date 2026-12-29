package com.musclelab.model.contract;

import java.io.File;

/**
 * Kontrak ekspor dokumen (T1.1, AGENTS2.md 6.4).
 * Diimplementasikan oleh {@code Invoice} (Anggota 2), format {@code "CSV"}
 * dan {@code "TXT"}; format lain ditolak dengan pesan yang jelas.
 */
public interface Exportable {

    File export(String format);
}
