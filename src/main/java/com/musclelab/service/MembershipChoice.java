package com.musclelab.service;

import com.musclelab.model.Membership;

/**
 * Hasil {@code pilihMembership}: membership yang dipilih/dibuat, dan flag
 * {@code renewal} bila member sudah memiliki membership aktif sehingga
 * pembayaran berikutnya adalah perpanjangan (bukan membership baru).
 */
public record MembershipChoice(Membership membership, boolean renewal) {
}
