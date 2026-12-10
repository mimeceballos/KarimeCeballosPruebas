package com.fca.calidad;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class App {
    public static void main(String[] args) {
        System.out.println("=== Insertando usuario en la base de datos ===");

        // 1. Instanciamos el DAO que maneja la conexión y consultas a MySQL
        DAOUsuarioMySQL dao = new DAOUsuarioMySQL();

        // 2. Creamos un nuevo objeto Usuario (usamos un email con timestamp para evitar duplicados en ejecuciones repetidas)
        String email = "juan." + System.currentTimeMillis() + "@correo.com";
        Usuario nuevoUsuario = new Usuario("Juan Perez", email, "password123");

        try {
            // 3. Ejecutamos el insert en la base de datos mediante save()
            int idGenerado = dao.save(nuevoUsuario);
            nuevoUsuario.setId(idGenerado);

            System.out.println("¡Usuario insertado con éxito!");
            System.out.println("ID generado: " + idGenerado);
            System.out.println("Nombre: " + nuevoUsuario.getNombre());
            System.out.println("Email: " + nuevoUsuario.getEmail());
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("🔍 Causa exacta de MySQL (SQLException): " + e.getCause().getMessage());
            }
            e.printStackTrace();
        }
    }
}
