package interfaz; 

import java.time.LocalDateTime; 
import java.util.Scanner;

import dao.DaoArticulo;
import dao.DaoSalida;
import dao.DaoUsuario;
import excepciones.BusinessException; 
import jdbc.ConexionJdbc; 
import pojos.Articulo;
import pojos.Salida;
import pojos.Usuario;

public class ejerC1 {

	public static void main(String[] args) {

		// 1. Declaramos la conexión fuera del try para que sea visible en el bloque finally
		ConexionJdbc conJdbc = null;

		// 2. Variables para recoger los datos de entrada (usamos Integer, no int, para admitir null)
		Integer idart = null, idusu = null;
		Boolean estado = false;
		LocalDateTime ahora;

		// 3. Instanciamos los 3 DAOs que vamos a necesitar en esta operación:
		//    - DaoUsuario y DaoArticulo: para comprobar que ambos IDs existen en la BD
		//    - DaoSalida: para validar las reglas del préstamo y grabarlo
		DaoUsuario dusu = new DaoUsuario();
		DaoSalida ds = new DaoSalida();
		DaoArticulo dart = new DaoArticulo();

		// 4. Objeto POJO que representará la fila a insertar en la tabla 'salida'
		Salida salida = null;

		try {
			// 5. Abrimos la conexión con MySQL ANTES de llamar a cualquier método de un DAO
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			Scanner tec = new Scanner(System.in);

			// 6. Pedimos por teclado el ID del usuario y el ID del artículo
			System.out.println("Usuario id: ");
			idusu = tec.nextInt();
			tec.nextLine(); // Limpiamos el salto de línea (Enter) que deja nextInt() en el buffer

			System.out.println("Num id del articulo: ");
			idart = tec.nextInt();
			tec.nextLine(); // Limpiamos el buffer nuevamente

			// 7. Capturamos la fecha y hora actual del sistema (requisito: fecha de salida = actual)
			ahora = LocalDateTime.now();

			// 8. Consultamos en MySQL si ese usuario y ese artículo realmente existen
			Usuario usr = dusu.buscarPorId(idusu);
			Articulo art = dart.buscarPorId(idart);

			// 9. Solo continuamos si ambos existen (ninguno de los dos ha devuelto null)
			if (usr != null && art != null) {

				// 10. Creamos el objeto Salida con los 5 atributos de la tabla:
				//     - idSalida = null (porque en MySQL es AUTO_INCREMENT)
				//     - usuario = idusu
				//     - articulo = idart
				//     - fechaSalida = ahora
				//     - fechaDevolucion = null (el artículo se acaba de prestar, aún no se ha devuelto)
				salida = new Salida(null, idusu, idart, ahora, null);

				// 11. Llamamos al DAO para comprobar las restricciones de negocio:
				//     ¿Usuario libre? ¿Artículo operativo? ¿Artículo sin prestar?
				estado = ds.grabar_prestamos(salida);

				// 12. Si grabar_prestamos() devuelve true, ejecutamos el INSERT real en MySQL
				if (estado) {
					ds.grabar(salida);
				} else {
					System.out.println("El usuario ya tiene artículos o el articulo no se puede prestar");
				}
			} else {
				System.out.println("El usuario o el artículo no existe");
			}

		} catch (BusinessException e) {
			// 13. Si algún DAO lanza un error controlado de negocio o SQL, lo capturamos aquí
			e.printStackTrace();
			System.out.println(e.getMessage());
		} finally {
			// 14. Pase lo que pase (funcione o salte error), cerramos siempre la conexión con MySQL
			conJdbc.desconectar();
		}
	}
}
