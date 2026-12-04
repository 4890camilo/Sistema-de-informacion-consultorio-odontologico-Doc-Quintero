package com.docquintero.consultorio.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

@Component
public class AntiInyeccionNoSqlFilter extends OncePerRequestFilter {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final int MAX_PROFUNDIDAD = 32;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String tipo = request.getContentType();
        boolean esJson = tipo != null && tipo.toLowerCase().contains("json");

        Map<String, String[]> parametros = esJson ? parametrosDeLaUrl(request) : request.getParameterMap();
        for (Map.Entry<String, String[]> p : parametros.entrySet()) {
            if (claveSospechosa(p.getKey())) {
                rechazar(response);
                return;
            }
            for (String v : p.getValue()) {
                if (valorConOperador(v)) {
                    rechazar(response);
                    return;
                }
            }
        }

        if (esJson) {
            byte[] cuerpo = request.getInputStream().readAllBytes();
            if (cuerpo.length > 0) {
                try {
                    if (tieneOperador(JSON.readTree(cuerpo), 0)) {
                        rechazar(response);
                        return;
                    }
                } catch (IOException e) {

                }
            }
            chain.doFilter(new CuerpoReleible(request, cuerpo), response);
            return;
        }
        chain.doFilter(request, response);
    }

    private static Map<String, String[]> parametrosDeLaUrl(HttpServletRequest request) {
        Map<String, String[]> mapa = new java.util.LinkedHashMap<>();
        String query = request.getQueryString();
        if (query == null || query.isEmpty()) return mapa;
        for (String par : query.split("&")) {
            int i = par.indexOf('=');
            String k = java.net.URLDecoder.decode(i < 0 ? par : par.substring(0, i), StandardCharsets.UTF_8);
            String v = i < 0 ? "" : java.net.URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8);
            mapa.merge(k, new String[]{v}, (a, b) -> {
                String[] r = java.util.Arrays.copyOf(a, a.length + 1);
                r[a.length] = b[0];
                return r;
            });
        }
        return mapa;
    }

    static boolean claveSospechosa(String clave) {
        return clave != null && (clave.startsWith("$") || clave.contains("[$") || clave.contains(".$"));
    }

    static boolean valorConOperador(String valor) {
        if (valor == null) return false;
        String v = valor.trim();
        if (!v.startsWith("{")) return false;
        try {
            return tieneOperador(JSON.readTree(v), 0);
        } catch (IOException e) {
            return false;
        }
    }

    static boolean tieneOperador(JsonNode nodo, int profundidad) {
        if (nodo == null) return false;
        if (profundidad > MAX_PROFUNDIDAD) return true;
        if (nodo.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> campos = nodo.fields();
            while (campos.hasNext()) {
                Map.Entry<String, JsonNode> c = campos.next();
                if (c.getKey().startsWith("$") || tieneOperador(c.getValue(), profundidad + 1)) return true;
            }
        } else if (nodo.isArray()) {
            for (JsonNode n : nodo) {
                if (tieneOperador(n, profundidad + 1)) return true;
            }
        }
        return false;
    }

    private static void rechazar(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"message\":\"La solicitud contiene operadores de consulta no permitidos.\"}");
    }

    private static final class CuerpoReleible extends HttpServletRequestWrapper {
        private final byte[] cuerpo;

        CuerpoReleible(HttpServletRequest request, byte[] cuerpo) {
            super(request);
            this.cuerpo = cuerpo;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream in = new ByteArrayInputStream(cuerpo);
            return new ServletInputStream() {
                @Override public boolean isFinished() { return in.available() == 0; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener l) { }
                @Override public int read() { return in.read(); }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
