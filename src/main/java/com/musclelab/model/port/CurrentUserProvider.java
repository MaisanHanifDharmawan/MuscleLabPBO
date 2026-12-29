package com.musclelab.model.port;

import java.util.Optional;

/**
 * Port ke konteks pengguna yang sedang login (peran + id) untuk cek
 * kepemilikan data dan hak akses di server.
 * TODO(T5.1): ganti dengan provider auth asli Anggota 1 bila berbeda.
 */
public interface CurrentUserProvider {

    Optional<String> userId();

    /** Peran pertama tanpa prefix {@code ROLE_}, misalnya {@code ADMIN}. */
    Optional<String> role();
}
