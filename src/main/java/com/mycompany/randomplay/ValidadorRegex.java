/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clase para validar datos con expresiones regulares.
 *
 * @author Equipo Random Play
 */
public class ValidadorRegex {

    /**
     * Valida el ID del empleado (ejemplo: RP-2026M o RP-2026E).
     */
    public static boolean validarUsuario(String usuario) {
        if (usuario == null) {
            return false;
        }
        Pattern p = Pattern.compile("^RP-(\\d{4})([ME])$");
        Matcher m = p.matcher(usuario.trim());
        return m.matches();
    }

    /**
     * Saca el rol usando el grupo 2 del ID (M = Manager, E = Staff).
     */
    public static String obtenerRol(String usuario) {
        Pattern p = Pattern.compile("^RP-(\\d{4})([ME])$");
        Matcher m = p.matcher(usuario.trim());
        if (m.matches()) {
            if (m.group(2).equals("M")) {
                return "Manager";
            } else {
                return "Staff";
            }
        }
        return "Staff";
    }

    /**
     * Valida la contrasena (minimo 8 caracteres, 1 mayuscula, 1 numero y 1 simbolo).
     */
    public static boolean validarPassword(String pass) {
        if (pass == null) {
            return false;
        }
        Pattern p = Pattern.compile("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%&*!]).{8,}$");
        Matcher m = p.matcher(pass);
        return m.matches();
    }

    /**
     * Valida el codigo de la pelicula (ejemplo: VHS-001).
     */
    public static boolean validarCodigoCinta(String codigo) {
        if (codigo == null) {
            return false;
        }
        Pattern p = Pattern.compile("^VHS-\\d{3}$");
        Matcher m = p.matcher(codigo.trim());
        return m.matches();
    }

    /**
     * Valida el telefono a 10 digitos.
     */
    public static boolean validarTelefono(String telefono) {
        if (telefono == null) {
            return false;
        }
        Pattern p = Pattern.compile("^\\d{10}$");
        Matcher m = p.matcher(telefono.trim());
        return m.matches();
    }

    /**
     * Valida un correo electronico basico.
     */
    public static boolean validarCorreo(String correo) {
        if (correo == null) {
            return false;
        }
        Pattern p = Pattern.compile("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,4}$");
        Matcher m = p.matcher(correo.trim());
        return m.matches();
    }

    /**
     * Valida la fecha en formato DD/MM/AAAA.
     */
    public static boolean validarFecha(String fecha) {
        if (fecha == null) {
            return false;
        }
        Pattern p = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");
        Matcher m = p.matcher(fecha.trim());
        return m.matches();
    }
}