package org.example.controlador;

import org.example.modelo.Usuario;
import org.example.modelo.conexion.ConexionBD;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControladorSitiosTest {

    @Test
    void conexionBDMantieneUnaUnicaInstancia() {
        assertSame(ConexionBD.getInstance(), ConexionBD.getInstance());
    }

    @Test
    void revierteElSitioSiFallaLaInsercionDelFavorito() {
        EstadoConexion estado = new EstadoConexion(true);
        ControladorSitios controlador = controlador(estado.conexion(true));

        assertThrows(SQLException.class,
                () -> controlador.guardar(null, "Embalse", "Norte", true));

        assertTrue(estado.operaciones.contains("prepare:sitio"));
        assertFalse(estado.sitioInsertado);
        assertFalse(estado.sitioConfirmado);
        assertTrue(estado.operaciones.contains("rollback"));
        assertEquals("autoCommit:true", estado.operaciones.get(estado.operaciones.size() - 1));
    }

    @Test
    void confirmaAmbasInsercionesEnLaMismaTransaccion() throws SQLException {
        EstadoConexion estado = new EstadoConexion(true);
        ControladorSitios controlador = controlador(estado.conexion(false));

        controlador.guardar(null, "Embalse", "Norte", true);

        assertTrue(estado.sitioConfirmado);
        assertTrue(estado.operaciones.contains("commit"));
        assertFalse(estado.operaciones.contains("rollback"));
        assertEquals(1, estado.operaciones.stream().filter("prepare:sitio"::equals).count());
        assertEquals(1, estado.operaciones.stream().filter("prepare:favorito"::equals).count());
        assertEquals("autoCommit:true", estado.operaciones.get(estado.operaciones.size() - 1));
    }

    private ControladorSitios controlador(Connection conexion) {
        ControladorAcceso acceso = new ControladorAcceso() {
            @Override
            public Usuario usuario() {
                return new Usuario(7, "pescador");
            }
        };
        return new ControladorSitios(acceso, () -> conexion);
    }

    private static class EstadoConexion {
        private final List<String> operaciones = new ArrayList<>();
        private boolean autoCommit;
        private boolean sitioInsertado;
        private boolean sitioConfirmado;

        private EstadoConexion(boolean autoCommit) {
            this.autoCommit = autoCommit;
        }

        private Connection conexion(boolean fallarFavorito) {
            return proxy(Connection.class, (metodo, argumentos) -> {
                switch (metodo.getName()) {
                    case "getAutoCommit":
                        return autoCommit;
                    case "setAutoCommit":
                        autoCommit = (boolean) argumentos[0];
                        operaciones.add("autoCommit:" + autoCommit);
                        return null;
                    case "prepareStatement":
                        String sql = (String) argumentos[0];
                        boolean esSitio = sql.contains("INSERT INTO sitio");
                        operaciones.add("prepare:" + (esSitio ? "sitio" : "favorito"));
                        return sentencia(esSitio, fallarFavorito);
                    case "commit":
                        operaciones.add("commit");
                        sitioConfirmado = sitioInsertado;
                        return null;
                    case "rollback":
                        operaciones.add("rollback");
                        sitioInsertado = false;
                        sitioConfirmado = false;
                        return null;
                    default:
                        return valorPredeterminado(metodo.getReturnType());
                }
            });
        }

        private PreparedStatement sentencia(boolean esSitio, boolean fallarFavorito) {
            return proxy(PreparedStatement.class, (metodo, argumentos) -> {
                if ("executeUpdate".equals(metodo.getName())) {
                    if (!esSitio && fallarFavorito) {
                        throw new SQLException("Fallo simulado en el INSERT del favorito.");
                    }
                    if (esSitio) sitioInsertado = true;
                    return 1;
                }
                if ("getGeneratedKeys".equals(metodo.getName())) return clavesGeneradas();
                return valorPredeterminado(metodo.getReturnType());
            });
        }

        private ResultSet clavesGeneradas() {
            boolean[] primeraFila = {true};
            return proxy(ResultSet.class, (metodo, argumentos) -> {
                if ("next".equals(metodo.getName())) {
                    boolean hayFila = primeraFila[0];
                    primeraFila[0] = false;
                    return hayFila;
                }
                if ("getInt".equals(metodo.getName())) return 42;
                return valorPredeterminado(metodo.getReturnType());
            });
        }
    }

    @FunctionalInterface
    private interface LlamadaJDBC {
        Object ejecutar(Method metodo, Object[] argumentos) throws SQLException;
    }

    private static <T> T proxy(Class<T> tipo, LlamadaJDBC llamada) {
        return tipo.cast(Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo},
                (proxy, metodo, argumentos) -> llamada.ejecutar(metodo,
                        argumentos == null ? new Object[0] : argumentos)));
    }

    private static Object valorPredeterminado(Class<?> tipo) {
        if (tipo == boolean.class) return false;
        if (tipo == int.class) return 0;
        if (tipo == long.class) return 0L;
        return null;
    }
}
