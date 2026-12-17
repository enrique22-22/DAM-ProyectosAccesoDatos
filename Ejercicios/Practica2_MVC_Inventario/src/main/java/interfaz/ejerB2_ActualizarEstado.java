package interfaz;

import java.util.Scanner;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Articulo;

public class ejerB2_ActualizarEstado {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Articulo art = null;
		DaoArticulo daoArticulo = null;
		Scanner sc = new Scanner(System.in);

		try {
			// 1. Pedimos por teclado el ID del artículo y el nuevo estado
			System.out.print("ID del artículo a modificar: ");
			Integer id = sc.nextInt();
			sc.nextLine(); // Limpiamos el salto de línea pendiente tras nextInt()

			System.out.print("Nuevo estado (operativo / mantenimiento): ");
			String estado = sc.nextLine().trim(); // .trim() quita espacios accidentales al principio o final

			// 2. Conectamos con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 3. Empaquetamos en el POJO solo los dos datos necesarios (el resto quedan a null)
			art = new Articulo();
			art.setIdArticulo(id);
			art.setEstado(estado);

			// 4. Llamamos al DAO para que valide las reglas y haga el UPDATE
			daoArticulo = new DaoArticulo();
			daoArticulo.actualizar_estado(art);

			System.out.println("Estado actualizado correctamente a: " + estado);

		} catch (BusinessException e) {
			// 5. Si incumple alguna regla (ej: artículo retirado o ID inexistente),
			//    capturamos la excepción y mostramos el mensaje claro al usuario
			System.out.println("Aviso: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 6. Cerramos la conexión siempre al finalizar
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}
