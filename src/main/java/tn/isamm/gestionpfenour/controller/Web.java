package tn.isamm.gestionpfenour.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class Web {

    private Web() {}

    static String qs(String... cleValeur) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < cleValeur.length; i += 2) {
            String v = cleValeur[i + 1];
            if (v != null && !v.isBlank()) {
                if (sb.length() > 0) sb.append('&');
                sb.append(cleValeur[i]).append('=').append(URLEncoder.encode(v, StandardCharsets.UTF_8));
            }
        }
        return sb.toString();
    }
}
