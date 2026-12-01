package com.clinicacitas.apoyo;

import java.util.List;

/** Las líneas que escribiría una persona para cada opción del menú. */
public final class Pasos {

    private Pasos() {
    }

    public static List<String> registrarPaciente(String documento, String nombres, String apellidos, String telefono) {
        return List.of("1", documento, nombres, apellidos, telefono);
    }

    public static List<String> listarPacientes() {
        return List.of("2");
    }

    public static List<String> buscarPorDocumento(String documento) {
        return List.of("3", documento);
    }

    public static List<String> buscarPorNombre(String texto) {
        return List.of("4", texto);
    }

    public static List<String> registrarMedico(String codigo, String nombres, String apellidos, String especialidad) {
        return List.of("5", codigo, nombres, apellidos, especialidad);
    }

    public static List<String> listarMedicos(String especialidad) {
        return List.of("6", especialidad);
    }

    public static List<String> reservar(String documento, String codigo, String turno) {
        return List.of("7", documento, codigo, turno);
    }

    public static List<String> listarCitas() {
        return List.of("8");
    }

    public static List<String> cambiarEstado(String id, String estado) {
        return List.of("9", id, estado);
    }

    public static List<String> reservarConDetalles(String documento, String codigo, String turno,
                                                   String motivo, String notas, String prioridad, String canal) {
        return List.of("10", documento, codigo, turno, motivo, notas, prioridad, canal);
    }
}
